package dev.terje.engine.terminal

import java.io.Closeable
import java.util.concurrent.atomic.AtomicBoolean

class TerminalSession internal constructor(val id: String, private val pty: PtyNative) : Closeable {
    private val closed = AtomicBoolean(false)
    fun write(text: String) {
        check(!closed.get()) { "Terminal session is closed" }
        pty.write(text.toByteArray(Charsets.UTF_8))
    }
    fun read(maximumBytes: Int = 16 * 1024): ByteArray {
        check(!closed.get()) { "Terminal session is closed" }
        return pty.read(maximumBytes)
    }
    fun resize(columns: Int, rows: Int) {
        check(!closed.get())
        pty.resize(columns, rows)
    }
    fun interrupt() { if (!closed.get()) pty.write(byteArrayOf(3)) }
    fun sendSignal(signal: Int) { check(!closed.get()); pty.signal(signal) }
    fun awaitExit(): Int = pty.awaitExit()
    override fun close() { if (closed.compareAndSet(false, true)) pty.close() }
}
