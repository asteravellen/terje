package dev.terje.linux

import java.io.File
import java.security.MessageDigest

object BootstrapVerifier {
    fun verifySha256(file: File, expected: String): Boolean {
        require(expected.matches(Regex("^[a-fA-F0-9]{64}$")))
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        return actual.equals(expected, ignoreCase = true)
    }
}
