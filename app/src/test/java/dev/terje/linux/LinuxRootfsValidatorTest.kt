package dev.terje.linux

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class LinuxRootfsValidatorTest {
    @Test fun acceptsCompleteExecutableRootfs() {
        val root = createRootfs()
        try {
            assertNull(LinuxRootfsValidator.validate(root))
        } finally { root.deleteRecursively() }
    }

    @Test fun acceptsAbsoluteSymlinkResolvedInsideGuestRoot() {
        val root = createRootfs()
        try {
            File(root, "bin/sh").delete()
            File(root, "bin/busybox").apply { writeText("#!/bin/sh\n"); setExecutable(true) }
            Files.createSymbolicLink(File(root, "bin/sh").toPath(), Paths.get("/bin/busybox"))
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

    @Test fun rejectsAbsoluteSymlinkWhoseGuestTargetIsMissing() {
        val root = createRootfs()
        try {
            File(root, "bin/sh").delete()
            Files.createSymbolicLink(File(root, "bin/sh").toPath(), Paths.get("/system/bin/sh"))
            assertEquals(
                "Linux root filesystem is incomplete: bin/sh is missing or not executable",
                LinuxRootfsValidator.validate(root)
            )
        } finally { root.deleteRecursively() }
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
