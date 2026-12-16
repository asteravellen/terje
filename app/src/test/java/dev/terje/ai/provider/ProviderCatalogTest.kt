package dev.terje.ai.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderCatalogTest {
    @Test fun catalogIdsAreUnique() {
        val ids = ProviderCatalog.providers.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun catalogDescribesMultipleProtocols() {
        assertTrue(ProviderCatalog.providers.any { it.protocol == ProviderProtocol.OPENAI_CHAT_COMPLETIONS })
        assertTrue(ProviderCatalog.providers.any { it.protocol == ProviderProtocol.ANTHROPIC_MESSAGES })
        assertTrue(ProviderCatalog.providers.any { it.protocol == ProviderProtocol.GEMINI_GENERATE_CONTENT })
    }

    @Test fun providerConfigRejectsInsecureRemoteEndpoints() {
        val error = runCatching {
            ProviderConfig("bad", "Bad", "http://example.com/v1", "model", "secret:bad")
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }
    @Test fun factorySelectsNativeProtocolAdapters() {
        val anthropic = ProviderCatalog.providers.first { it.id == "anthropic" }
        val gemini = ProviderCatalog.providers.first { it.id == "gemini" }
        val anthropicConfig = ProviderConfig("anthropic", "Anthropic", anthropic.defaultBaseUrl, "claude-sonnet", "secret:a")
        val geminiConfig = ProviderConfig("gemini", "Gemini", gemini.defaultBaseUrl, "gemini-flash", "secret:g")
        assertTrue(ConfiguredProviderFactory.create(anthropicConfig, anthropic, "key") is NativeProtocolProvider)
        assertTrue(ConfiguredProviderFactory.create(geminiConfig, gemini, "key") is NativeProtocolProvider)
    }

    @Test fun factoryAllowsUnauthenticatedLocalProvider() {
        val local = ProviderCatalog.providers.first { it.id == "ollama" }
        val config = ProviderConfig("ollama", "Ollama", local.defaultBaseUrl, "llama3.2", "secret:ollama")
        assertTrue(ConfiguredProviderFactory.create(config, local, null) is OpenAiCompatibleProvider)
    }

}
