package dev.terje.engine.process

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ProcessSupervisorTest {
    @Test fun capturesProcessOutputAndExitCode() {
        val root = Files.createTempDirectory("terje-process").toFile()
        try {
            val supervisor = ProcessSupervisor()
            val id = supervisor.start(
                LongRunningProcessSpec(
                    executable = "/bin/sh",
                    arguments = listOf("-c", "printf terje; exit 7"),
                    workingDirectory = root,
                    environment = mapOf("PATH" to "/bin:/usr/bin")
                )
            )
            var snapshot: ProcessSnapshot? = null
            repeat(50) {
                snapshot = supervisor.snapshot(id)
                if (snapshot?.running == false) return@repeat
                Thread.sleep(20)
            }
            assertTrue(snapshot?.running == false)
            assertTrue(snapshot?.exitCode == 7)
            assertTrue(snapshot?.output?.contains("terje") == true)
        } finally { root.deleteRecursively() }
    }
}
