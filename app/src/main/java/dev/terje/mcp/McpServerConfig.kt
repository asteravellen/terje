package dev.terje.mcp

import java.net.URI

data class McpServerConfig(
    val id: String,
    val name: String,
    val endpoint: String,
    val transport: McpTransport,
    val enabled: Boolean = false
) {
    init {
        require(id.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,63}"))) {
            "MCP server id must be 1-64 safe identifier characters"
        }
        require(name.isNotBlank() && name.length <= 80) {
            "MCP server name must contain 1-80 characters"
        }
        require(endpoint.isNotBlank() && endpoint == endpoint.trim()) {
            "MCP endpoint must not be blank or padded with whitespace"
        }

        when (transport) {
            McpTransport.STREAMABLE_HTTP, McpTransport.SSE -> validateHttpEndpoint(endpoint)
            McpTransport.STDIO -> require(
                endpoint.startsWith("/") && !endpoint.contains('\u0000')
            ) { "STDIO transport requires an absolute executable path" }
        }
    }

    private fun validateHttpEndpoint(value: String) {
        val uri = runCatching { URI(value) }.getOrElse {
            throw IllegalArgumentException("Invalid MCP endpoint URI", it)
        }
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        require(uri.isAbsolute && host != null && uri.userInfo == null && uri.fragment == null) {
            "MCP HTTP endpoint must be an absolute URL without credentials or fragment"
        }
        require(uri.port == -1 || uri.port in 1..65535) { "Invalid MCP endpoint port" }
        val secure = scheme == "https"
        val loopback = scheme == "http" && host in setOf("localhost", "127.0.0.1", "::1")
        require(secure || loopback) {
            "MCP HTTP endpoints must use HTTPS; plain HTTP is allowed only for loopback"
        }
    }
}

enum class McpTransport { STREAMABLE_HTTP, SSE, STDIO }
