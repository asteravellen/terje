package dev.terje.ui.ai

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import dev.terje.ai.provider.ProviderCatalog
import dev.terje.ai.provider.ProviderConfig
import dev.terje.ai.provider.ProviderSettingsStore

@Composable
fun ProvidersScreen(onBack: (() -> Unit)? = null) {
    val context = LocalContext.current
    val store = remember(context) { ProviderSettingsStore(context) }
    var selectedId by rememberSaveable { mutableStateOf("openai") }
    var baseUrl by rememberSaveable { mutableStateOf("https://api.openai.com/v1") }
    var model by rememberSaveable { mutableStateOf("gpt-4.1-mini") }
    var apiKey by rememberSaveable { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(store.all()) }
    val selected = ProviderCatalog.providers.first { it.id == selectedId }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("AI providers", style = MaterialTheme.typography.titleLarge)
            if (onBack != null) Button(onClick = onBack) { Text("Back to AI") }
        }
        Text(
            "Supports OpenAI-compatible, Anthropic Messages, and Gemini APIs. Ollama supports a local endpoint without a key; credentials are encrypted.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(ProviderCatalog.providers, key = { it.id }) { provider ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedId = provider.id
                        baseUrl = provider.defaultBaseUrl
                        model = when (provider.id) {
                            "openai" -> "gpt-4.1-mini"
                            "anthropic" -> "claude-sonnet-4-20250514"
                            "gemini" -> "gemini-2.5-flash"
                            "ollama" -> "llama3.2"
                            else -> ""
                        }
                        status = null
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedId == provider.id) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(provider.displayName, style = MaterialTheme.typography.titleSmall)
                        Text(provider.protocol.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("Base URL") }, singleLine = true)
        OutlinedTextField(value = model, onValueChange = { model = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("Default model") }, singleLine = true)
        if (selected.requiresApiKey || selected.id == "custom") {
            OutlinedTextField(value = apiKey, onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("API key") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation())
        }
        Button(
            onClick = {
                runCatching {
                    val config = ProviderConfig(
                        id = selected.id, displayName = selected.displayName,
                        baseUrl = baseUrl.trim(), defaultModel = model.trim(),
                        apiKeyReference = "provider:${selected.id}"
                    )
                    store.save(config, apiKey.takeIf { it.isNotBlank() })
                    apiKey = ""
                    saved = store.all()
                    status = "Saved ${selected.displayName}. Credentials are encrypted."
                }.onFailure { status = it.message ?: "Unable to save provider." }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = baseUrl.startsWith("https://") ||
                (selected.id == "ollama" && baseUrl.startsWith("http://127.0.0.1"))
        ) { Text("Save provider") }
        status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        Text("Configured (${saved.size})", style = MaterialTheme.typography.titleMedium)
        saved.forEach { config ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(config.displayName, style = MaterialTheme.typography.bodyMedium)
                    Text("${config.defaultModel} · ${config.baseUrl}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = {
                    store.remove(config.id)
                    saved = store.all()
                    status = "Removed ${config.displayName}."
                }) { Text("Remove") }
            }
        }
    }
}
