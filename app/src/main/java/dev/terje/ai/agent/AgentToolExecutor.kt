package dev.terje.ai.agent

import dev.terje.ai.security.AuditEvent
import dev.terje.ai.security.FileAuditLog
import dev.terje.ai.security.ToolDecision
import dev.terje.ai.security.ToolInvocation
import dev.terje.ai.security.ToolPolicy
import dev.terje.ai.security.ToolRegistry
import java.time.Instant

sealed interface AgentToolResult {
    data class Success(val output: String) : AgentToolResult
    data class ApprovalRequired(val reason: String) : AgentToolResult
    data class Denied(val reason: String) : AgentToolResult
    data class Failure(val reason: String) : AgentToolResult
}

class AgentToolExecutor(
    private val registry: ToolRegistry,
    private val handlers: Map<String, AgentToolHandler>,
    private val policy: ToolPolicy = ToolPolicy(),
    private val auditLog: FileAuditLog? = null
) {
    fun execute(invocation: ToolInvocation, approvedForThisInvocation: Boolean): AgentToolResult {
        val tool = registry.get(invocation.toolName)
            ?: return AgentToolResult.Denied("Unknown tool")
        val handler = handlers[tool.name]
            ?: return AgentToolResult.Denied("No handler is registered for this tool")
        when (val decision = policy.evaluate(tool, approvedForThisInvocation)) {
            is ToolDecision.Denied -> return AgentToolResult.Denied(decision.reason)
            is ToolDecision.RequiresApproval -> return AgentToolResult.ApprovalRequired(decision.reason)
            ToolDecision.Allowed -> Unit
        }
        return try {
            val output = handler.execute(invocation.arguments)
            auditLog?.append(
                AuditEvent(Instant.now(), "agent", tool.name, null, "success")
            )
            AgentToolResult.Success(output)
        } catch (error: Exception) {
            auditLog?.append(
                AuditEvent(Instant.now(), "agent", tool.name, null, "failure:${error.javaClass.simpleName}")
            )
            AgentToolResult.Failure(error.message ?: "Tool execution failed")
        }
    }
}
