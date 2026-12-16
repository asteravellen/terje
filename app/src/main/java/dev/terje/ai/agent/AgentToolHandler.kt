package dev.terje.ai.agent

import dev.terje.ai.security.AgentTool

interface AgentToolHandler {
    val definition: AgentTool
    fun execute(arguments: Map<String, String>): String
}
