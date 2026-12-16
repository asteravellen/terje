package dev.terje.runtime

import dev.terje.engine.process.CommandSpec
import dev.terje.engine.process.ProcessExecutor
import java.io.File
import java.time.Duration

class RuntimeInspector(private val executor: ProcessExecutor = ProcessExecutor()) {
    fun inspect(root: File, descriptor: RuntimeDescriptor, environment: Map<String, String>): RuntimeStatus {
        val executable = File(root, descriptor.executable)
        if (!executable.isFile || !executable.canExecute()) {
            return RuntimeStatus(descriptor, installed = false)
        }
        val result = executor.execute(
            CommandSpec(
                executable = executable.absolutePath,
                arguments = descriptor.versionArguments,
                workingDirectory = root,
                environment = environment,
                timeout = Duration.ofSeconds(10),
                outputLimitBytes = 64 * 1024
            )
        )
        return RuntimeStatus(
            descriptor,
            installed = result.exitCode == 0 && !result.timedOut,
            versionOutput = (result.stdout + result.stderr).trim().takeIf { it.isNotBlank() }
        )
    }
}
