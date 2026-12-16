package dev.terje.ai.security

import org.junit.Assert.assertTrue
import org.junit.Test

class ToolPolicyTest {
    @Test fun destructiveToolRequiresApproval() {
        val tool = AgentTool("workspace.delete", "Delete a file", ToolRisk.DESTRUCTIVE, true)
        assertTrue(ToolPolicy().evaluate(tool, false) is ToolDecision.RequiresApproval)
    }

    @Test fun executionAlwaysRequiresApproval() {
        val tool = AgentTool("process.run", "Run a process", ToolRisk.EXECUTION, false)
        assertTrue(ToolPolicy().evaluate(tool, false) is ToolDecision.RequiresApproval)
    }

    @Test fun approvedReadOnlyToolIsAllowed() {
        val tool = AgentTool("workspace.read", "Read a file", ToolRisk.READ_ONLY, false)
        assertTrue(ToolPolicy().evaluate(tool, false) is ToolDecision.Allowed)
    }
}
