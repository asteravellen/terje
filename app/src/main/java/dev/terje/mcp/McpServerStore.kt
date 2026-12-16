package dev.terje.mcp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import dev.terje.storage.SecretStore

/** Persists non-secret MCP connection metadata. Authentication is not stored here. */
class McpServerStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("terje_mcp_servers", Context.MODE_PRIVATE)
    private val secrets = SecretStore(context.applicationContext)

    fun all(): List<McpServerConfig> {
        val array = runCatching { JSONArray(preferences.getString("servers", "[]") ?: "[]") }
            .getOrElse { JSONArray() }
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching {
                    add(
                        McpServerConfig(
                            id = item.getString("id"),
                            name = item.getString("name"),
                            endpoint = item.getString("endpoint"),
                            transport = McpTransport.valueOf(item.getString("transport")),
                            enabled = item.optBoolean("enabled", false)
                        )
                    )
                }
            }
        }
    }

    @Synchronized
    fun save(config: McpServerConfig) {
        val updated = all().filterNot { it.id == config.id } + config
        persist(updated)
    }

    @Synchronized
    fun setEnabled(id: String, enabled: Boolean): McpServerConfig? {
        val existing = all()
        val current = existing.firstOrNull { it.id == id } ?: return null
        val updated = current.copy(enabled = enabled)
        persist(existing.map { if (it.id == id) updated else it })
        return updated
    }

    fun saveBearerToken(serverId: String, token: String) {
        require(serverId.isNotBlank())
        if (token.isNotBlank()) secrets.put("mcp:" + serverId, token)
    }

    fun bearerToken(serverId: String): String? = secrets.get("mcp:" + serverId)

    @Synchronized
    fun remove(id: String): Boolean {
        val existing = all()
        if (existing.none { it.id == id }) return false
        persist(existing.filterNot { it.id == id })
        secrets.remove("mcp:" + id)
        return true
    }

    private fun persist(configs: List<McpServerConfig>) {
        val array = JSONArray()
        configs.sortedBy { it.name.lowercase() }.forEach { config ->
            array.put(
                JSONObject()
                    .put("id", config.id)
                    .put("name", config.name)
                    .put("endpoint", config.endpoint)
                    .put("transport", config.transport.name)
                    .put("enabled", config.enabled)
            )
        }
        check(preferences.edit().putString("servers", array.toString()).commit()) {
            "Unable to persist MCP server configuration"
        }
    }
}
