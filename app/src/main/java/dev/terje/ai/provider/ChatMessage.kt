package dev.terje.ai.provider

data class ChatMessage(val role: String, val content: String) {
    init { require(role in setOf("system", "user", "assistant", "tool")) }
}

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double? = null,
    val maxOutputTokens: Int? = null
)

data class ChatResponse(
    val id: String?,
    val model: String?,
    val content: String,
    val inputTokens: Int?,
    val outputTokens: Int?
)
