package dev.terje.linux

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class LinuxRootfsValidatorTest {
    @Test fun acceptsCompleteExecutableRootfs() {
        val root = createRootfs()
        try {
            assertNull(LinuxRootfsValidator.validate(root))
        } finally { root.deleteRecursively() }
    }

    @Test fun rejectsMissingPackageManager() {
        val root = createRootfs()
        try {
            File(root, "sbin/apk").delete()
            assertEquals(
                "Linux root filesystem is incomplete: sbin/apk is missing or not executable",
                LinuxRootfsValidator.validate(root)
            )
        } finally { root.deleteRecursively() }
    }

    @Test fun rejectsExecutableEscapingRootfs() {
        val root = createRootfs()
        val outside = File.createTempFile("terje-outside", ".sh")
        try {
            outside.setExecutable(true)
            File(root, "bin/sh").delete()
            Files.createSymbolicLink(File(root, "bin/sh").toPath(), outside.toPath())
            assertEquals(
                "Linux executable escapes its root filesystem: bin/sh",
                LinuxRootfsValidator.validate(root)
            )
        } finally {
            root.deleteRecursively()
            outside.delete()
        }
    }

    private fun createRootfs(): File {
        val root = Files.createTempDirectory("terje-rootfs").toFile()
        listOf("etc", "usr/bin", "bin", "sbin").forEach { File(root, it).mkdirs() }
        listOf("bin/sh", "usr/bin/env", "sbin/apk").forEach {
            File(root, it).apply { writeText("#!/bin/sh\n"); setExecutable(true) }
        }
        return root
    }
}
