package dev.terje.ai.agent

import dev.terje.ai.security.AgentTool
import dev.terje.ai.security.ToolInvocation
import dev.terje.ai.security.ToolRegistry
import dev.terje.ai.security.ToolRisk
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolExecutorTest {
    @Test fun writeToolRequestsApprovalBeforeHandlerRuns() {
        var called = false
        val tool = AgentTool("workspace.write", "Write file", ToolRisk.WORKSPACE_WRITE, true)
        val registry = ToolRegistry().apply { register(tool) }
        val handler = object : AgentToolHandler {
            override val definition = tool
            override fun execute(arguments: Map<String, String>): String {
                called = true
                return "written"
            }
        }
        val executor = AgentToolExecutor(registry, mapOf(tool.name to handler))
        val result = executor.execute(ToolInvocation(tool.name, emptyMap()), false)
        assertTrue(result is AgentToolResult.ApprovalRequired)
        assertTrue(!called)
    }
}
