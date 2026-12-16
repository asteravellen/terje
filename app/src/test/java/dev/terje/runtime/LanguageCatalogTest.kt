package dev.terje.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageCatalogTest {
    @Test
    fun catalogContainsFiveHundredUniqueTargets() {
        assertEquals(500, LanguageCatalog.languages.size)
        assertEquals(500, LanguageCatalog.languages.map { it.id }.toSet().size)
        assertEquals(500, LanguageCatalog.languages.map { it.name }.toSet().size)
    }

    @Test
    fun allTargetsRemainPlannedUntilToolchainsAreVerified() {
        assertTrue(LanguageCatalog.languages.all {
            it.supportState == LanguageSupportState.PLANNED
        })
    }

    @Test
    fun searchFindsLanguagesByNameAndCategory() {
        assertNotNull(LanguageCatalog.get("c-plus-plus"))
        assertTrue(LanguageCatalog.search("python").any { it.name == "Python" })
        assertTrue(
            LanguageCatalog.search("functional").all {
                it.category == LanguageCategory.FUNCTIONAL_LOGIC_PROOF
            }
        )
    }
}
