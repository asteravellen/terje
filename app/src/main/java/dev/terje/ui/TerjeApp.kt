package dev.terje.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.terje.ui.projects.ProjectsScreen

private data class Destination(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun TerjeApp() {
    val destinations = listOf(
        Destination("Workspace", Icons.Rounded.Code),
        Destination("Projects", Icons.Rounded.FolderOpen),
        Destination("Terminal", Icons.Rounded.Terminal),
        Destination("Settings", Icons.Rounded.Tune)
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
                0 -> WorkspaceHome()
                1 -> ProjectsScreen()
                2 -> TerminalHome()
                else -> SettingsHome()
            }
        }
    }
}

@Composable
private fun WorkspaceHome() {
    Text("Workspace", style = MaterialTheme.typography.titleLarge)
    StatusCard("Linux environment", "Not installed", "Bootstrap integration is not implemented yet.")
    StatusCard("AI providers", "Not connected", "Provider adapters and secure key storage are planned.")
    StatusCard("Project workspace", "ZIP import available", "Import archives into app-private storage and detect common project stacks.")
}

@Composable
private fun TerminalHome() {
    Text("Terminal", style = MaterialTheme.typography.titleLarge)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("TERJE terminal", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "PTY engine is not connected yet. No shell command is executed by this screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsHome() {
    Text("Settings", style = MaterialTheme.typography.titleLarge)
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
