package dev.terje.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RuntimeCatalogTest {
    @Test
    fun catalogHasUniqueRuntimeIdsAndValidPackageNames() {
        val runtimes = RuntimeCatalog.runtimes
        assertTrue(runtimes.size >= 20)
        assertEquals(runtimes.size, runtimes.map { it.id }.toSet().size)
        assertTrue(runtimes.all { it.id.isNotBlank() && it.displayName.isNotBlank() })
        assertTrue(runtimes.all { runtime ->
            runtime.packages.isNotEmpty() &&
                runtime.packages.all { it.matches(Regex("^[A-Za-z0-9+_.-]{1,100}$")) }
        })
    }

    @Test
    fun coreToolchainsAreDiscoverable() {
        listOf("python", "node", "clang", "gcc", "g++", "go", "rustc", "cargo", "java", "javac", "bash")
            .forEach { assertNotNull("Missing runtime: $it", RuntimeCatalog.get(it)) }
    }

    @Test
    fun searchMatchesDisplayNamesAndPackageNames() {
        assertTrue(RuntimeCatalog.search("Python").any { it.id == "python" })
        assertTrue(RuntimeCatalog.search("openjdk17").any { it.id == "javac" })
        assertTrue(RuntimeCatalog.search("clang++").any { it.id == "clang++" })
    }

    @Test
    fun emptySearchReturnsAllRuntimes() {
        assertEquals(RuntimeCatalog.runtimes, RuntimeCatalog.search("  "))
    }
}
