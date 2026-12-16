package dev.terje.engine.terminal

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import com.termux.terminal.TerminalSession as EmulatorSession
import com.termux.terminal.TerminalSessionClient
import com.termux.view.TerminalViewClient
import android.view.ScaleGestureDetector

class TerjeTerminalSessionClient(
    context: Context,
    private val onScreenChanged: () -> Unit = {},
    private val onFinished: (EmulatorSession) -> Unit = {}
) : TerminalSessionClient {
    private val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    override fun onTextChanged(changedSession: EmulatorSession) = onScreenChanged()
    override fun onTitleChanged(changedSession: EmulatorSession) = onScreenChanged()
    override fun onSessionFinished(finishedSession: EmulatorSession) = onFinished(finishedSession)
    override fun onCopyTextToClipboard(session: EmulatorSession, text: String) {
        clipboard.setPrimaryClip(ClipData.newPlainText("TERJE terminal", text))
    }
    override fun onPasteTextFromClipboard(session: EmulatorSession) {
        val clip = clipboard.primaryClip ?: return
        val text = clip.getItemAt(0).coerceToText(null)?.toString().orEmpty()
        if (text.isNotEmpty()) session.write(text.toByteArray(Charsets.UTF_8), 0, text.toByteArray(Charsets.UTF_8).size)
    }
    override fun onBell(session: EmulatorSession) = Unit
    override fun onColorsChanged(session: EmulatorSession) = onScreenChanged()
    override fun onTerminalCursorStateChange(state: Boolean) = onScreenChanged()
    override fun getTerminalCursorStyle(): Int? = null

    override fun logError(tag: String, message: String) = Log.e("TERJE/$tag", message)
    override fun logWarn(tag: String, message: String) = Log.w("TERJE/$tag", message)
    override fun logInfo(tag: String, message: String) = Log.i("TERJE/$tag", message)
    override fun logDebug(tag: String, message: String) = Log.d("TERJE/$tag", message)
    override fun logVerbose(tag: String, message: String) = Log.v("TERJE/$tag", message)
    override fun logStackTraceWithMessage(tag: String, message: String, e: Exception) = Log.e("TERJE/$tag", message, e)
    override fun logStackTrace(tag: String, e: Exception) = Log.e("TERJE/$tag", e.message, e)
}

class TerjeTerminalViewClient : TerminalViewClient {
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
    override fun readControlKey(): Boolean = false
    override fun readAltKey(): Boolean = false
    override fun readShiftKey(): Boolean = false
    override fun readFnKey(): Boolean = false
    override fun onCodePoint(codePoint: Int, ctrlDown: Boolean, session: EmulatorSession): Boolean = false
    override fun onEmulatorSet() = Unit
    override fun logError(tag: String, message: String) = Log.e("TERJE/$tag", message)
    override fun logWarn(tag: String, message: String) = Log.w("TERJE/$tag", message)
    override fun logInfo(tag: String, message: String) = Log.i("TERJE/$tag", message)
    override fun logDebug(tag: String, message: String) = Log.d("TERJE/$tag", message)
    override fun logVerbose(tag: String, message: String) = Log.v("TERJE/$tag", message)
    override fun logStackTraceWithMessage(tag: String, message: String, e: Exception) = Log.e("TERJE/$tag", message, e)
    override fun logStackTrace(tag: String, e: Exception) = Log.e("TERJE/$tag", e.message, e)
}
