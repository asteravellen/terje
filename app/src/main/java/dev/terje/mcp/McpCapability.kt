package dev.terje.mcp

data class McpCapability(
    val serverId: String,
    val name: String,
    val description: String,
    val inputSchemaJson: String
)
