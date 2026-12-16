package dev.terje.ai.security

data class AgentTool(
    val name: String,
    val description: String,
    val risk: ToolRisk,
    val requiresApproval: Boolean,
    val workspaceScoped: Boolean = true
)

data class ToolInvocation(val toolName: String, val arguments: Map<String, String>)
