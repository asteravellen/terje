package dev.terje.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.terje.ai.provider.ChatMessage
import dev.terje.ai.provider.ChatRequest
import dev.terje.ai.provider.ConfiguredProviderFactory
import dev.terje.ai.provider.ProviderCatalog
import dev.terje.ai.provider.ProviderSettingsStore
import dev.terje.storage.SecretStore
import java.util.concurrent.Executors

private val aiExecutor = Executors.newSingleThreadExecutor()

private data class UiChatMessage(val role: String, val content: String)

@Composable
fun AIWorkspaceScreen(onConfigureProviders: () -> Unit) {
    val context = LocalContext.current
    val settings = remember(context) { ProviderSettingsStore(context) }
    val secrets = remember(context) { SecretStore(context) }
    val messages = remember { mutableStateListOf<UiChatMessage>() }
    var configured by remember { mutableStateOf(settings.all().filter { it.enabled }) }
    var selectedId by remember { mutableStateOf(configured.firstOrNull()?.id.orEmpty()) }
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    val selected = configured.firstOrNull { it.id == selectedId }
    val descriptor = selected?.let { config -> ProviderCatalog.providers.firstOrNull { it.id == config.id } }
    val supported = descriptor != null

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("AI Assistant", style = MaterialTheme.typography.titleLarge)
                Text(
                    selected?.let { "${it.displayName} · ${it.defaultModel}" } ?: "No provider selected",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = {
                configured = settings.all().filter { it.enabled }
                if (configured.none { it.id == selectedId }) selectedId = configured.firstOrNull()?.id.orEmpty()
                onConfigureProviders()
            }) { Text("Providers") }
        }

        if (configured.isNotEmpty()) {
            Row {
                TextButton(onClick = { menuOpen = true }) { Text("Provider: ${selected?.displayName ?: "Select"} ▾") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    configured.forEach { config ->
                        DropdownMenuItem(
                            text = { Text(config.displayName + " · " + config.defaultModel) },
                            onClick = { selectedId = config.id; menuOpen = false; error = null }
                        )
                    }
                }
            }
        }

        if (configured.isEmpty()) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text("Connect an AI provider to start chatting.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onConfigureProviders, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Configure provider")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Text(
                            "Ask about code, explain terminal errors, or get help with your project.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                items(messages) { message ->
                    Column(Modifier.fillMaxWidth()) {
                        Text(
                            if (message.role == "user") "YOU" else "TERJE AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(message.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (busy) item { Text("Thinking…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (descriptor != null && !supported) {
                Text(
                    "Provider protocol: ${descriptor.protocol.name.replace('_', ' ')}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Message AI…") },
                    enabled = !busy && selected != null && supported,
                    maxLines = 4
                )
                Button(
                    onClick = {
                        val config = selected ?: return@Button
                        val text = draft.trim()
                        if (text.isEmpty() || busy) return@Button
                        val key = secrets.get(config.apiKeyReference)
                        if (key.isNullOrBlank() && descriptor?.requiresApiKey != false) {
                            error = "API key is missing. Open Providers and save the key."
                            return@Button
                        }
                        val providerKey = key.orEmpty()
                        val history = messages.map { ChatMessage(it.role, it.content) } + ChatMessage("user", text)
                        messages.add(UiChatMessage("user", text))
                        val assistantIndex = messages.size
                        messages.add(UiChatMessage("assistant", ""))
                        draft = ""
                        busy = true
                        error = null
                        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
                        aiExecutor.execute {
                            val result = runCatching {
                                ConfiguredProviderFactory.create(
                                    config, requireNotNull(descriptor), providerKey
                                ).stream(ChatRequest(config.defaultModel, history)) { delta ->
                                    mainHandler.post {
                                        if (assistantIndex in messages.indices) {
                                            val current = messages[assistantIndex]
                                            messages[assistantIndex] = current.copy(content = current.content + delta)
                                        }
                                    }
                                }
                            }
                            mainHandler.post {
                                result.fold(
                                    onSuccess = { response ->
                                        if (assistantIndex in messages.indices) {
                                            if (response.content.isBlank()) messages.removeAt(assistantIndex)
                                            else messages[assistantIndex] = UiChatMessage("assistant", response.content)
                                        }
                                    },
                                    onFailure = { failure ->
                                        error = failure.message ?: "AI request failed."
                                        if (assistantIndex in messages.indices && messages[assistantIndex].content.isBlank()) {
                                            messages.removeAt(assistantIndex)
                                        }
                                        draft = text
                                    }
                                )
                                busy = false
                            }
                        }
                    }
                    },
                    enabled = !busy && draft.isNotBlank() && selected != null && supported
                ) { Text("Send") }
            }
        }
    }
}
