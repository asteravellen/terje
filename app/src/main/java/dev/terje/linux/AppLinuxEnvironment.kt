package dev.terje.linux

import android.content.Context
import dev.terje.core.model.EngineState
import dev.terje.storage.WorkspacePaths
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption

class AppLinuxEnvironment(context: Context) : LinuxEnvironment {
    private val paths = WorkspacePaths(context.applicationContext)
    private val rootfs = File(paths.linuxRoot, "rootfs")
    private val proot = File(paths.root, "bin/proot")

    override fun state(): EngineState {
        if (!rootfs.isDirectory) return EngineState.Missing
        if (!proot.isFile || !proot.canExecute()) return EngineState.Failed("PRoot executable is not installed")
        val required = listOf("etc", "usr", "bin")
        if (required.any { !Files.exists(rootfs.toPath().resolve(it), LinkOption.NOFOLLOW_LINKS) }) {
            return EngineState.Failed("Linux root filesystem is incomplete")
        }
        return EngineState.Ready(rootfs.absolutePath, android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown")
    }

    override fun rootDirectory(): File = rootfs
    override fun shellExecutable(): File = File(rootfs, "bin/sh")
    override fun environmentVariables(): Map<String, String> = mapOf(
        "HOME" to "/root",
        "PATH" to "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
        "TERM" to "xterm-256color",
        "LANG" to "C.UTF-8",
        "TMPDIR" to "/tmp"
    )

    fun prootExecutable(): File = proot
}
