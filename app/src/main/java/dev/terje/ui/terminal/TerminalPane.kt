package dev.terje.ui.terminal

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.termux.terminal.TerminalSession
import com.termux.view.TerminalView
import dev.terje.engine.terminal.TerjeTerminalViewClient

@Composable
fun TerminalPane(
    session: TerminalSession,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            TerminalView(context, null).apply {
                setTerminalViewClient(TerjeTerminalViewClient())
                setTextSize(14)
                attachSession(session)
            }
        },
        update = { view ->
            view.attachSession(session)
            view.requestFocus()
        }
    )
}
