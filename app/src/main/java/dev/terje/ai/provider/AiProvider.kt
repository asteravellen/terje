package dev.terje.ai.provider

interface AiProvider {
    val id: String
    val displayName: String
    fun complete(request: ChatRequest): ChatResponse
    fun stream(request: ChatRequest, onDelta: (String) -> Unit): ChatResponse {
        val response = complete(request)
        if (response.content.isNotEmpty()) onDelta(response.content)
        return response
    }
}
