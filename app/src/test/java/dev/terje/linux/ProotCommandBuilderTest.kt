package dev.terje.linux

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ProotCommandBuilderTest {
    @Test fun rejectsWorkingDirectoryTraversal() {
        val root = Files.createTempDirectory("terje-root").toFile()
        val proot = File(root, "proot").apply { writeText("#!/bin/sh"); setExecutable(true) }
        try {
            val builder = ProotCommandBuilder(proot, root, emptyMap())
            val error = runCatching { builder.build(listOf("/bin/sh"), "/../../outside") }.exceptionOrNull()
            assertTrue(error is IllegalArgumentException)
        } finally { root.deleteRecursively() }
    }
}
