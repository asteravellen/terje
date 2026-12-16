package dev.terje.engine.process

import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.util.concurrent.TimeUnit

class ProcessExecutor {
    fun execute(spec: CommandSpec): ProcessResult {
        require(spec.workingDirectory.isDirectory) { "Working directory does not exist" }
        val started = System.nanoTime()
        val process = ProcessBuilder(listOf(spec.executable) + spec.arguments)
            .directory(spec.workingDirectory)
            .apply {
                if (!spec.inheritHostEnvironment) environment().clear()
                environment().putAll(spec.environment)
            }
            .start()
        val stdout = BoundedCollector(spec.outputLimitBytes)
        val stderr = BoundedCollector(spec.outputLimitBytes)
        val outThread = Thread({ stdout.collect(process.inputStream) }, "terje-stdout")
        val errThread = Thread({ stderr.collect(process.errorStream) }, "terje-stderr")
        outThread.start()
        errThread.start()
        val completed = process.waitFor(spec.timeout.toMillis(), TimeUnit.MILLISECONDS)
        if (!completed) {
            process.destroy()
            if (!process.waitFor(500, TimeUnit.MILLISECONDS)) process.destroyForcibly()
        }
        outThread.join(2_000)
        errThread.join(2_000)
        return ProcessResult(
            if (completed) process.exitValue() else 124,
            stdout.text(), stderr.text(), !completed,
            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
        )
    }

    private class BoundedCollector(private val limit: Long) {
        private val output = ByteArrayOutputStream()
        @Volatile private var truncated = false
        fun collect(input: java.io.InputStream) {
            input.use { stream ->
                val buffer = ByteArray(8192)
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    synchronized(output) {
                        val remaining = (limit - output.size()).coerceAtLeast(0).toInt()
                        if (remaining > 0) output.write(buffer, 0, minOf(remaining, count))
                        if (count > remaining) truncated = true
                    }
                }
            }
        }
        fun text(): String = synchronized(output) {
            output.toString(Charset.forName("UTF-8").name()) +
                if (truncated) "\n[output truncated]" else ""
        }
    }
}
