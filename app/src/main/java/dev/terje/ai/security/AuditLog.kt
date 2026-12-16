package dev.terje.ai.security

import org.json.JSONObject
import java.io.File
import java.time.Instant

data class AuditEvent(
    val timestamp: Instant,
    val actor: String,
    val action: String,
    val target: String?,
    val outcome: String
)

class FileAuditLog(private val file: File) {
    @Synchronized
    fun append(event: AuditEvent) {
        file.parentFile?.let { if (!it.exists() && !it.mkdirs()) error("Cannot create audit log directory") }
        val json = JSONObject()
            .put("timestamp", event.timestamp.toString())
            .put("actor", event.actor)
            .put("action", event.action)
            .put("target", event.target ?: JSONObject.NULL)
            .put("outcome", event.outcome)
        file.appendText(json.toString() + "\n", Charsets.UTF_8)
    }
}
