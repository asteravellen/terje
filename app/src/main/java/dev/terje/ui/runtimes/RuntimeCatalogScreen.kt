package dev.terje.ui.runtimes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.terje.core.model.EngineState
import dev.terje.linux.*
import dev.terje.runtime.*
import java.io.File
import java.util.concurrent.Executors

private val runtimeWorker = Executors.newSingleThreadExecutor()

@Composable
fun RuntimeCatalogScreen() {
    val context = LocalContext.current
    val env = remember(context) { AppLinuxEnvironment(context.applicationContext) }
    val manager = remember(context) {
        val mounts = listOf(BindMount(File("/dev"), "/dev"), BindMount(File("/proc"), "/proc"), BindMount(File("/sys"), "/sys"))
        val builder = ProotCommandBuilder(env.prootExecutable(), env.rootDirectory(), env.environmentVariables(), mounts)
        RuntimeManager(ApkPackageManager(builder), RuntimeInspector(), env.rootDirectory(), env.prootExecutable(), env.environmentVariables())
    }
    val linux = env.state()
    var query by rememberSaveable { mutableStateOf("") }
    var statuses by remember { mutableStateOf<Map<String, RuntimeStatus>>(emptyMap()) }
    var busy by remember { mutableStateOf<Set<String>>(emptySet()) }
    var indexUpdating by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val results = RuntimeCatalog.search(query)

    fun perform(id: String, label: String, action: () -> RuntimeStatus) {
        if (linux !is EngineState.Ready || id in busy || indexUpdating) return
        busy = busy + id
        message = label + " " + (RuntimeCatalog.get(id)?.displayName ?: id) + "…"
        runtimeWorker.execute {
            val outcome = runCatching(action)
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                busy = busy - id
                outcome.fold(
                    { status ->
                        statuses = statuses + (id to status)
                        message = if (status.installed) status.runtime.displayName + " ready · " + status.versionOutput.orEmpty()
                            else status.runtime.displayName + " not detected after operation."
                    },
                    { error -> message = error.message ?: label + " failed." }
                )
            }
        }
    }

    fun refreshPackageIndexes() {
        if (linux !is EngineState.Ready || indexUpdating || busy.isNotEmpty()) return
        indexUpdating = true
        message = "Refreshing Alpine package indexes…"
        runtimeWorker.execute {
            val outcome = runCatching { manager.updatePackageIndexes() }
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                indexUpdating = false
                message = outcome.fold(
                    { result ->
                        if (!result.timedOut && result.exitCode == 0) {
                            "Package indexes refreshed successfully."
                        } else {
                            "APK index refresh failed: " + result.stderr.ifBlank { result.stdout }.take(1200)
                        }
                    },
                    { error -> "APK index refresh failed: " + (error.message ?: "Unknown error") }
                )
            }
        }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Runtime manager", style = MaterialTheme.typography.titleLarge)
        Text("Install toolchains into Alpine ARM64 using APK. A runtime is marked installed only after its executable passes a version check.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        when (linux) {
            EngineState.Missing -> Text("Install Alpine Linux from Workspace first.", color = MaterialTheme.colorScheme.error)
            EngineState.Installing -> Text("Linux is being prepared.")
            is EngineState.Failed -> Text("Linux is not ready: " + linux.reason, color = MaterialTheme.colorScheme.error)
            is EngineState.Ready -> Text("Linux ready · " + linux.architecture, color = MaterialTheme.colorScheme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Search runtime or package") }
            )
            OutlinedButton(
                enabled = linux is EngineState.Ready && !indexUpdating && busy.isEmpty(),
                onClick = { refreshPackageIndexes() },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(if (indexUpdating) "Refreshing…" else "Refresh APK")
            }
        }
        Text(results.size.toString() + " of " + RuntimeCatalog.runtimes.size + " runtimes", style = MaterialTheme.typography.labelMedium)
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results, key = { it.id }) { runtime ->
                val status = statuses[runtime.id]
                val working = runtime.id in busy
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(runtime.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("APK: " + runtime.packages.joinToString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(if (working) "Working" else if (status == null) "Not checked" else if (status.installed) "Installed" else "Not installed", style = MaterialTheme.typography.labelSmall)
                        }
                        status?.versionOutput?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(enabled = linux is EngineState.Ready && !working && !indexUpdating, onClick = {
                                perform(runtime.id, if (status?.installed == true) "Reinstall" else "Install") {
                                    manager.install(runtime.id)
                                }
                            }) { Text(if (status?.installed == true) "Reinstall" else "Install") }
                            TextButton(enabled = linux is EngineState.Ready && !working && !indexUpdating, onClick = {
                                perform(runtime.id, "Checking") { manager.inspect(runtime.id) }
                            }) { Text("Check") }
                            if (status?.installed == true) TextButton(enabled = !working && !indexUpdating, onClick = {
                                perform(runtime.id, "Removing") { manager.uninstall(runtime.id) }
                            }) { Text("Remove") }
                        }
                    }
                }
            }
        }
    }
}
