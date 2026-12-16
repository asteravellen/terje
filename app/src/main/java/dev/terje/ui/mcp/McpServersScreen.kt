package dev.terje.ui.mcp

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.terje.mcp.McpInvocationResult
import dev.terje.mcp.McpServerConfig
import dev.terje.mcp.McpServerStore
import dev.terje.mcp.McpToolBridge
import dev.terje.mcp.McpTransport
import dev.terje.mcp.StreamableHttpMcpClient
import dev.terje.ai.security.FileAuditLog
import dev.terje.storage.WorkspacePaths
import java.io.File
import org.json.JSONObject
import java.util.concurrent.Executors

private val mcpWorker = Executors.newSingleThreadExecutor()
private val mcpHandler = Handler(Looper.getMainLooper())

@Composable
fun McpServersScreen() {
    val context = LocalContext.current
    val store = remember(context) { McpServerStore(context) }
    val auditLog = remember(context) { FileAuditLog(File(WorkspacePaths(context).logs, "mcp-tools.jsonl")) }
    var servers by remember { mutableStateOf(store.all()) }
    var name by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("") }
    var bearerToken by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var tools by remember { mutableStateOf<List<McpToolBridge.ExposedTool>>(emptyList()) }
    var bridge by remember { mutableStateOf<McpToolBridge?>(null) }
    var client by remember { mutableStateOf<StreamableHttpMcpClient?>(null) }
    var pendingTool by remember { mutableStateOf<McpToolBridge.ExposedTool?>(null) }
    var arguments by remember { mutableStateOf("{}") }
    var invocationResult by remember { mutableStateOf<String?>(null) }

    DisposableEffect(client) {
        onDispose {
            val active = client
            if (active != null) mcpWorker.execute { runCatching { active.disconnect() } }
        }
    }

    fun refresh() { servers = store.all() }

    fun connect(server: McpServerConfig) {
        if (busy) return
        busy = true
        status = "Connecting to " + server.name + "…"
        invocationResult = null
        mcpWorker.execute {
            val result = runCatching {
                val newClient = StreamableHttpMcpClient(server, store.bearerToken(server.id))
                val newBridge = McpToolBridge(server.id, newClient, auditLog = auditLog)
                val discovered = newBridge.connectAndDiscover()
                Triple(newClient, newBridge, discovered)
            }
            mcpHandler.post {
                busy = false
                result.fold(
                    { connected ->
                        client?.let { old -> mcpWorker.execute { runCatching { old.disconnect() } } }
                        client = connected.first
                        bridge = connected.second
                        tools = connected.third
                        status = "Connected · " + tools.size + " tools discovered"
                    },
                    { error ->
                        status = error.message ?: "MCP connection failed"
                        tools = emptyList()
                    }
                )
            }
        }
    }

    fun invoke(tool: McpToolBridge.ExposedTool, rawArguments: String) {
        if (busy) return
        val parsed = runCatching { JSONObject(rawArguments) }.getOrElse {
            status = "Arguments must be a valid JSON object"
            return
        }
        val activeBridge = bridge ?: return
        busy = true
        pendingTool = null
        status = "Calling " + tool.definition.name + "…"
        mcpWorker.execute {
            val result = activeBridge.invoke(tool.definition.name, parsed, approvedForThisInvocation = true)
            mcpHandler.post {
                busy = false
                invocationResult = when (result) {
                    is McpInvocationResult.Success -> result.json
                    is McpInvocationResult.ApprovalRequired -> result.reason
                    is McpInvocationResult.Denied -> result.reason
                    is McpInvocationResult.Failure -> result.reason
                }
                status = if (result is McpInvocationResult.Success) "MCP tool completed" else "MCP tool did not complete"
            }
        }
    }

    pendingTool?.let { tool ->
        AlertDialog(
            onDismissRequest = { pendingTool = null },
            title = { Text("Approve remote tool") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tool.definition.name, style = MaterialTheme.typography.titleSmall)
                    Text(tool.definition.description, style = MaterialTheme.typography.bodySmall)
                        Text("Input schema: " + tool.inputSchemaJson, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("This tool sends a request to an external MCP server. Review the arguments and approve this invocation explicitly.")
                    OutlinedTextField(
                        value = arguments,
                        onValueChange = { arguments = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Arguments (JSON)") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { invoke(tool, arguments) }, enabled = !busy) { Text("Approve & run") }
            },
            dismissButton = { TextButton(onClick = { pendingTool = null }) { Text("Cancel") } }
        )
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("MCP servers", style = MaterialTheme.typography.titleLarge)
        Text(
            "Streamable HTTP is supported. Optional bearer tokens are encrypted; remote tool calls always require per-invocation approval.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Server name") }, singleLine = true)
        OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, modifier = Modifier.fillMaxWidth(), label = { Text("HTTPS endpoint (or loopback HTTP)") }, singleLine = true)
        OutlinedTextField(
            value = bearerToken,
            onValueChange = { bearerToken = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Bearer token (optional, encrypted)") },
            singleLine = true
        )
        Button(
            onClick = {
                val label = name.trim()
                val url = endpoint.trim()
                val id = label.lowercase().replace(Regex("[^a-z0-9._-]"), "-").trim('-', '.', '_').take(64)
                runCatching {
                    val config = McpServerConfig(id, label, url, McpTransport.STREAMABLE_HTTP, enabled = true)
                    store.save(config)
                    store.saveBearerToken(id, bearerToken)
                    refresh()
                    name = ""
                    endpoint = ""
                    bearerToken = ""
                    status = "Server profile saved"
                }.onFailure { status = it.message ?: "Unable to save MCP server" }
            },
            enabled = name.isNotBlank() && endpoint.isNotBlank() && !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Add server") }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(servers, key = { it.id }) { server ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(server.name, style = MaterialTheme.typography.titleSmall)
                                Text(server.endpoint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = server.enabled,
                                onCheckedChange = { enabled -> store.setEnabled(server.id, enabled); refresh() }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { connect(server) }, enabled = server.enabled && !busy) { Text("Connect & discover") }
                            OutlinedButton(onClick = { store.remove(server.id); refresh() }, enabled = !busy) { Text("Remove") }
                        }
                    }
                }
            }
        }
        if (tools.isNotEmpty()) {
            Text("Discovered tools", style = MaterialTheme.typography.titleMedium)
            tools.forEach { tool ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(tool.definition.name, style = MaterialTheme.typography.bodyMedium)
                        Text(tool.definition.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { arguments = "{}"; pendingTool = tool }, enabled = !busy) { Text("Run") }
                }
            }
        }
        status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary) }
        invocationResult?.let {
            Text("Result", style = MaterialTheme.typography.titleSmall)
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
    }
}
