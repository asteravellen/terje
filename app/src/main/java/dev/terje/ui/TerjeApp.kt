package dev.terje.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.terje.core.model.EngineState
import dev.terje.engine.terminal.LinuxTerminalController
import dev.terje.engine.terminal.TerminalSessionHandle
import dev.terje.linux.LinuxBootstrapManager
import dev.terje.ui.ai.ProvidersScreen
import dev.terje.ui.ai.AIWorkspaceScreen
import dev.terje.ui.projects.ProjectsScreen
import dev.terje.ui.runtimes.LanguageCatalogScreen
import dev.terje.ui.runtimes.RuntimeCatalogScreen
import dev.terje.ui.terminal.TerminalPane
import dev.terje.ui.mcp.McpServersScreen
import java.util.concurrent.Executors

private val bootstrapExecutor = Executors.newSingleThreadExecutor()
private val uiHandler = Handler(Looper.getMainLooper())

@Composable
fun TerjeApp() {
    val context = LocalContext.current
    val terminal = remember(context) { LinuxTerminalController(context) }
    val bootstrap = remember(context) { LinuxBootstrapManager(context) }
    var destination by rememberSaveable { mutableIntStateOf(0) }
    var showProviderSettings by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val items = listOf("Terminal", "Projects", "AI", "Tools")
                val icons = listOf(Icons.Rounded.Terminal, Icons.Rounded.FolderOpen, Icons.Rounded.SmartToy, Icons.Rounded.Memory)
                items.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = destination == index,
                        onClick = { destination = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("TERJE", style = MaterialTheme.typography.titleLarge)
                    Text(
                        listOf("Linux workspace", "Project workspace", "AI providers", "Development tools")[destination],
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("0.1.0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(Modifier.fillMaxSize().padding(horizontal = if (destination == 0) 0.dp else 16.dp)) {
                when (destination) {
                    0 -> TerminalHome(terminal, bootstrap)
                    1 -> ProjectsScreen()
                    2 -> if (showProviderSettings) ProvidersScreen(onBack = { showProviderSettings = false }) else AIWorkspaceScreen { showProviderSettings = true }
                    else -> ToolsHome()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TerminalHome(controller: LinuxTerminalController, bootstrap: LinuxBootstrapManager) {
    LaunchedEffect(controller) { controller.refresh() }
    var installing by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aiPanelOpen by rememberSaveable { mutableStateOf(false) }
    var aiSettingsOpen by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Terminal", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { aiPanelOpen = true }) { Icon(Icons.Rounded.SmartToy, contentDescription = "Open AI assistant") }
        }
        when (val state = controller.engineState) {
            EngineState.Missing -> {
                TerminalEmptyState(
                    "Linux is not installed",
                    "Install Alpine Linux to use a real shell, package manager, compilers, and development tools.",
                    if (installing) "Installing…" else "Install Linux",
                    !installing
                ) {
                    installing = true
                    error = null
                    notice = "Preparing and verifying Alpine Linux…"
                    bootstrapExecutor.execute {
                        val result = runCatching { bootstrap.installAlpineArm64() }
                        uiHandler.post {
                            installing = false
                            notice = result.fold({ "Linux environment installed." }, { it.message ?: "Installation failed." })
                            controller.refresh()
                        }
                    }
                }
            }
            EngineState.Installing -> TerminalEmptyState("Installing Linux", "Preparing the Linux root filesystem.", null, false) {}
            is EngineState.Failed -> TerminalEmptyState(
                "Linux setup needs attention", state.reason, "Retry installation", !installing
            ) {
                installing = true
                bootstrapExecutor.execute {
                    val result = runCatching { bootstrap.installAlpineArm64() }
                    uiHandler.post {
                        installing = false
                        notice = result.fold({ "Linux environment installed." }, { it.message ?: "Installation failed." })
                        controller.refresh()
                    }
                }
            }
            is EngineState.Ready -> {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                        Text(" " + state.architecture + " · Linux ready ", Modifier.padding(6.dp), style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(controller.sessions.size.toString() + "/" + LinuxTerminalController.MAX_SESSIONS + " sessions",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    IconButton(
                        onClick = { error = runCatching { controller.start() }.exceptionOrNull()?.message },
                        enabled = controller.sessions.size < LinuxTerminalController.MAX_SESSIONS
                    ) { Icon(Icons.Rounded.Add, contentDescription = "New terminal session") }
                }

                if (controller.sessions.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        controller.sessions.forEachIndexed { index, session ->
                            SessionTab(
                                index + 1,
                                controller.activeSession?.session === session.session,
                                onSelect = { controller.select(session) },
                                onClose = { controller.close(session) }
                            )
                        }
                    }
                }

                error?.let { Text(it, Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall) }
                notice?.let { Text(it, Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall) }

                val active = controller.activeSession
                if (active == null) {
                    TerminalEmptyState(
                        "Terminal ready",
                        "Open a shell session. Your terminal stays the main workspace; AI, projects, and tools are one tap away.",
                        "Open terminal",
                        true
                    ) { error = runCatching { controller.start() }.exceptionOrNull()?.message }
                } else {
                    TerminalPane(active, Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
        if (installing) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Text("  Setting up Linux…", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    if (aiPanelOpen) {
        ModalBottomSheet(
            onDismissRequest = { aiPanelOpen = false; aiSettingsOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            if (aiSettingsOpen) {
                ProvidersScreen(onBack = { aiSettingsOpen = false })
            } else {
                AIWorkspaceScreen(onConfigureProviders = { aiSettingsOpen = true })
            }
        }
    }
}

@Composable
private fun SessionTab(number: Int, selected: Boolean, onSelect: () -> Unit, onClose: () -> Unit) {
    Surface(
        onClick = onSelect,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.small
    ) {
        Row(Modifier.padding(start = 10.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Shell $number", style = MaterialTheme.typography.labelMedium)
            IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close shell", modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun TerminalEmptyState(title: String, detail: String, action: String?, enabled: Boolean, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 30.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(42.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) {
            Button(onClick = onAction, enabled = enabled, modifier = Modifier.padding(top = 12.dp)) { Text(action) }
        }
    }
}

@Composable
private fun ToolsHome() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selected == 0) Button(onClick = { selected = 0 }) { Text("Runtimes") }
            else OutlinedButton(onClick = { selected = 0 }) { Text("Runtimes") }
            if (selected == 1) Button(onClick = { selected = 1 }) { Text("Languages") }
            else OutlinedButton(onClick = { selected = 1 }) { Text("Languages") }
            if (selected == 2) Button(onClick = { selected = 2 }) { Text("MCP") }
            else OutlinedButton(onClick = { selected = 2 }) { Text("MCP") }
        }
        when (selected) {
            0 -> RuntimeCatalogScreen()
            1 -> LanguageCatalogScreen()
            else -> McpServersScreen()
        }
    }
}
