package dev.terje.ai.security

class ToolRegistry {
    private val tools = linkedMapOf<String, AgentTool>()
    @Synchronized fun register(tool: AgentTool) {
        require(tool.name.matches(Regex("^[a-z][a-z0-9_.-]{1,63}$")))
        require(tools.putIfAbsent(tool.name, tool) == null) { "Tool already registered: ${tool.name}" }
    }
    @Synchronized fun get(name: String): AgentTool? = tools[name]
    @Synchronized fun all(): List<AgentTool> = tools.values.toList()
}
