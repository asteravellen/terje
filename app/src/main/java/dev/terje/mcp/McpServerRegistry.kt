package dev.terje.mcp

import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory registry for configured MCP servers.
 *
 * This stores configuration only; transport negotiation and tool discovery are
 * handled by the MCP client layer and are intentionally not implied here.
 */
class McpServerRegistry(initial: Iterable<McpServerConfig> = emptyList()) {
    private val servers = ConcurrentHashMap<String, McpServerConfig>()

    init {
        initial.forEach { config ->
            require(servers.putIfAbsent(config.id, config) == null) {
                "Duplicate MCP server id: ${config.id}"
            }
        }
    }

    fun all(): List<McpServerConfig> = servers.values.sortedBy { it.name.lowercase() }

    fun get(id: String): McpServerConfig? = servers[id]

    fun upsert(config: McpServerConfig) {
        servers[config.id] = config
    }

    fun setEnabled(id: String, enabled: Boolean): McpServerConfig? {
        while (true) {
            val current = servers[id] ?: return null
            val updated = current.copy(enabled = enabled)
            if (servers.replace(id, current, updated)) return updated
        }
    }

    fun remove(id: String): Boolean = servers.remove(id) != null
}
