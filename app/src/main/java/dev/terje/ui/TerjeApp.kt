package dev.terje.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import dev.terje.core.model.EngineState
import dev.terje.engine.terminal.LinuxTerminalController
import dev.terje.linux.LinuxBootstrapManager
import dev.terje.ui.terminal.TerminalPane
import dev.terje.ui.projects.ProjectsScreen
import dev.terje.ui.ai.ProvidersScreen
import dev.terje.ui.runtimes.LanguageCatalogScreen
import dev.terje.ui.runtimes.RuntimeCatalogScreen
import java.util.concurrent.Executors

private data class Destination(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val bootstrapExecutor = Executors.newSingleThreadExecutor()
private val uiHandler = Handler(Looper.getMainLooper())

@Composable
fun TerjeApp() {
    val context = LocalContext.current
    val terminalController = remember(context) { LinuxTerminalController(context) }
    val bootstrapManager = remember(context) { LinuxBootstrapManager(context) }
    val destinations = listOf(
        Destination("Workspace", Icons.Rounded.Code),
        Destination("Projects", Icons.Rounded.FolderOpen),
        Destination("Terminal", Icons.Rounded.Terminal),
        Destination("Settings", Icons.Rounded.Tune),
        Destination("Languages", Icons.Rounded.Code),
        Destination("Runtimes", Icons.Rounded.Terminal)
    )
    var selected by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("TERJE", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Android development environment",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("0.1.0", style = MaterialTheme.typography.labelMedium)
            }

            when (selected) {
                0 -> WorkspaceHome(bootstrapManager, terminalController)
                1 -> ProjectsScreen()
                2 -> TerminalHome(terminalController)
                3 -> SettingsHome()
                4 -> LanguageCatalogScreen()
                else -> RuntimeCatalogScreen()
            }
        }
    }
}

@Composable
private fun WorkspaceHome(
    bootstrapManager: LinuxBootstrapManager,
    terminalController: LinuxTerminalController
) {
    var installing by remember { mutableStateOf(false) }
    var installMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Workspace", style = MaterialTheme.typography.titleLarge)

        when (val state = terminalController.engineState) {
            EngineState.Missing -> {
                StatusCard("Linux environment", "Not installed", "Install the Alpine ARM64 userspace to enable a real Linux shell and package manager.")
                Button(
                    onClick = {
                        installing = true
                        installMessage = "Downloading checksum, verifying archive, and installing Alpine Linux…"
                        bootstrapExecutor.execute {
                            val result = runCatching { bootstrapManager.installAlpineArm64() }
                            uiHandler.post {
                                installing = false
                                installMessage = result.fold(
                                    { "Linux root filesystem installed at ${it.absolutePath}" },
                                    { it.message ?: "Linux installation failed" }
                                )
                                terminalController.refresh()
                            }
                        }
                    },
                    enabled = !installing
                ) { Text(if (installing) "Installing…" else "Install Alpine Linux") }
            }
            EngineState.Installing -> StatusCard("Linux environment", "Installing", "Preparing the Linux root filesystem.")
            is EngineState.Failed -> StatusCard("Linux environment", "Setup incomplete", state.reason)
            is EngineState.Ready -> StatusCard("Linux environment", "Ready", "Alpine ARM64 userspace is installed and the PRoot runtime is available.")
        }

        if (installing) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        installMessage?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        StatusCard("AI integrations", "Provider core available", "Provider adapters are being connected to model selection, credentials, and agent workflows.")
        StatusCard("Project workspace", "ZIP import available", "Import archives into app-private storage and detect common project stacks.")
    }
}

@Composable
private fun TerminalHome(controller: LinuxTerminalController) {
    LaunchedEffect(controller) { controller.refresh() }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Terminal", style = MaterialTheme.typography.titleLarge)
            if (controller.activeSession == null) {
                Button(
                    onClick = {
                        error = runCatching { controller.start() }.exceptionOrNull()?.message
                    },
                    enabled = controller.engineState is EngineState.Ready
                ) { Text("Start session") }
            } else {
                Button(onClick = { controller.stop(); error = null }) { Text("Stop session") }
            }
        }

        when (val state = controller.engineState) {
            EngineState.Missing -> StatusCard(
                "Linux environment",
                "Not installed",
                "The Linux root filesystem has not been installed. TERJE will not launch a fake shell."
            )
            EngineState.Installing -> StatusCard("Linux environment", "Installing", "The root filesystem installer is running.")
            is EngineState.Failed -> StatusCard("Linux environment", "Setup incomplete", state.reason)
            is EngineState.Ready -> Text(
                "Linux ready · ${state.architecture}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        controller.activeSession?.let { handle ->
            TerminalPane(handle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SettingsHome() {
    Text("Settings", style = MaterialTheme.typography.titleLarge)
    ProvidersScreen()
    StatusCard("Execution security", "Policy required", "AI command approval and audit logging must be in place before agent execution.")
    StatusCard("Runtime manager", "Not installed", "Runtime packages will be managed inside the Linux userland.")
}

@Composable
private fun StatusCard(title: String, status: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(status, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
