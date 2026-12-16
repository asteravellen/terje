package dev.terje.engine.terminal

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.termux.terminal.TerminalSession as EmulatorSession
import com.termux.terminal.TerminalSessionClient
import com.termux.view.TerminalView
import com.termux.view.TerminalViewClient

class TerjeTerminalSessionClient(
    context: Context,
    private val onFinished: (EmulatorSession) -> Unit = {}
) : TerminalSessionClient {
    private val appContext = context.applicationContext
    private val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    @Volatile private var terminalView: TerminalView? = null

    fun attachView(view: TerminalView?) {
        terminalView = view
    }

    private fun refresh() {
        terminalView?.post { terminalView?.onScreenUpdated() }
    }

    override fun onTextChanged(changedSession: EmulatorSession) = refresh()
    override fun onTitleChanged(changedSession: EmulatorSession) = refresh()
    override fun onSessionFinished(finishedSession: EmulatorSession) {
        refresh()
        onFinished(finishedSession)
    }
    override fun onCopyTextToClipboard(session: EmulatorSession, text: String) {
        clipboard.setPrimaryClip(ClipData.newPlainText("TERJE terminal", text))
    }
    override fun onPasteTextFromClipboard(session: EmulatorSession) {
        val clip = clipboard.primaryClip ?: return
        val text = clip.getItemAt(0).coerceToText(appContext)?.toString().orEmpty()
        if (text.isNotEmpty()) {
            val bytes = text.toByteArray(Charsets.UTF_8)
            session.write(bytes, 0, bytes.size)
        }
    }
    override fun onBell(session: EmulatorSession) = Unit
    override fun onColorsChanged(session: EmulatorSession) = refresh()
    override fun onTerminalCursorStateChange(state: Boolean) = refresh()
    override fun getTerminalCursorStyle(): Int? = null

    override fun logError(tag: String, message: String) { Log.e("TERJE/$tag", message) }
    override fun logWarn(tag: String, message: String) { Log.w("TERJE/$tag", message) }
    override fun logInfo(tag: String, message: String) { Log.i("TERJE/$tag", message) }
    override fun logDebug(tag: String, message: String) { Log.d("TERJE/$tag", message) }
    override fun logVerbose(tag: String, message: String) { Log.v("TERJE/$tag", message) }
    override fun logStackTraceWithMessage(tag: String, message: String, e: Exception) { Log.e("TERJE/$tag", message, e) }
    override fun logStackTrace(tag: String, e: Exception) { Log.e("TERJE/$tag", e.message, e) }
}

class TerjeTerminalViewClient : TerminalViewClient {
    var controlDown by mutableStateOf(false)
        private set
    var altDown by mutableStateOf(false)
        private set
    var shiftDown by mutableStateOf(false)
        private set

    fun toggleControl() { controlDown = !controlDown }
    fun toggleAlt() { altDown = !altDown }
    fun toggleShift() { shiftDown = !shiftDown }
    fun clearModifiers() {
        controlDown = false
        altDown = false
        shiftDown = false
    }
    override fun onScale(scale: Float): Float = scale
    override fun onSingleTapUp(e: MotionEvent) = Unit
    override fun shouldBackButtonBeMappedToEscape(): Boolean = false
    override fun shouldEnforceCharBasedInput(): Boolean = true
    override fun shouldUseCtrlSpaceWorkaround(): Boolean = false
    override fun isTerminalViewSelected(): Boolean = true
    override fun copyModeChanged(copyMode: Boolean) = Unit
    override fun onKeyDown(keyCode: Int, e: KeyEvent, session: EmulatorSession): Boolean = false
    override fun onKeyUp(keyCode: Int, e: KeyEvent): Boolean = false
    override fun onLongPress(event: MotionEvent): Boolean = false
    override fun readControlKey(): Boolean = controlDown
    override fun readAltKey(): Boolean = altDown
    override fun readShiftKey(): Boolean = shiftDown
    override fun readFnKey(): Boolean = false
    override fun onCodePoint(codePoint: Int, ctrlDown: Boolean, session: EmulatorSession): Boolean = false
    override fun onEmulatorSet() = Unit
    override fun logError(tag: String, message: String) { Log.e("TERJE/$tag", message) }
    override fun logWarn(tag: String, message: String) { Log.w("TERJE/$tag", message) }
    override fun logInfo(tag: String, message: String) { Log.i("TERJE/$tag", message) }
    override fun logDebug(tag: String, message: String) { Log.d("TERJE/$tag", message) }
    override fun logVerbose(tag: String, message: String) { Log.v("TERJE/$tag", message) }
    override fun logStackTraceWithMessage(tag: String, message: String, e: Exception) { Log.e("TERJE/$tag", message, e) }
    override fun logStackTrace(tag: String, e: Exception) { Log.e("TERJE/$tag", e.message, e) }
}
