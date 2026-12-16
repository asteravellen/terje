package dev.terje.ai.provider

enum class ProviderProtocol { OPENAI_CHAT_COMPLETIONS, ANTHROPIC_MESSAGES, GEMINI_GENERATE_CONTENT, LOCAL_OPENAI_COMPATIBLE }

data class ProviderDescriptor(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val protocol: ProviderProtocol,
    val modelsEndpointAvailable: Boolean,
    val requiresApiKey: Boolean = true
)

/**
 * Catalog metadata only. A descriptor is not a claim that its protocol adapter
 * is implemented. The current concrete adapter supports OpenAI-compatible APIs.
 */
object ProviderCatalog {
    val providers = listOf(
        ProviderDescriptor("openai", "OpenAI", "https://api.openai.com/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("openrouter", "OpenRouter", "https://openrouter.ai/api/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("deepseek", "DeepSeek", "https://api.deepseek.com", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("xai", "xAI", "https://api.x.ai/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("mistral", "Mistral", "https://api.mistral.ai/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("together", "Together AI", "https://api.together.xyz/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("fireworks", "Fireworks AI", "https://api.fireworks.ai/inference/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("groq", "Groq", "https://api.groq.com/openai/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("cerebras", "Cerebras", "https://api.cerebras.ai/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("perplexity", "Perplexity", "https://api.perplexity.ai", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("qwen", "Qwen", "https://dashscope-intl.aliyuncs.com/compatible-mode/v1", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, true),
        ProviderDescriptor("anthropic", "Anthropic", "https://api.anthropic.com/v1", ProviderProtocol.ANTHROPIC_MESSAGES, true),
        ProviderDescriptor("gemini", "Google Gemini", "https://generativelanguage.googleapis.com/v1beta", ProviderProtocol.GEMINI_GENERATE_CONTENT, true),
        ProviderDescriptor("ollama", "Ollama", "http://127.0.0.1:11434/v1", ProviderProtocol.LOCAL_OPENAI_COMPATIBLE, false),
        ProviderDescriptor("custom", "Custom endpoint", "https://", ProviderProtocol.OPENAI_CHAT_COMPLETIONS, false)
    )
}
