package dev.terje.ai.provider

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Adapter for OpenAI-compatible chat-completions APIs. */
class OpenAiCompatibleProvider(
    override val id: String,
    override val displayName: String,
    private val baseUrl: String,
    private val apiKey: () -> String?,
    private val requiresApiKey: Boolean = true,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .callTimeout(150, TimeUnit.SECONDS).build()
) : AiProvider {
    override fun complete(request: ChatRequest): ChatResponse {
        val key = apiKey()?.takeIf { it.isNotBlank() }
        if (requiresApiKey && key == null) throw IOException("API key is not configured for $displayName")
        val messages = JSONArray()
        request.messages.forEach { messages.put(JSONObject().put("role", it.role).put("content", it.content)) }
        val payload = JSONObject().put("model", request.model).put("messages", messages).put("stream", false)
        request.temperature?.let { payload.put("temperature", it) }
        request.maxOutputTokens?.let { payload.put("max_tokens", it) }
        val httpRequest = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/chat/completions")
            .header("Content-Type", "application/json")
            .apply { if (key != null) header("Authorization", "Bearer $key") }
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(httpRequest).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException("$displayName HTTP ${response.code}: ${body.take(2000)}")
            val json = JSONObject(body)
            val choice = json.getJSONArray("choices").optJSONObject(0)
                ?: throw IOException("Provider response did not contain a choice")
            val message = choice.optJSONObject("message")
                ?: throw IOException("Provider response did not contain a message")
            val usage = json.optJSONObject("usage")
            return ChatResponse(
                json.optString("id").takeIf(String::isNotBlank),
                json.optString("model").takeIf(String::isNotBlank),
                message.optString("content"),
                usage?.takeIf { it.has("prompt_tokens") }?.optInt("prompt_tokens"),
                usage?.takeIf { it.has("completion_tokens") }?.optInt("completion_tokens")
            )
        }
    }
}
