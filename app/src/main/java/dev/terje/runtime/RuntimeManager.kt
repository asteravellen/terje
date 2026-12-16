package dev.terje.runtime

import dev.terje.engine.process.ProcessResult
import dev.terje.linux.LinuxPackageManager
import java.io.File

class RuntimeManager(
    private val packageManager: LinuxPackageManager,
    private val inspector: RuntimeInspector,
    private val rootfs: File,
    private val prootExecutable: File,
    private val hostEnvironment: Map<String, String>
) {
    fun list(): List<RuntimeStatus> = RuntimeCatalog.runtimes.map { runtime ->
        inspector.inspect(rootfs, prootExecutable, hostEnvironment, runtime)
    }

    fun inspect(id: String): RuntimeStatus {
        val runtime = RuntimeCatalog.get(id) ?: throw IllegalArgumentException("Unknown runtime: $id")
        return inspector.inspect(rootfs, prootExecutable, hostEnvironment, runtime)
    }

    fun install(id: String): RuntimeStatus {
        val runtime = RuntimeCatalog.get(id) ?: throw IllegalArgumentException("Unknown runtime: $id")
        val result: ProcessResult = packageManager.install(runtime.packages)
        if (result.timedOut || result.exitCode != 0) {
            throw IllegalStateException("Runtime installation failed: ${result.stderr.ifBlank { result.stdout }.take(2000)}")
        }
        return inspector.inspect(rootfs, prootExecutable, hostEnvironment, runtime)
    }

    fun uninstall(id: String): RuntimeStatus {
        val runtime = RuntimeCatalog.get(id) ?: throw IllegalArgumentException("Unknown runtime: $id")
        val result: ProcessResult = packageManager.remove(runtime.packages)
        if (result.timedOut || result.exitCode != 0) {
            throw IllegalStateException("Runtime removal failed: " + result.stderr.ifBlank { result.stdout }.take(2000))
        }
        return inspector.inspect(rootfs, prootExecutable, hostEnvironment, runtime)
    }

    fun updatePackageIndexes(): ProcessResult = packageManager.updateIndexes()
}
