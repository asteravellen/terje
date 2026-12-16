package dev.terje.ai.provider

object ConfiguredProviderFactory {
    fun create(config: ProviderConfig, descriptor: ProviderDescriptor, apiKey: String?): AiProvider {
        require(config.id == descriptor.id) { "Provider configuration does not match its catalog entry" }
        return when (descriptor.protocol) {
            ProviderProtocol.OPENAI_CHAT_COMPLETIONS, ProviderProtocol.LOCAL_OPENAI_COMPATIBLE ->
                OpenAiCompatibleProvider(config.id, config.displayName, config.baseUrl, { apiKey }, descriptor.requiresApiKey)
            ProviderProtocol.ANTHROPIC_MESSAGES -> NativeProtocolProvider(config.id, config.displayName, config.baseUrl, { apiKey }, NativeProtocolProvider.Protocol.ANTHROPIC)
            ProviderProtocol.GEMINI_GENERATE_CONTENT -> NativeProtocolProvider(config.id, config.displayName, config.baseUrl, { apiKey }, NativeProtocolProvider.Protocol.GEMINI)
        }
    }
}
