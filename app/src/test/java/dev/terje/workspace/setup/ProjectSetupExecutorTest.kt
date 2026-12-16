package dev.terje.workspace.setup

import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ProjectSetupExecutorTest {
    @Test fun refusesUnapprovedCommandBeforeRuntimeAccess() {
        val root = Files.createTempDirectory("terje-project").toFile()
        try {
            val executor = ProjectSetupExecutor(
                prootExecutable = File(root, "missing-proot"),
                rootfs = File(root, "missing-rootfs"),
                environment = emptyMap()
            )
            assertThrows(SecurityException::class.java) {
                executor.execute(
                    root,
                    PlannedCommand("Install dependencies", "npm", listOf("install")),
                    approvedForThisInvocation = false
                )
            }
        } finally { root.deleteRecursively() }
    }
}
