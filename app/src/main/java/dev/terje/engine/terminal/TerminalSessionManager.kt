package dev.terje.engine.terminal

import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class TerminalSessionManager {
    private val sessions = ConcurrentHashMap<String, TerminalSession>()
    fun startShell(
        shellExecutable: File,
        workingDirectory: File,
        environment: Map<String, String>,
        columns: Int = 80,
        rows: Int = 24
    ): TerminalSession {
        require(shellExecutable.isFile && shellExecutable.canExecute()) { "Shell executable is unavailable" }
        require(workingDirectory.isDirectory) { "Working directory is unavailable" }
        val env = environment.map { (key, value) -> "$key=$value" }.toTypedArray()
        val pty = PtyNative.start(shellExecutable.absolutePath, workingDirectory.absolutePath, env, columns, rows)
        val session = TerminalSession(UUID.randomUUID().toString(), pty)
        sessions[session.id] = session
        return session
    }
    fun get(id: String): TerminalSession? = sessions[id]
    fun close(id: String) { sessions.remove(id)?.close() }
    fun closeAll() { sessions.values.toList().forEach { it.close() }; sessions.clear() }
}
