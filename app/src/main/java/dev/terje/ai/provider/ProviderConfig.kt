package dev.terje.ai.provider

data class ProviderConfig(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val defaultModel: String,
    val apiKeyReference: String,
    val enabled: Boolean = true
) {
    init {
        require(baseUrl.startsWith("https://") || baseUrl.startsWith("http://127.0.0.1"))
        require(defaultModel.isNotBlank())
    }
}
