package dev.terje.engine.terminal

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.terje.core.model.EngineState
import dev.terje.linux.LinuxTerminalLauncher

class LinuxTerminalController(context: Context) {
    private val launcher = LinuxTerminalLauncher(context.applicationContext)
    val sessions = mutableStateListOf<TerminalSessionHandle>()
    var activeSession by mutableStateOf<TerminalSessionHandle?>(null)
        private set
    var engineState by mutableStateOf<EngineState>(launcher.state())
        private set

    fun refresh() { engineState = launcher.state() }

    fun start(): TerminalSessionHandle {
        refresh()
        check(engineState is EngineState.Ready) { "Linux environment is not installed" }
        check(sessions.size < MAX_SESSIONS) { "Maximum of $MAX_SESSIONS terminal sessions reached" }
        val created = launcher.launch { finished ->
            sessions.removeAll { it.session === finished }
            if (activeSession?.session === finished) activeSession = sessions.lastOrNull()
        }
        sessions.add(created)
        activeSession = created
        return created
    }

    fun select(handle: TerminalSessionHandle) {
        if (sessions.any { it.session === handle.session }) activeSession = handle
    }

    fun stopActive() {
        val current = activeSession ?: return
        current.session.finishIfRunning()
        sessions.removeAll { it.session === current.session }
        activeSession = sessions.lastOrNull()
    }

    fun close(handle: TerminalSessionHandle) {
        handle.session.finishIfRunning()
        sessions.removeAll { it.session === handle.session }
        if (activeSession?.session === handle.session) activeSession = sessions.lastOrNull()
    }

    fun stopAll() {
        sessions.toList().forEach { it.session.finishIfRunning() }
        sessions.clear()
        activeSession = null
    }

    companion object { const val MAX_SESSIONS = 8 }
}
