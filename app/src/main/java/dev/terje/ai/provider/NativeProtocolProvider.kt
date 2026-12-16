package dev.terje.ai.provider

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/** Native adapters for Anthropic Messages and Google Gemini generateContent APIs. */
class NativeProtocolProvider(
    override val id: String,
    override val displayName: String,
    private val baseUrl: String,
    private val apiKey: () -> String?,
    private val protocol: Protocol,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .callTimeout(150, TimeUnit.SECONDS)
        .build()
) : AiProvider {
    enum class Protocol { ANTHROPIC, GEMINI }

    override fun complete(request: ChatRequest): ChatResponse {
        val key = apiKey()?.takeIf { it.isNotBlank() }
            ?: throw IOException("API key is not configured for " + displayName)
        return when (protocol) {
            Protocol.ANTHROPIC -> anthropic(request, key)
            Protocol.GEMINI -> gemini(request, key)
        }
    }

    private fun anthropic(request: ChatRequest, key: String): ChatResponse {
        val system = request.messages.filter { it.role == "system" }.joinToString("\n") { it.content }
        val messages = JSONArray()
        request.messages.filter { it.role == "user" || it.role == "assistant" }.forEach {
            messages.put(JSONObject().put("role", it.role).put("content", it.content))
        }
        val payload = JSONObject()
            .put("model", request.model)
            .put("max_tokens", request.maxOutputTokens ?: 2048)
            .put("messages", messages)
        if (system.isNotBlank()) payload.put("system", system)
        request.temperature?.let { payload.put("temperature", it) }
        val http = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/messages")
            .header("x-api-key", key)
            .header("anthropic-version", "2023-06-01")
            .header("content-type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(http).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException(displayName + " HTTP " + response.code + ": " + body.take(2000))
            val json = JSONObject(body)
            val blocks = json.optJSONArray("content") ?: JSONArray()
            val text = buildString {
                for (i in 0 until blocks.length()) {
                    val block = blocks.optJSONObject(i) ?: continue
                    if (block.optString("type") == "text") append(block.optString("text"))
                }
            }
            val usage = json.optJSONObject("usage")
            return ChatResponse(
                json.optString("id").takeIf(String::isNotBlank),
                json.optString("model").takeIf(String::isNotBlank),
                text,
                usage?.takeIf { it.has("input_tokens") }?.optInt("input_tokens"),
                usage?.takeIf { it.has("output_tokens") }?.optInt("output_tokens")
            )
        }
    }

    private fun gemini(request: ChatRequest, key: String): ChatResponse {
        val contents = JSONArray()
        request.messages.filter { it.role == "user" || it.role == "assistant" }.forEach { message ->
            contents.put(JSONObject()
                .put("role", if (message.role == "assistant") "model" else "user")
                .put("parts", JSONArray().put(JSONObject().put("text", message.content))))
        }
        val payload = JSONObject().put("contents", contents)
        val system = request.messages.filter { it.role == "system" }.joinToString("\n") { it.content }
        if (system.isNotBlank()) {
            payload.put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system))))
        }
        val generation = JSONObject()
        request.temperature?.let { generation.put("temperature", it) }
        request.maxOutputTokens?.let { generation.put("maxOutputTokens", it) }
        if (generation.length() > 0) payload.put("generationConfig", generation)
        val encodedKey = URLEncoder.encode(key, Charsets.UTF_8.name())
        val model = URLEncoder.encode(request.model, Charsets.UTF_8.name())
        val http = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/models/" + model + ":generateContent?key=" + encodedKey)
            .header("content-type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(http).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException(displayName + " HTTP " + response.code + ": " + body.take(2000))
            val json = JSONObject(body)
            val candidates = json.optJSONArray("candidates") ?: JSONArray()
            val content = candidates.optJSONObject(0)?.optJSONObject("content")
            val parts = content?.optJSONArray("parts") ?: JSONArray()
            val text = buildString {
                for (i in 0 until parts.length()) append(parts.optJSONObject(i)?.optString("text").orEmpty())
            }
            val usage = json.optJSONObject("usageMetadata")
            return ChatResponse(
                json.optString("responseId").takeIf(String::isNotBlank),
                request.model,
                text,
                usage?.takeIf { it.has("promptTokenCount") }?.optInt("promptTokenCount"),
                usage?.takeIf { it.has("candidatesTokenCount") }?.optInt("candidatesTokenCount")
            )
        }
    }
}
