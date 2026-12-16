package dev.terje.linux

import android.content.Context
import dev.terje.core.model.EngineState
import dev.terje.engine.terminal.TerminalSessionHandle
import dev.terje.engine.terminal.TerjeTerminalSessionFactory
import java.io.File

class LinuxTerminalLauncher(context: Context) {
    private val environment = AppLinuxEnvironment(context.applicationContext)
    private val sessionFactory = TerjeTerminalSessionFactory(context.applicationContext)

    fun state(): EngineState = environment.state()

    fun launch(onFinished: (com.termux.terminal.TerminalSession) -> Unit = {}): TerminalSessionHandle {
        val state = environment.state()
        check(state is EngineState.Ready) { "Linux environment is not ready: $state" }

        val mounts = listOf(
            BindMount(File("/dev"), "/dev"),
            BindMount(File("/proc"), "/proc"),
            BindMount(File("/sys"), "/sys")
        )
        val command = ProotCommandBuilder(
            prootExecutable = environment.prootExecutable(),
            rootfs = environment.rootDirectory(),
            baseEnvironment = environment.environmentVariables(),
            bindMounts = mounts
        ).build(
            command = listOf("/bin/sh", "-l"),
            workingDirectory = "/root"
        )

        val argv = listOf(command.executable) + command.arguments
        return sessionFactory.create(
            executable = command.executable,
            workingDirectory = environment.rootDirectory().absolutePath,
            arguments = argv,
            environment = command.environment,
            onFinished = onFinished
        )
    }
}
