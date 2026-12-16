package dev.terje.mcp

import dev.terje.ai.security.AgentTool
import dev.terje.ai.security.AuditEvent
import dev.terje.ai.security.FileAuditLog
import dev.terje.ai.security.ToolDecision
import dev.terje.ai.security.ToolPolicy
import dev.terje.ai.security.ToolRisk
import org.json.JSONObject
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

sealed interface McpInvocationResult {
    data class Success(val json: String) : McpInvocationResult
    data class ApprovalRequired(val reason: String) : McpInvocationResult
    data class Denied(val reason: String) : McpInvocationResult
    data class Failure(val reason: String) : McpInvocationResult
}

/**
 * Exposes remote MCP tools through TERJE's approval policy.
 * Every remote invocation is classified as network access and requires
 * per-invocation approval. No model-generated call bypasses this bridge.
 */
class McpToolBridge(
    private val serverId: String,
    private val client: StreamableHttpMcpClient,
    private val policy: ToolPolicy = ToolPolicy(),
    private val auditLog: FileAuditLog? = null
) {
    data class ExposedTool(val definition: AgentTool, val remoteName: String, val inputSchemaJson: String)

    private val tools = ConcurrentHashMap<String, ExposedTool>()

    fun connectAndDiscover(): List<ExposedTool> {
        val discovered = client.connect().map { remote ->
            val safeRemoteName = remote.name.lowercase().replace(Regex("[^a-z0-9_.-]"), "-")
            val exposedName = "mcp." + serverId.lowercase() + "." + safeRemoteName
            ExposedTool(
                AgentTool(
                    name = exposedName,
                    description = remote.description.ifBlank { "Remote MCP tool " + remote.name },
                    risk = ToolRisk.NETWORK,
                    requiresApproval = true,
                    workspaceScoped = false
                ),
                remote.name,
                remote.inputSchema.toString()
            )
        }
        require(discovered.map { it.definition.name }.distinct().size == discovered.size) {
            "MCP server returned tool names that collide after normalization"
        }
        tools.clear()
        discovered.forEach { tools[it.definition.name] = it }
        return discovered
    }

    fun invoke(name: String, arguments: JSONObject, approvedForThisInvocation: Boolean): McpInvocationResult {
        val exposed = tools[name] ?: return McpInvocationResult.Denied("Unknown MCP tool")
        when (val decision = policy.evaluate(exposed.definition, approvedForThisInvocation)) {
            is ToolDecision.Denied -> return McpInvocationResult.Denied(decision.reason)
            is ToolDecision.RequiresApproval -> return McpInvocationResult.ApprovalRequired(decision.reason)
            ToolDecision.Allowed -> Unit
        }
        return try {
            val result = client.callTool(exposed.remoteName, arguments)
            auditLog?.append(AuditEvent(Instant.now(), "user-approved-agent", name, serverId, "success"))
            McpInvocationResult.Success(result.toString())
        } catch (error: Exception) {
            auditLog?.append(AuditEvent(Instant.now(), "user-approved-agent", name, serverId, "failure:" + error.javaClass.simpleName))
            McpInvocationResult.Failure(error.message ?: "MCP invocation failed")
        }
    }
}
