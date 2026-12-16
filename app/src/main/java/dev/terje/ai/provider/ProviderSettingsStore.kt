package dev.terje.ai.provider

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Persists provider metadata separately from API credentials. */
class ProviderSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("terje_providers", Context.MODE_PRIVATE)
    private val secrets = dev.terje.storage.SecretStore(context.applicationContext)

    fun all(): List<ProviderConfig> {
        val array = JSONArray(preferences.getString("configs", "[]") ?: "[]")
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching {
                    add(ProviderConfig(
                        id = item.getString("id"),
                        displayName = item.getString("displayName"),
                        baseUrl = item.getString("baseUrl"),
                        defaultModel = item.getString("defaultModel"),
                        apiKeyReference = item.getString("apiKeyReference"),
                        enabled = item.optBoolean("enabled", true)
                    ))
                }
            }
        }
    }

    fun save(config: ProviderConfig, apiKey: String?) {
        val updated = all().filterNot { it.id == config.id } + config
        val array = JSONArray()
        updated.sortedBy { it.displayName }.forEach { item ->
            array.put(JSONObject()
                .put("id", item.id).put("displayName", item.displayName)
                .put("baseUrl", item.baseUrl).put("defaultModel", item.defaultModel)
                .put("apiKeyReference", item.apiKeyReference).put("enabled", item.enabled))
        }
        check(preferences.edit().putString("configs", array.toString()).commit()) {
            "Unable to persist provider configuration"
        }
        if (!apiKey.isNullOrBlank()) secrets.put(config.apiKeyReference, apiKey)
    }

    fun remove(id: String) {
        val existing = all().firstOrNull { it.id == id } ?: return
        val array = JSONArray()
        all().filterNot { it.id == id }.forEach { item ->
            array.put(JSONObject()
                .put("id", item.id).put("displayName", item.displayName)
                .put("baseUrl", item.baseUrl).put("defaultModel", item.defaultModel)
                .put("apiKeyReference", item.apiKeyReference).put("enabled", item.enabled))
        }
        check(preferences.edit().putString("configs", array.toString()).commit()) {
            "Unable to update provider configuration"
        }
        secrets.remove(existing.apiKeyReference)
    }
}
