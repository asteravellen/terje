package dev.terje.ui.terminal

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import com.termux.view.TerminalView
import dev.terje.engine.terminal.TerminalSessionHandle

@Composable
fun TerminalPane(
    handle: TerminalSessionHandle,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize().padding(top = 44.dp),
                factory = { context ->
                    TerminalView(context, null).apply {
                        setTerminalViewClient(handle.viewClient)
                        setTextSize(14)
                        attachSession(handle.session)
                        handle.client.attachView(this)
                    }
                },
                update = { view ->
                    handle.client.attachView(view)
                    view.attachSession(handle.session)
                },
                onRelease = {
                    handle.client.attachView(null)
                }
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TerminalKey("ESC") { send(handle, "\u001b") }
                TerminalKey("TAB") { send(handle, "\t") }
                TerminalKey("CTRL", handle.viewClient.controlDown) { handle.viewClient.toggleControl() }
                TerminalKey("ALT", handle.viewClient.altDown) { handle.viewClient.toggleAlt() }
                TerminalKey("SHIFT", handle.viewClient.shiftDown) { handle.viewClient.toggleShift() }
                TerminalKey("HOME") { send(handle, "\u001b[H") }
                TerminalKey("END") { send(handle, "\u001b[F") }
                TerminalKey("↑") { send(handle, "\u001b[A") }
                TerminalKey("↓") { send(handle, "\u001b[B") }
                TerminalKey("←") { send(handle, "\u001b[D") }
                TerminalKey("→") { send(handle, "\u001b[C") }
                TerminalKey("DEL") { send(handle, "\u007f") }
                TerminalKey("CLR") { handle.viewClient.clearModifiers() }
            }
        }
    }
}

private fun send(handle: TerminalSessionHandle, value: String) {
    val bytes = value.toByteArray(Charsets.UTF_8)
    handle.session.write(bytes, 0, bytes.size)
}

@Composable
private fun TerminalKey(label: String, active: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
