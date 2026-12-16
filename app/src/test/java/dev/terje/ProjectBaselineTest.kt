package dev.terje

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectBaselineTest {
    @Test
    fun applicationIdNamespaceIsStable() {
        assertEquals("dev.terje", BuildConfig.APPLICATION_ID.removeSuffix(".debug"))
    }
}
