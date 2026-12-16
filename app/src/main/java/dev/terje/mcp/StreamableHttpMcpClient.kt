package dev.terje.mcp

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * Synchronous MCP Streamable HTTP client.
 *
 * Each instance owns one MCP session. It intentionally does not execute tools
 * itself; callers must apply TERJE's ToolPolicy before calling callTool().
 */
class StreamableHttpMcpClient(
    private val config: McpServerConfig,
    private val bearerToken: String? = null,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(75, TimeUnit.SECONDS)
        .build()
) {
    private val ids = AtomicLong(1)
    @Volatile private var sessionId: String? = null
    @Volatile private var initialized = false

    data class RemoteTool(
        val name: String,
        val description: String,
        val inputSchema: JSONObject
    )

    init {
        require(config.transport == McpTransport.STREAMABLE_HTTP) {
            "This client supports MCP Streamable HTTP only"
        }
        require(config.enabled) { "MCP server is disabled" }
    }

    @Synchronized
    fun connect(): List<RemoteTool> {
        if (!initialized) {
            val initId = ids.getAndIncrement()
            val params = JSONObject()
                .put("protocolVersion", PROTOCOL_VERSION)
                .put("capabilities", JSONObject())
                .put("clientInfo", JSONObject().put("name", "TERJE").put("version", "0.1.0"))
            request("initialize", params, initId)
            notify("notifications/initialized", JSONObject())
            initialized = true
        }
        return listTools()
    }

    fun listTools(): List<RemoteTool> {
        check(initialized) { "Connect to the MCP server before listing tools" }
        val response = request("tools/list", JSONObject(), ids.getAndIncrement())
        val tools = response.optJSONObject("result")?.optJSONArray("tools") ?: JSONArray()
        return buildList {
            for (index in 0 until tools.length()) {
                val item = tools.optJSONObject(index) ?: continue
                val name = item.optString("name").takeIf { it.isNotBlank() } ?: continue
                add(
                    RemoteTool(
                        name = name,
                        description = item.optString("description"),
                        inputSchema = item.optJSONObject("inputSchema") ?: JSONObject()
                    )
                )
            }
        }
    }

    fun callTool(name: String, arguments: JSONObject = JSONObject()): JSONObject {
        require(name.isNotBlank()) { "MCP tool name cannot be blank" }
        check(initialized) { "Connect to the MCP server before calling tools" }
        val result = request(
            "tools/call",
            JSONObject().put("name", name).put("arguments", arguments),
            ids.getAndIncrement()
        ).optJSONObject("result") ?: throw IOException("MCP tool response did not contain a result")
        if (result.optBoolean("isError")) {
            val content = result.optJSONArray("content") ?: JSONArray()
            val details = buildString {
                for (index in 0 until content.length()) {
                    val item = content.optJSONObject(index) ?: continue
                    if (item.optString("type") == "text") {
                        if (isNotEmpty()) append('\n')
                        append(item.optString("text"))
                    }
                }
            }
            throw IOException("MCP tool failed: " + details.take(2000))
        }
        return result
    }

    @Synchronized
    fun disconnect() {
        val current = sessionId
        if (!current.isNullOrBlank()) {
            val request = Request.Builder()
                .url(config.endpoint)
                .header("MCP-Protocol-Version", PROTOCOL_VERSION)
                .header("Mcp-Session-Id", current)
                .apply { bearerToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer " + it) } }
                .delete()
                .build()
            runCatching { client.newCall(request).execute().use { } }
        }
        sessionId = null
        initialized = false
    }

    private fun notify(method: String, params: JSONObject) {
        post(JSONObject().put("jsonrpc", "2.0").put("method", method).put("params", params), false)
    }

    private fun request(method: String, params: JSONObject, id: Long): JSONObject {
        val payload = JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", id)
            .put("method", method)
            .put("params", params)
        val response = post(payload, true)
            ?: throw IOException("MCP server returned no JSON-RPC response for " + method)
        val error = response.optJSONObject("error")
        if (error != null) {
            throw IOException("MCP " + method + " error " + error.optInt("code") + ": " + error.optString("message"))
        }
        return response
    }

    private fun post(payload: JSONObject, expectResponse: Boolean): JSONObject? {
        val body = payload.toString().toRequestBody("application/json".toMediaType())
        val builder = Request.Builder()
            .url(config.endpoint)
            .header("Accept", "application/json, text/event-stream")
            .header("Content-Type", "application/json")
            .header("MCP-Protocol-Version", PROTOCOL_VERSION)
            .apply { bearerToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer " + it) } }
            .post(body)
        sessionId?.let { builder.header("Mcp-Session-Id", it) }
        client.newCall(builder.build()).execute().use { response ->
            response.header("Mcp-Session-Id")?.let { sessionId = it }
            if (!response.isSuccessful && response.code != 202) {
                throw IOException("MCP server HTTP " + response.code + ": " + response.body?.string().orEmpty().take(2000))
            }
            if (!expectResponse || response.code == 202 || response.body == null) return null
            val raw = response.body?.string().orEmpty()
            if (raw.isBlank()) return null
            val parsed = if (response.header("Content-Type").orEmpty().contains("text/event-stream", ignoreCase = true)) {
                parseEventStream(raw)
            } else {
                JSONObject(raw)
            }
            if (parsed.optString("jsonrpc") != "2.0") throw IOException("Invalid MCP JSON-RPC response")
            return parsed
        }
    }

    private fun parseEventStream(raw: String): JSONObject {
        val data = raw.lineSequence()
            .filter { it.startsWith("data:") }
            .map { it.removePrefix("data:").trim() }
            .firstOrNull { it.isNotBlank() && it != "[DONE]" }
            ?: throw IOException("MCP event stream did not contain a JSON-RPC message")
        return JSONObject(data)
    }

    companion object {
        const val PROTOCOL_VERSION = "2025-03-26"
    }
}
