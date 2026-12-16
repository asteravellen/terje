package dev.terje.linux

import android.content.Context
import android.os.Build
import dev.terje.core.model.EngineState
import dev.terje.storage.WorkspacePaths
import java.io.File

class AppLinuxEnvironment(context: Context) : LinuxEnvironment {
    private val appContext = context.applicationContext
    private val paths = WorkspacePaths(appContext)
    private val rootfs = File(paths.linuxRoot, "rootfs")
    private val nativeDirectory = File(appContext.applicationInfo.nativeLibraryDir)
    private val proot = File(nativeDirectory, "libproot.so")
    private val loader = File(nativeDirectory, "libproot-loader.so")
    private val loader32 = File(nativeDirectory, "libproot-loader32.so")
    private val prootTemp = File(paths.cache, "proot-tmp")

    override fun state(): EngineState {
        if (!rootfs.isDirectory) return EngineState.Missing
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
        if (abi != "arm64-v8a") return EngineState.Failed("Linux runtime currently targets ARM64; device ABI is $abi")
        if (!proot.isFile || !proot.canExecute()) {
            return EngineState.Failed("PRoot executable is missing or not executable in the app native library directory")
        }
        if (!loader.isFile || !loader.canRead()) return EngineState.Failed("PRoot ELF loader is missing or unreadable")
        LinuxRootfsValidator.validate(rootfs)?.let { return EngineState.Failed(it) }
        if (!prootTemp.exists() && !prootTemp.mkdirs()) {
            return EngineState.Failed("Cannot create PRoot temporary directory")
        }
        if (!prootTemp.isDirectory || !prootTemp.canWrite()) {
            return EngineState.Failed("PRoot temporary directory is not writable")
        }
        return EngineState.Ready(rootfs.absolutePath, abi)
    }

    override fun rootDirectory(): File = rootfs
    override fun shellExecutable(): File = File(rootfs, "bin/sh")

    /** Host-only variables required by the Android PRoot binary and its loader. */
    override fun environmentVariables(): Map<String, String> {
        check(state() is EngineState.Ready) { "Linux environment is not ready" }
        val androidVariables = listOf(
            "ANDROID_DATA",
            "ANDROID_ROOT",
            "ANDROID_RUNTIME_ROOT",
            "ANDROID_TZDATA_ROOT",
            "BOOTCLASSPATH"
        ).mapNotNull { name -> System.getenv(name)?.let { name to it } }.toMap()

        val existingLibraryPath = System.getenv("LD_LIBRARY_PATH").orEmpty()
        val values = mutableMapOf(
            "PATH" to "/system/bin:/system/xbin",
            "PROOT_LOADER" to loader.absolutePath,
            "PROOT_TMP_DIR" to prootTemp.absolutePath,
            "LD_LIBRARY_PATH" to listOf(nativeDirectory.absolutePath, existingLibraryPath)
                .filter { it.isNotBlank() }.joinToString(":")
        )
        if (loader32.isFile) values["PROOT_LOADER_32"] = loader32.absolutePath
        values.putAll(androidVariables)
        return values
    }

    fun prootExecutable(): File = proot
}
