package dev.terje.workspace.files

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.nio.file.Files

class WorkspaceFileServiceTest {
    @Test fun writesAndReadsWorkspaceFile() {
        val root = Files.createTempDirectory("terje-files").toFile()
        try {
            val service = WorkspaceFileService(root)
            service.writeText("src/main.kt", "fun main() = Unit")
            assertEquals("fun main() = Unit", service.readText("src/main.kt"))
        } finally { root.deleteRecursively() }
    }

    @Test fun createsFilesAndDirectories() {
        val root = Files.createTempDirectory("terje-files").toFile()
        try {
            val service = WorkspaceFileService(root)
            service.createDirectory("src")
            service.createFile("src/main.kt")
            assertTrue(File(root, "src/main.kt").isFile)
            assertThrows(java.io.IOException::class.java) { service.createFile("src/main.kt") }
        } finally { root.deleteRecursively() }
    }

    @Test fun renamesEntryAndReturnsWorkspaceRelativePath() {
        val root = Files.createTempDirectory("terje-files").toFile()
        try {
            val service = WorkspaceFileService(root)
            service.writeText("before.txt", "data")
            assertEquals("after.txt", service.rename("before.txt", "after.txt"))
            assertEquals("data", service.readText("after.txt"))
            assertFalse(File(root, "before.txt").exists())
        } finally { root.deleteRecursively() }
    }

    @Test fun rejectsParentTraversal() {
        val root = Files.createTempDirectory("terje-files").toFile()
        try {
            val service = WorkspaceFileService(root)
            assertThrows(IllegalArgumentException::class.java) {
                service.readText("../outside.txt")
            }
        } finally { root.deleteRecursively() }
    }

    @Test fun rejectsSymlinkEscape() {
        val root = Files.createTempDirectory("terje-files").toFile()
        val outside = File.createTempFile("terje-outside", ".txt")
        try {
            Files.createSymbolicLink(File(root, "escape").toPath(), outside.toPath())
            val service = WorkspaceFileService(root)
            assertThrows(IllegalArgumentException::class.java) {
                service.readText("escape")
            }
        } finally { root.deleteRecursively(); outside.delete() }
    }

    @Test fun rejectsInvalidRenameNames() {
        val root = Files.createTempDirectory("terje-files").toFile()
        try {
            val service = WorkspaceFileService(root)
            service.writeText("file.txt", "data")
            assertThrows(IllegalArgumentException::class.java) { service.rename("file.txt", "../bad") }
        } finally { root.deleteRecursively() }
    }
    @Test fun deletingSymlinkUnlinksOnlyTheLinkAndPreservesItsTarget() {
        val root = Files.createTempDirectory("terje-files").toFile()
        val outside = File.createTempFile("terje-outside", ".txt")
        try {
            outside.writeText("must survive")
            Files.createSymbolicLink(File(root, "escape").toPath(), outside.toPath())
            val service = WorkspaceFileService(root)
            service.delete("escape")
            assertFalse(Files.exists(File(root, "escape").toPath(), java.nio.file.LinkOption.NOFOLLOW_LINKS))
            assertTrue(outside.isFile)
            assertEquals("must survive", outside.readText())
        } finally {
            root.deleteRecursively()
            outside.delete()
        }
    }

    @Test fun rejectsSymlinksEvenWhenTargetIsInsideWorkspace() {
        val root = Files.createTempDirectory("terje-files").toFile()
        try {
            File(root, "real.txt").writeText("protected")
            Files.createSymbolicLink(File(root, "alias.txt").toPath(), File(root, "real.txt").toPath())
            val service = WorkspaceFileService(root)
            assertThrows(IllegalArgumentException::class.java) { service.readText("alias.txt") }
            assertThrows(IllegalArgumentException::class.java) { service.writeText("alias.txt", "overwrite") }
            assertEquals("protected", File(root, "real.txt").readText())
        } finally { root.deleteRecursively() }
    }

}
