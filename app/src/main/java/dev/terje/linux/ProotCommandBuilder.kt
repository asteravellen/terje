package dev.terje.linux

import dev.terje.engine.process.CommandSpec
import java.io.File
import java.time.Duration

/**
 * Builds argv for PRoot. No shell string is constructed here: callers provide
 * an executable and argument vector. The PRoot binary/rootfs are supplied by
 * a separately verified bootstrap package.
 */
class ProotCommandBuilder(
    private val prootExecutable: File,
    private val rootfs: File,
    private val hostEnvironment: Map<String, String>,
    private val bindMounts: List<BindMount> = emptyList()
) {
    fun build(
        command: List<String>,
        workingDirectory: String = "/root",
        extraEnvironment: Map<String, String> = emptyMap(),
        timeout: Duration = Duration.ofMinutes(10),
        outputLimitBytes: Long = 4L * 1024 * 1024
    ): CommandSpec {
        require(prootExecutable.isFile && prootExecutable.canExecute()) { "PRoot binary is not installed" }
        require(rootfs.isDirectory) { "Linux root filesystem is not installed" }
        require(command.isNotEmpty() &&
            command.first().matches(Regex("^[A-Za-z0-9_./+-]+$")) &&
            !command.first().split('/').contains("..")) {
            "Linux executable must be a safe command name or rootfs-relative path"
        }
        require(workingDirectory.startsWith("/") && !workingDirectory.split('/').contains("..")) {
            "Invalid Linux working directory"
        }
        val guestWorkingDirectory = File(rootfs, workingDirectory.removePrefix("/")).canonicalFile
        val canonicalRoot = rootfs.canonicalFile
        require(guestWorkingDirectory.path == canonicalRoot.path ||
            guestWorkingDirectory.path.startsWith(canonicalRoot.path + File.separator)) {
            "Working directory escapes the Linux root filesystem"
        }

        val arguments = mutableListOf("-0", "-r", canonicalRoot.absolutePath, "-w", workingDirectory)
        bindMounts.forEach { mount ->
            require(mount.hostPath.exists()) { "Bind mount source does not exist: ${mount.hostPath}" }
            val guestMount = File(canonicalRoot, mount.guestPath.removePrefix("/")).canonicalFile
            require(guestMount.path == canonicalRoot.path ||
                guestMount.path.startsWith(canonicalRoot.path + File.separator)) {
                "Bind mount target escapes the Linux root filesystem"
            }
            if (!guestMount.exists() && !guestMount.mkdirs()) {
                throw IllegalStateException("Cannot create guest bind mount target: ${mount.guestPath}")
            }
            arguments += "-b"
            arguments += "${mount.hostPath.absolutePath}:${mount.guestPath}"
        }
        val guestEnvironment = mapOf(
            "HOME" to "/root",
            "USER" to "root",
            "PATH" to "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
            "TERM" to "xterm-256color",
            "LANG" to "C.UTF-8",
            "TMPDIR" to "/tmp"
        ) + extraEnvironment

        arguments += "--"
        arguments += "/usr/bin/env"
        arguments += "-i"
        guestEnvironment.forEach { (key, value) -> arguments += "$key=$value" }
        arguments += command

        return CommandSpec(
            executable = prootExecutable.absolutePath,
            arguments = arguments,
            workingDirectory = canonicalRoot,
            environment = hostEnvironment,
            timeout = timeout,
            outputLimitBytes = outputLimitBytes
        )
    }
}
