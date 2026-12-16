package dev.terje.linux

import dev.terje.engine.process.ProcessExecutor
import dev.terje.engine.process.ProcessResult
import java.time.Duration

interface LinuxPackageManager {
    fun updateIndexes(): ProcessResult
    fun install(packages: List<String>): ProcessResult
    fun remove(packages: List<String>): ProcessResult
    fun search(query: String): ProcessResult
}

class ApkPackageManager(
    private val commands: ProotCommandBuilder,
    private val executor: ProcessExecutor = ProcessExecutor()
) : LinuxPackageManager {
    override fun updateIndexes() = run(listOf("/sbin/apk", "update"))

    override fun install(packages: List<String>): ProcessResult {
        validatePackages(packages)
        require(packages.isNotEmpty())
        return run(listOf("/sbin/apk", "add", "--no-progress") + packages)
    }

    override fun remove(packages: List<String>): ProcessResult {
        validatePackages(packages)
        require(packages.isNotEmpty())
        return run(listOf("/sbin/apk", "del") + packages)
    }

    override fun search(query: String): ProcessResult {
        require(query.matches(Regex("^[A-Za-z0-9+_.-]{1,100}$")))
        return run(listOf("/sbin/apk", "search", query))
    }

    private fun validatePackages(packages: List<String>) {
        require(packages.all { it.matches(Regex("^[A-Za-z0-9+_.-]{1,100}$")) }) {
            "Invalid package name"
        }
    }

    private fun run(command: List<String>) = executor.execute(
        commands.build(command, timeout = Duration.ofMinutes(15), outputLimitBytes = 8L * 1024 * 1024)
    )
}
