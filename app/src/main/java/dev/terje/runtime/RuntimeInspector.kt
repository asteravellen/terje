package dev.terje.runtime

import dev.terje.engine.process.ProcessExecutor
import dev.terje.linux.BindMount
import dev.terje.linux.ProotCommandBuilder
import java.io.File
import java.time.Duration

class RuntimeInspector(private val executor: ProcessExecutor = ProcessExecutor()) {
    fun inspect(
        rootfs: File,
        prootExecutable: File,
        hostEnvironment: Map<String, String>,
        descriptor: RuntimeDescriptor
    ): RuntimeStatus {
        val mounts = listOf(
            BindMount(File("/dev"), "/dev"),
            BindMount(File("/proc"), "/proc"),
            BindMount(File("/sys"), "/sys")
        )
        val command = runCatching {
            ProotCommandBuilder(prootExecutable, rootfs, hostEnvironment, mounts).build(
                command = listOf(descriptor.executable) + descriptor.versionArguments,
                workingDirectory = "/root",
                timeout = Duration.ofSeconds(10),
                outputLimitBytes = 64 * 1024
            )
        }.getOrElse {
            return RuntimeStatus(descriptor, installed = false, versionOutput = it.message)
        }
        val result = executor.execute(command)
        return RuntimeStatus(
            descriptor,
            installed = result.exitCode == 0 && !result.timedOut,
            versionOutput = (result.stdout + result.stderr).trim().takeIf { it.isNotBlank() }
        )
    }
}
