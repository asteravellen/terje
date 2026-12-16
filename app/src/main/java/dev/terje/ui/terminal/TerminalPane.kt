package dev.terje.ui.terminal

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.termux.view.TerminalView
import dev.terje.engine.terminal.TerminalSessionHandle
import dev.terje.engine.terminal.TerjeTerminalViewClient

@Composable
fun TerminalPane(
    handle: TerminalSessionHandle,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            TerminalView(context, null).apply {
                setTerminalViewClient(TerjeTerminalViewClient())
                setTextSize(14)
                attachSession(handle.session)
                handle.client.attachView(this)
            }
        },
        update = { view ->
            handle.client.attachView(view)
            view.attachSession(handle.session)
        },
        onRelease = { view ->
            handle.client.attachView(null)
        }
    )
}
