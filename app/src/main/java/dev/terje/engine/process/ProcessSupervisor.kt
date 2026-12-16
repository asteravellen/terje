package dev.terje.engine.process

import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class ProcessSnapshot(
    val id: String,
    val running: Boolean,
    val exitCode: Int?,
    val output: String
)

/**
 * Owns child processes and their output collectors.
 *
 * Call close() when the owning runtime/service is destroyed. The supervisor is
 * deliberately bounded: it limits both concurrent children and retained history.
 */
class ProcessSupervisor(
    private val maxConcurrentProcesses: Int = 8,
    private val maxTrackedProcesses: Int = 64
) : AutoCloseable {
    init {
        require(maxConcurrentProcesses > 0)
        require(maxTrackedProcesses >= maxConcurrentProcesses)
    }

    private val startLock = Any()
    private val closed = AtomicBoolean(false)

    private data class Running(
        val process: Process,
        val output: BoundedOutput,
        @Volatile var exitCode: Int? = null,
        @Volatile var finalized: Boolean = false
    )

    private val processes = ConcurrentHashMap<String, Running>()
    private val ioExecutor = Executors.newCachedThreadPool { task ->
        Thread(task, "terje-process-io").apply { isDaemon = true }
    }

    fun start(spec: LongRunningProcessSpec): String = synchronized(startLock) {
        check(!closed.get()) { "Process supervisor is closed" }
        require(spec.workingDirectory.isDirectory) { "Working directory does not exist" }
        val activeCount = processes.values.count { it.process.isAlive }
        require(activeCount < maxConcurrentProcesses) {
            "TERJE process limit reached ($maxConcurrentProcesses concurrent processes)"
        }
        if (processes.size >= maxTrackedProcesses) {
            processes.entries.firstOrNull { !it.value.process.isAlive && it.value.finalized }?.let {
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
        val running = Running(process, BoundedOutput(spec.outputLimitBytes))
        processes[id] = running

        try {
            val stdout = ioExecutor.submit { running.output.collect(process.inputStream, "[stdout] ") }
            val stderr = ioExecutor.submit { running.output.collect(process.errorStream, "[stderr] ") }
            ioExecutor.execute {
                try {
                    running.exitCode = process.waitFor()
                    stdout.get()
                    stderr.get()
                } finally {
                    if (!process.isAlive && running.exitCode == null) {
                        running.exitCode = runCatching { process.exitValue() }.getOrNull()
                    }
                    running.finalized = true
                }
            }
        } catch (failure: RuntimeException) {
            process.destroyForcibly()
            processes.remove(id)
            throw failure
        }
        id
    }

    fun snapshot(id: String): ProcessSnapshot? {
        val running = processes[id] ?: return null
        return ProcessSnapshot(id, running.process.isAlive || !running.finalized, running.exitCode, running.output.text())
    }

    fun stop(id: String, graceMillis: Long = 2_000): Boolean {
        require(graceMillis >= 0) { "Grace period cannot be negative" }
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
        require(!running.process.isAlive && running.finalized) { "Cannot forget a running process before output is finalized" }
        processes.remove(id, running)
    }

    override fun close() {
        synchronized(startLock) {
            if (!closed.compareAndSet(false, true)) return
            processes.values.forEach { running ->
                if (running.process.isAlive) running.process.destroy()
            }
            processes.values.forEach { running ->
                if (running.process.isAlive && !running.process.waitFor(500, TimeUnit.MILLISECONDS)) {
                    running.process.destroyForcibly()
                    running.process.waitFor(500, TimeUnit.MILLISECONDS)
                }
            }
            ioExecutor.shutdown()
            if (!ioExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                ioExecutor.shutdownNow()
            }
        }
    }

    private class BoundedOutput(private val limit: Long) {
        private val buffer = ByteArrayOutputStream()
        @Volatile private var truncated = false

        fun collect(input: java.io.InputStream, prefix: String) {
            input.buffered().use { stream ->
                val bytes = ByteArray(8192)
                val prefixBytes = prefix.toByteArray(StandardCharsets.UTF_8)
                while (true) {
                    val count = stream.read(bytes)
                    if (count < 0) break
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
            buffer.toString(StandardCharsets.UTF_8.name()) +
                if (truncated) "\n[output truncated]" else ""
        }
    }
}
