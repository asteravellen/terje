package dev.terje.ui.projects

import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.terje.core.model.Project
import dev.terje.ui.editor.ProjectFilesScreen
import dev.terje.ui.build.ProjectBuildScreen
import dev.terje.workspace.ProjectWorkspace
import java.io.File
import java.util.concurrent.Executors

private val importExecutor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

@Composable
fun ProjectsScreen() {
    val context = LocalContext.current
    val workspace = remember(context) { ProjectWorkspace(context) }
    val projects = remember { mutableStateListOf<Project>() }
    var importing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var selectedProject by remember { mutableStateOf<Project?>(null) }
    var projectMode by remember { mutableStateOf("files") }

    LaunchedEffect(workspace) {
        projects.clear()
        projects.addAll(workspace.listProjects())
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && !importing) {
            importing = true
            message = "Importing archive…"
            importExecutor.execute {
                var temporary: File? = null
                try {
                    val displayName = context.contentResolver.query(
                        uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    }?.substringBeforeLast('.') ?: "Imported project"
                    val archive = File.createTempFile("terje-project-", ".zip", context.cacheDir)
                    temporary = archive
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        archive.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Unable to open selected archive")
                    val imported = workspace.importZip(archive, displayName)
                    mainHandler.post {
                        projects.add(0, imported)
                        message = "Imported ${imported.name} · ${imported.detectedStack}"
                        importing = false
                    }
                } catch (error: Throwable) {
                    mainHandler.post {
                        message = error.message ?: "Project import failed"
                        importing = false
                    }
                } finally {
                    temporary?.delete()
                }
            }
        }
    }

    selectedProject?.let { project ->
        if (projectMode == "build") ProjectBuildScreen(project = project, onBack = { projectMode = "files" })
        else ProjectFilesScreen(project = project, onBack = { selectedProject = null })
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Projects", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Import, browse, and edit local development projects.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { picker.launch(arrayOf("application/zip", "application/octet-stream")) },
                enabled = !importing
            ) { Text("Import ZIP") }
        }

        if (importing) CircularProgressIndicator()
        message?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }

        if (projects.isEmpty()) {
            Text(
                "No projects imported yet. Choose a ZIP archive to add a project to TERJE's private workspace.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(projects, key = { it.id }) { project ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedProject = project; projectMode = "files" },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(project.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                project.detectedStack.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                project.rootPath,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Open files", modifier = Modifier.clickable { selectedProject = project; projectMode = "files" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text("Build / Run", modifier = Modifier.clickable { selectedProject = project; projectMode = "build" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
