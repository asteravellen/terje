package dev.terje.linux

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.nio.file.Files

class SafeTarExtractorTest {
    @Test fun extractsRegularRootfsFiles() {
        val archive = File.createTempFile("terje-rootfs", ".tar.gz")
        val root = Files.createTempDirectory("terje-rootfs").toFile()
        try {
            GzipCompressorOutputStream(archive.outputStream()).use { gzip ->
                TarArchiveOutputStream(gzip).use { tar ->
                    val bytes = "NAME=Alpine".toByteArray()
                    val entry = TarArchiveEntry("etc/os-release").apply {
                        size = bytes.size.toLong()
                        mode = 0b110100100
                    }
                    tar.putArchiveEntry(entry)
                    tar.write(bytes)
                    tar.closeArchiveEntry()
                }
            }
            val report = SafeTarExtractor().extractGzip(archive, root)
            assertEquals("NAME=Alpine", File(root, "etc/os-release").readText())
            assertEquals(1, report.entries)
        } finally { archive.delete(); root.deleteRecursively() }
    }

    @Test fun rejectsTarPathTraversal() {
        val archive = File.createTempFile("terje-rootfs", ".tar.gz")
        val root = Files.createTempDirectory("terje-rootfs").toFile()
        try {
            GzipCompressorOutputStream(archive.outputStream()).use { gzip ->
                TarArchiveOutputStream(gzip).use { tar ->
                    val bytes = byteArrayOf(1)
                    val entry = TarArchiveEntry("../outside").apply { size = 1 }
                    tar.putArchiveEntry(entry)
                    tar.write(bytes)
                    tar.closeArchiveEntry()
                }
            }
            assertThrows(java.io.IOException::class.java) {
                SafeTarExtractor().extractGzip(archive, root)
            }
        } finally { archive.delete(); root.deleteRecursively() }
    }
}
