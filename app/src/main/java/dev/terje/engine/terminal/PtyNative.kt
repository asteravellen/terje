package dev.terje.engine.terminal

import java.io.Closeable

/**
 * Thin JNI boundary for a real pseudo-terminal.
 *
 * This starts the requested executable as an Android process. It does not,
 * by itself, provide a Linux distribution or package manager; the Linux
 * bootstrap/PRoot launcher will be layered on top of this process primitive.
 */
internal class PtyNative private constructor(
    val fileDescriptor: Int,
    val processId: Int
) : Closeable {
    fun read(maximumBytes: Int = 16 * 1024): ByteArray =
        nativeRead(fileDescriptor, maximumBytes)

    fun write(bytes: ByteArray): Int = nativeWrite(fileDescriptor, bytes)

    fun resize(columns: Int, rows: Int) = nativeResize(fileDescriptor, columns, rows)

    fun signal(signal: Int) = nativeSignal(processId, signal)

    fun awaitExit(): Int = nativeWait(processId)

    override fun close() {
        nativeClose(fileDescriptor, processId)
    }

    companion object {
        init {
            System.loadLibrary("terje_pty")
        }

        fun start(
            executable: String,
            workingDirectory: String,
            environment: Array<String> = emptyArray(),
            columns: Int = 80,
            rows: Int = 24
        ): PtyNative {
            val handles = nativeStart(executable, workingDirectory, environment, columns, rows)
                ?: error("PTY native bridge returned no process handles")
            require(handles.size == 2) { "Invalid PTY handle response" }
            return PtyNative(handles[0].toInt(), handles[1].toInt())
        }

        @JvmStatic private external fun nativeStart(
            executable: String,
            workingDirectory: String,
            environment: Array<String>,
            columns: Int,
            rows: Int
        ): LongArray?

        @JvmStatic private external fun nativeRead(fd: Int, maximumBytes: Int): ByteArray
        @JvmStatic private external fun nativeWrite(fd: Int, data: ByteArray): Int
        @JvmStatic private external fun nativeResize(fd: Int, columns: Int, rows: Int)
        @JvmStatic private external fun nativeSignal(processId: Int, signal: Int)
        @JvmStatic private external fun nativeWait(processId: Int): Int
        @JvmStatic private external fun nativeClose(fd: Int, processId: Int)
    }
}
