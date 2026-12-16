package dev.terje.ai.provider

interface AiProvider {
    val id: String
    val displayName: String
    fun complete(request: ChatRequest): ChatResponse
}
