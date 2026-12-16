package dev.terje.ai.security

sealed interface ToolDecision {
    data object Allowed : ToolDecision
    data class RequiresApproval(val reason: String) : ToolDecision
    data class Denied(val reason: String) : ToolDecision
}

class ToolPolicy {
    fun evaluate(tool: AgentTool, approvedForThisInvocation: Boolean): ToolDecision {
        if (tool.name.isBlank()) return ToolDecision.Denied("Tool name is empty")
        if (tool.risk in setOf(ToolRisk.DESTRUCTIVE, ToolRisk.EXECUTION, ToolRisk.NETWORK) && !approvedForThisInvocation) {
            return ToolDecision.RequiresApproval("Destructive action requires explicit approval")
        }
        if (tool.requiresApproval && !approvedForThisInvocation) {
            return ToolDecision.RequiresApproval("User approval is required")
        }
        return ToolDecision.Allowed
    }
}
