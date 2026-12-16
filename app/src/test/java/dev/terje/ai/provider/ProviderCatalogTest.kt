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
}
