package dev.terje.ui.editor

import android.os.Handler
import android.os.Looper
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.terje.core.model.Project
import dev.terje.workspace.files.WorkspaceEntry
import dev.terje.workspace.files.WorkspaceFileService
import java.io.File
import java.util.concurrent.Executors

private val projectFileWorker = Executors.newSingleThreadExecutor()
private val projectFileHandler = Handler(Looper.getMainLooper())

@Composable
fun ProjectFilesScreen(project: Project, onBack: () -> Unit) {
    val service = remember(project.id) { WorkspaceFileService(File(project.rootPath)) }
    var currentPath by rememberSaveable(project.id) { mutableStateOf("") }
    var entries by remember { mutableStateOf<List<WorkspaceEntry>>(emptyList()) }
    var openFile by rememberSaveable(project.id) { mutableStateOf<String?>(null) }
    var editorText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun loadDirectory(path: String) {
        loading = true
        message = null
        projectFileWorker.execute {
            val result = runCatching { service.list(path) }
            projectFileHandler.post {
                loading = false
                result.fold(
                    { entries = it; currentPath = path; openFile = null },
                    { message = it.message ?: "Unable to list directory" }
                )
            }
        }
    }

    fun openTextFile(entry: WorkspaceEntry) {
        loading = true
        message = null
        projectFileWorker.execute {
            val result = runCatching { service.readText(entry.relativePath) }
            projectFileHandler.post {
                loading = false
                result.fold(
                    { editorText = it; openFile = entry.relativePath },
                    { message = it.message ?: "Unable to open file" }
                )
            }
        }
    }

    fun saveFile() {
        val path = openFile ?: return
        if (saving) return
        saving = true
        message = "Saving…"
        val content = editorText
        projectFileWorker.execute {
            val result = runCatching { service.writeText(path, content) }
            projectFileHandler.post {
                saving = false
                message = result.fold({ "Saved $path" }, { it.message ?: "Save failed" })
            }
        }
    }

    LaunchedEffect(project.id) { loadDirectory("") }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = if (openFile != null) {
                { openFile = null; editorText = "" }
            } else onBack) { Text(if (openFile != null) "Files" else "Back") }
            Text(project.name, style = MaterialTheme.typography.titleMedium)
        }

        if (openFile == null) {
            Text(if (currentPath.isBlank()) "/" else "/$currentPath", style = MaterialTheme.typography.labelMedium)
            if (currentPath.isNotBlank()) {
                TextButton(onClick = { loadDirectory(currentPath.substringBeforeLast('/', "")) }) {
                    Text("Up one level")
                }
            }
            if (loading) Text("Loading files…", color = MaterialTheme.colorScheme.secondary)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(entries, key = { it.relativePath }) { entry ->
                    Card(Modifier.fillMaxWidth().clickable {
                        if (entry.directory) loadDirectory(entry.relativePath) else openTextFile(entry)
                    }) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text((if (entry.directory) "▸ " else "  ") + entry.name, style = MaterialTheme.typography.bodyMedium)
                                if (!entry.directory) Text(
                                    "${entry.sizeBytes} bytes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(if (entry.directory) "Folder" else "Open", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        } else {
            Text(openFile.orEmpty(), style = MaterialTheme.typography.labelMedium)
            OutlinedTextField(
                value = editorText,
                onValueChange = { editorText = it },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = { Text("File contents") },
                minLines = 12
            )
            Button(onClick = { saveFile() }, enabled = !saving) {
                Text(if (saving) "Saving…" else "Save file")
            }
        }

        message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary) }
    }
}
