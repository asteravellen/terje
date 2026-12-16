package dev.terje.workspace.setup

import dev.terje.ai.security.AuditEvent
import dev.terje.ai.security.FileAuditLog
import dev.terje.engine.process.ProcessExecutor
import dev.terje.engine.process.ProcessResult
import dev.terje.linux.BindMount
import dev.terje.linux.ProotCommandBuilder
import java.io.File
import java.time.Duration
import java.time.Instant

class ProjectSetupExecutor(
    private val prootExecutable: File,
    private val rootfs: File,
    private val environment: Map<String, String>,
    private val processExecutor: ProcessExecutor = ProcessExecutor(),
    private val auditLog: FileAuditLog? = null
) {
    fun execute(
        projectRoot: File,
        command: PlannedCommand,
        approvedForThisInvocation: Boolean
    ): ProcessResult {
        if (command.requiresApproval && !approvedForThisInvocation) {
            throw SecurityException("User approval is required before running: ${command.label}")
        }
        require(projectRoot.isDirectory) { "Project directory does not exist" }
        val canonicalProject = projectRoot.canonicalFile
        val mounts = listOf(
            BindMount(File("/dev"), "/dev"),
            BindMount(File("/proc"), "/proc"),
            BindMount(File("/sys"), "/sys"),
            BindMount(canonicalProject, "/workspace")
        )
        val builder = ProotCommandBuilder(prootExecutable, rootfs, environment, mounts)
        val spec = builder.build(
            command = listOf(command.executable) + command.arguments,
            workingDirectory = "/workspace",
            timeout = Duration.ofMinutes(15),
            outputLimitBytes = 8L * 1024 * 1024
        )
        val result = processExecutor.execute(spec)
        auditLog?.append(
            AuditEvent(
                timestamp = Instant.now(),
                actor = "user-approved",
                action = "project.setup.command",
                target = command.label,
                outcome = "exit=${result.exitCode};timeout=${result.timedOut}"
            )
        )
        return result
    }
}
