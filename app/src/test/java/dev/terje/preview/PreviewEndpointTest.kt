package dev.terje.preview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PreviewEndpointTest {
    @Test fun buildsLoopbackUrl() {
        assertEquals("http://127.0.0.1:3000", PreviewEndpoint(3000).url)
    }

    @Test fun rejectsNonLoopbackHost() {
        assertThrows(IllegalArgumentException::class.java) {
            PreviewEndpoint(3000, "0.0.0.0")
        }
    }
}
