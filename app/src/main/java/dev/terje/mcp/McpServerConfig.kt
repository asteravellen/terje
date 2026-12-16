package dev.terje.mcp

data class McpServerConfig(
    val id: String,
    val name: String,
    val endpoint: String,
    val transport: McpTransport,
    val enabled: Boolean = false
) {
    init { require(endpoint.startsWith("https://") || endpoint.startsWith("http://127.0.0.1")) }
}

enum class McpTransport { STREAMABLE_HTTP, SSE, STDIO }
