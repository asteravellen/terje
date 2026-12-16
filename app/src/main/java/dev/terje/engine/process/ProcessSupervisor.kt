package dev.terje.engine.process

import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

data class ProcessSnapshot(
    val id: String,
    val running: Boolean,
    val exitCode: Int?,
    val output: String
)

class ProcessSupervisor(
    private val maxConcurrentProcesses: Int = 8,
    private val maxTrackedProcesses: Int = 64
) {
    init {
        require(maxConcurrentProcesses > 0)
        require(maxTrackedProcesses >= maxConcurrentProcesses)
    }

    private val startLock = Any()
    private data class Running(
        val process: Process,
        val output: BoundedOutput,
        @Volatile var exitCode: Int? = null
    )

    private val processes = ConcurrentHashMap<String, Running>()
    private val ioExecutor = Executors.newCachedThreadPool()

    fun start(spec: LongRunningProcessSpec): String = synchronized(startLock) {
        require(spec.workingDirectory.isDirectory) { "Working directory does not exist" }
        val activeCount = processes.values.count { it.process.isAlive }
        require(activeCount < maxConcurrentProcesses) {
            "TERJE process limit reached ($maxConcurrentProcesses concurrent processes)"
        }
        if (processes.size >= maxTrackedProcesses) {
            processes.entries.firstOrNull { !it.value.process.isAlive }?.let {
                processes.remove(it.key, it.value)
            }
        }
        require(processes.size < maxTrackedProcesses) {
            "TERJE process history is full; stop and forget completed processes before starting another"
        }
        val builder = ProcessBuilder(listOf(spec.executable) + spec.arguments)
            .directory(spec.workingDirectory)
        builder.environment().clear()
        builder.environment().putAll(spec.environment)
        val process = builder.start()
        val id = UUID.randomUUID().toString()
        val output = BoundedOutput(spec.outputLimitBytes)
        val running = Running(process, output)
        processes[id] = running

        ioExecutor.execute { output.collect(process.inputStream, "[stdout] ") }
        ioExecutor.execute { output.collect(process.errorStream, "[stderr] ") }
        ioExecutor.execute {
            running.exitCode = process.waitFor()
        }
        id
    }

    fun snapshot(id: String): ProcessSnapshot? {
        val running = processes[id] ?: return null
        return ProcessSnapshot(id, running.process.isAlive, running.exitCode, running.output.text())
    }

    fun stop(id: String, graceMillis: Long = 2_000): Boolean {
        val running = processes[id] ?: return false
        if (running.process.isAlive) {
            running.process.destroy()
            if (!running.process.waitFor(graceMillis, TimeUnit.MILLISECONDS)) {
                running.process.destroyForcibly()
                running.process.waitFor(graceMillis, TimeUnit.MILLISECONDS)
            }
        }
        return !running.process.isAlive
    }

    fun forget(id: String) {
        val running = processes[id] ?: return
        require(!running.process.isAlive) { "Cannot forget a running process" }
        processes.remove(id, running)
    }

    private class BoundedOutput(private val limit: Long) {
        private val buffer = ByteArrayOutputStream()
        @Volatile private var truncated = false

        fun collect(input: java.io.InputStream, prefix: String) {
            input.buffered().use { stream ->
                val bytes = ByteArray(8192)
                while (true) {
                    val count = stream.read(bytes)
                    if (count < 0) break
                    val prefixBytes = prefix.toByteArray(StandardCharsets.UTF_8)
                    synchronized(buffer) {
                        val remaining = (limit - buffer.size()).coerceAtLeast(0).toInt()
                        if (remaining > 0) {
                            val prefixWritten = minOf(prefixBytes.size, remaining)
                            buffer.write(prefixBytes, 0, prefixWritten)
                            val afterPrefix = (limit - buffer.size()).coerceAtLeast(0).toInt()
                            val contentWritten = minOf(count, afterPrefix)
                            buffer.write(bytes, 0, contentWritten)
                            if (contentWritten < count || prefixWritten < prefixBytes.size) truncated = true
                        } else {
                            truncated = true
                        }
                    }
                }
            }
        }

        fun text(): String = synchronized(buffer) {
            buffer.toString(StandardCharsets.UTF_8.name()) + if (truncated) "\n[output truncated]" else ""
        }
    }
}
