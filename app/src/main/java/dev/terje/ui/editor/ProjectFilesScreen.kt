package dev.terje.ui.editor

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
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

@OptIn(ExperimentalFoundationApi::class)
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
    var dialog by remember { mutableStateOf<String?>(null) }
    var dialogName by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<WorkspaceEntry?>(null) }

    fun refresh(path: String = currentPath) {
        loading = true
        projectFileWorker.execute {
            val result = runCatching { service.list(path) }
            projectFileHandler.post {
                loading = false
                result.fold({ entries = it; currentPath = path }, { message = it.message ?: "Unable to list directory" })
            }
        }
    }

    fun loadDirectory(path: String) {
        message = null
        loading = true
        projectFileWorker.execute {
            val result = runCatching { service.list(path) }
            projectFileHandler.post {
                loading = false
                result.fold({ entries = it; currentPath = path; openFile = null }, { message = it.message ?: "Unable to list directory" })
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
                result.fold({ editorText = it; openFile = entry.relativePath }, { message = it.message ?: "Unable to open file" })
            }
        }
    }

    fun runFileOperation(label: String, operation: () -> Unit) {
        loading = true
        message = label
        projectFileWorker.execute {
            val result = runCatching(operation)
            projectFileHandler.post {
                loading = false
                message = result.fold({ "$label complete" }, { it.message ?: "$label failed" })
                if (result.isSuccess) refresh()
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

    LaunchedEffect(project.id) { refresh("") }

    if (dialog != null) {
        AlertDialog(
            onDismissRequest = { dialog = null; selectedEntry = null },
            title = { Text(when (dialog) { "new-file" -> "Create file"; "new-folder" -> "Create folder"; "rename" -> "Rename"; else -> "Delete entry?" }) },
            text = {
                if (dialog == "delete") Text("Delete ${selectedEntry?.name}? This cannot be undone.")
                else OutlinedTextField(value = dialogName, onValueChange = { dialogName = it }, singleLine = true, label = { Text("Name") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val mode = dialog
                    val entry = selectedEntry
                    val name = dialogName.trim()
                    dialog = null
                    selectedEntry = null
                    when (mode) {
                        "new-file" -> if (name.isNotEmpty()) runFileOperation("Create file") { service.createFile(childPath(currentPath, name)) }
                        "new-folder" -> if (name.isNotEmpty()) runFileOperation("Create folder") { service.createDirectory(childPath(currentPath, name)) }
                        "rename" -> if (entry != null && name.isNotEmpty()) runFileOperation("Rename") { service.rename(entry.relativePath, name) }
                        "delete" -> if (entry != null) runFileOperation("Delete") { service.delete(entry.relativePath) }
                    }
                    dialogName = ""
                }) { Text(if (dialog == "delete") "Delete" else "Confirm") }
            },
            dismissButton = { TextButton(onClick = { dialog = null; selectedEntry = null }) { Text("Cancel") } }
        )
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = if (openFile != null) {
                { openFile = null; editorText = ""; refresh() }
            } else onBack) { Text(if (openFile != null) "Files" else "Back") }
            Text(project.name, style = MaterialTheme.typography.titleMedium)
        }

        if (openFile == null) {
            Text(if (currentPath.isBlank()) "/" else "/$currentPath", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { dialog = "new-file" }) { Text("New file") }
                OutlinedButton(onClick = { dialog = "new-folder" }) { Text("New folder") }
                if (currentPath.isNotBlank()) TextButton(onClick = { loadDirectory(currentPath.substringBeforeLast('/', "")) }) { Text("Up") }
            }
            if (loading) Text("Working…", color = MaterialTheme.colorScheme.secondary)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(entries, key = { it.relativePath }) { entry ->
                    Card(Modifier.fillMaxWidth().combinedClickable(
                        onClick = { if (entry.directory) loadDirectory(entry.relativePath) else openTextFile(entry) },
                        onLongClick = { selectedEntry = entry; dialogName = entry.name; dialog = "rename" }
                    )) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text((if (entry.directory) "▸ " else "  ") + entry.name, style = MaterialTheme.typography.bodyMedium)
                                Text(if (entry.directory) "Folder" else formatSize(entry.sizeBytes), style = MaterialTheme.typography.labelSmall)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (!entry.directory) TextButton(onClick = { openTextFile(entry) }) { Text("Open") }
                                TextButton(onClick = { selectedEntry = entry; dialogName = entry.name; dialog = "rename" }) { Text("Rename") }
                                TextButton(onClick = { selectedEntry = entry; dialog = "delete" }) { Text("Delete") }
                            }
                        }
                    }
                }
            }
        } else {
            Text(openFile.orEmpty(), style = MaterialTheme.typography.labelMedium)
            Text(languageLabel(openFile.orEmpty()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = editorText,
                onValueChange = { editorText = it },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = { Text("File contents") },
                minLines = 12
            )
            Button(onClick = { saveFile() }, enabled = !saving) { Text(if (saving) "Saving…" else "Save file") }
        }

        message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary) }
    }
}

private fun childPath(parent: String, name: String): String {
    require(name.isNotBlank() && name != "." && name != ".." && !name.contains('/') && !name.contains('\\')) {
        "Enter a valid name, not a path"
    }
    return if (parent.isBlank()) name else "$parent/$name"
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "${bytes / (1024 * 1024)} MB"
}

private fun languageLabel(path: String): String = when (path.substringAfterLast('.', "").lowercase()) {
    "kt", "kts" -> "Kotlin"
    "java" -> "Java"
    "py" -> "Python"
    "js", "mjs", "cjs" -> "JavaScript"
    "ts", "tsx" -> "TypeScript"
    "jsx" -> "React JSX"
    "rs" -> "Rust"
    "go" -> "Go"
    "c", "h" -> "C"
    "cpp", "cc", "cxx", "hpp" -> "C++"
    "html", "htm" -> "HTML"
    "css", "scss" -> "CSS"
    "json" -> "JSON"
    "xml" -> "XML"
    "md" -> "Markdown"
    "sh", "bash" -> "Shell"
    "yml", "yaml" -> "YAML"
    "toml" -> "TOML"
    else -> "Plain text"
}
