package dev.terje.workspace.archive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class SafeZipExtractorTest {
    @Test fun extractsNormalArchive() {
        val archive = File.createTempFile("terje", ".zip")
        val output = File.createTempFile("terje-out", "").apply { delete(); mkdirs() }
        try {
            ZipOutputStream(archive.outputStream()).use {
                it.putNextEntry(ZipEntry("project/README.md"))
                it.write("hello".toByteArray())
                it.closeEntry()
            }
            val report = SafeZipExtractor().extract(archive, output)
            assertEquals(1, report.entries)
            assertEquals("hello", File(output, "project/README.md").readText())
        } finally { archive.delete(); output.deleteRecursively() }
    }

    @Test fun rejectsTraversalEntry() {
        val archive = File.createTempFile("terje", ".zip")
        val output = File.createTempFile("terje-out", "").apply { delete(); mkdirs() }
        try {
            ZipOutputStream(archive.outputStream()).use {
                it.putNextEntry(ZipEntry("../escape.txt"))
                it.write("bad".toByteArray())
                it.closeEntry()
            }
            assertThrows(java.io.IOException::class.java) {
                SafeZipExtractor().extract(archive, output)
            }
        } finally { archive.delete(); output.deleteRecursively() }
    }
    @Test fun rejectsFileDirectoryCollisions() {
        val archive = File.createTempFile("terje", ".zip")
        val output = File.createTempFile("terje-out", "").apply { delete(); mkdirs() }
        try {
            ZipOutputStream(archive.outputStream()).use {
                it.putNextEntry(ZipEntry("node"))
                it.write("file".toByteArray())
                it.closeEntry()
                it.putNextEntry(ZipEntry("node/child.txt"))
                it.write("child".toByteArray())
                it.closeEntry()
            }
            assertThrows(java.io.IOException::class.java) {
                SafeZipExtractor().extract(archive, output)
            }
        } finally { archive.delete(); output.deleteRecursively() }
    }

    @Test fun rejectsDotAndEmptyPathSegments() {
        val archive = File.createTempFile("terje", ".zip")
        val output = File.createTempFile("terje-out", "").apply { delete(); mkdirs() }
        try {
            ZipOutputStream(archive.outputStream()).use {
                it.putNextEntry(ZipEntry("folder//file.txt"))
                it.write("bad".toByteArray())
                it.closeEntry()
            }
            assertThrows(java.io.IOException::class.java) {
                SafeZipExtractor().extract(archive, output)
            }
        } finally { archive.delete(); output.deleteRecursively() }
    }

}
