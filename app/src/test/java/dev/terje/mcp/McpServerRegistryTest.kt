package dev.terje.mcp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class McpServerRegistryTest {
    @Test fun acceptsHttpsAndLoopbackHttp() {
        McpServerConfig("remote", "Remote", "https://mcp.example.com/v1", McpTransport.STREAMABLE_HTTP)
        McpServerConfig("local", "Local", "http://127.0.0.1:8080/mcp", McpTransport.SSE)
    }

    @Test fun rejectsInsecureRemoteAndLookalikeLoopbackHosts() {
        listOf("http://example.com/mcp", "http://127.0.0.1.attacker.test/mcp").forEach { endpoint ->
            assertTrue(runCatching {
                McpServerConfig("bad", "Bad", endpoint, McpTransport.STREAMABLE_HTTP)
            }.isFailure)
        }
    }

    @Test fun rejectsCredentialsAndFragments() {
        listOf(
            "https://user:pass@mcp.example.com",
            "https://mcp.example.com/path#fragment"
        ).forEach { endpoint ->
            assertTrue(runCatching {
                McpServerConfig("bad", "Bad", endpoint, McpTransport.SSE)
            }.isFailure)
        }
    }

    @Test fun stdioRequiresAbsolutePath() {
        assertTrue(runCatching {
            McpServerConfig("stdio", "Local process", "node server.js", McpTransport.STDIO)
        }.isFailure)
        McpServerConfig("stdio", "Local process", "/usr/bin/node", McpTransport.STDIO)
    }

    @Test fun registryUpdatesAndRemovesServers() {
        val registry = McpServerRegistry()
        val config = McpServerConfig("local", "Local", "http://localhost:3000/mcp", McpTransport.STREAMABLE_HTTP)
        registry.upsert(config)
        assertEquals(config, registry.get("local"))
        assertTrue(registry.setEnabled("local", true)?.enabled == true)
        assertEquals(1, registry.all().size)
        assertTrue(registry.remove("local"))
        assertNull(registry.get("local"))
        assertFalse(registry.remove("local"))
    }
    @Test fun streamableHttpClientRejectsUnsupportedTransports() {
        val http = McpServerConfig(
            "http", "HTTP", "https://mcp.example.com/mcp",
            McpTransport.STREAMABLE_HTTP, enabled = true
        )
        assertTrue(runCatching { StreamableHttpMcpClient(http) }.isSuccess)

        val sse = McpServerConfig(
            "sse", "SSE", "https://mcp.example.com/sse",
            McpTransport.SSE, enabled = true
        )
        assertTrue(runCatching { StreamableHttpMcpClient(sse) }.isFailure)
    }

}
