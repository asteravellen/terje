package dev.terje.engine.terminal

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.termux.terminal.TerminalSession
import dev.terje.core.model.EngineState
import dev.terje.linux.LinuxTerminalLauncher

class LinuxTerminalController(context: Context) {
    private val launcher = LinuxTerminalLauncher(context.applicationContext)
    var activeSession by mutableStateOf<TerminalSessionHandle?>(null)
        private set
    var engineState by mutableStateOf<EngineState>(launcher.state())
        private set

    fun refresh() {
        engineState = launcher.state()
    }

    fun start() {
        refresh()
        check(engineState is EngineState.Ready) { "Linux environment is not installed" }
        if (activeSession?.session?.isRunning == true) return
        activeSession = launcher.launch { finished ->
            if (activeSession?.session === finished) activeSession = null
        }
    }

    fun stop() {
        activeSession?.session?.finishIfRunning()
        activeSession = null
    }
}
