package dev.terje.linux

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class BootstrapVerifierTest {
    @Test fun verifiesPinnedSha256() {
        val file = File.createTempFile("terje", ".bin")
        try {
            file.writeText("terje-bootstrap")
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(file.readBytes()).joinToString("") { "%02x".format(it) }
            assertTrue(BootstrapVerifier.verifySha256(file, digest))
        } finally { file.delete() }
    }
}
