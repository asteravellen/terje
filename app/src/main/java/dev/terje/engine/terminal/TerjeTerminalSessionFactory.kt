package dev.terje.engine.terminal

import android.content.Context
import com.termux.terminal.TerminalSession

data class TerminalSessionHandle(
    val session: TerminalSession,
    val client: TerjeTerminalSessionClient,
    val viewClient: TerjeTerminalViewClient
)

class TerjeTerminalSessionFactory(private val context: Context) {
    fun create(
        executable: String,
        workingDirectory: String,
        arguments: List<String>,
        environment: Map<String, String>,
        onFinished: (TerminalSession) -> Unit = {}
    ): TerminalSessionHandle {
        require(executable.startsWith("/") && workingDirectory.startsWith("/"))
        require(arguments.isNotEmpty() && arguments.first() == executable) {
            "Terminal argv must start with the executable path"
        }
        val env = environment.map { (key, value) -> "$key=$value" }.toTypedArray()
        val client = TerjeTerminalSessionClient(context, onFinished)
        val viewClient = TerjeTerminalViewClient()
        val session = TerminalSession(executable, workingDirectory, arguments.toTypedArray(), env, 2_000, client)
        return TerminalSessionHandle(session, client, viewClient)
    }
}
