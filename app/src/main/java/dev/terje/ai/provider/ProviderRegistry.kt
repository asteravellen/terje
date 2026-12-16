package dev.terje.ai.provider

import java.util.concurrent.ConcurrentHashMap

class ProviderRegistry {
    private val providers = ConcurrentHashMap<String, AiProvider>()
    fun register(provider: AiProvider) {
        require(provider.id.isNotBlank())
        providers[provider.id] = provider
    }
    fun remove(id: String) { providers.remove(id) }
    fun get(id: String): AiProvider? = providers[id]
    fun all(): List<AiProvider> = providers.values.sortedBy { it.displayName }
}
