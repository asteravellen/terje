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
    @Test fun rejectsInvalidEnvironmentAndNulArguments() {
        val root = Files.createTempDirectory("terje-process").toFile()
        try {
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                LongRunningProcessSpec(
                    executable = "/bin/sh",
                    arguments = emptyList(),
                    workingDirectory = root,
                    environment = mapOf("BAD=KEY" to "value")
                )
            }
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                LongRunningProcessSpec(
                    executable = "/bin/sh",
                    arguments = listOf("-c", "echo\\u0000bad"),
                    workingDirectory = root
                )
            }
        } finally { root.deleteRecursively() }
    }

    @Test fun enforcesConcurrentProcessLimit() {
        val root = Files.createTempDirectory("terje-process").toFile()
        val supervisor = ProcessSupervisor(maxConcurrentProcesses = 1, maxTrackedProcesses = 2)
        try {
            val id = supervisor.start(
                LongRunningProcessSpec(
                    executable = "/bin/sh",
                    arguments = listOf("-c", "sleep 5"),
                    workingDirectory = root,
                    environment = mapOf("PATH" to "/bin:/usr/bin")
                )
            )
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                supervisor.start(
                    LongRunningProcessSpec(
                        executable = "/bin/sh",
                        arguments = listOf("-c", "sleep 5"),
                        workingDirectory = root,
                        environment = mapOf("PATH" to "/bin:/usr/bin")
                    )
                )
            }
            assertTrue(supervisor.stop(id, 100))
        } finally { root.deleteRecursively() }
    }

}
