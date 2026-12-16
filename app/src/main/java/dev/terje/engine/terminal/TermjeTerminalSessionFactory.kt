package dev.terje.engine.terminal

import android.content.Context
import com.termux.terminal.TerminalSession

class TerjeTerminalSessionFactory(private val context: Context) {
    fun create(
        executable: String,
        workingDirectory: String,
        arguments: List<String>,
        environment: Map<String, String>,
        client: TerjeTerminalSessionClient
    ): TerminalSession {
        require(executable.startsWith("/") && workingDirectory.startsWith("/"))
        require(arguments.isNotEmpty())
        val env = environment.map { (key, value) -> "$key=$value" }.toTypedArray()
        val argv = arguments.toTypedArray()
        return TerminalSession(
            executable,
            workingDirectory,
            argv,
            env,
            2_000,
            client
        )
    }
}
