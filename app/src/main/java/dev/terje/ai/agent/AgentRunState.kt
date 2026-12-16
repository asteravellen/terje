package dev.terje.ai.agent

sealed interface AgentRunState {
    data object Idle : AgentRunState
    data class Planning(val task: String) : AgentRunState
    data class AwaitingApproval(val action: String) : AgentRunState
    data class Executing(val action: String) : AgentRunState
    data class Completed(val summary: String) : AgentRunState
    data class Failed(val reason: String) : AgentRunState
    data object Cancelled : AgentRunState
}
