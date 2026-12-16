package dev.terje.ui.build

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.terje.core.model.EngineState
import dev.terje.core.model.Project
import dev.terje.engine.process.ProcessExecutor
import dev.terje.linux.AppLinuxEnvironment
import dev.terje.linux.ApkPackageManager
import dev.terje.linux.BindMount
import dev.terje.linux.ProotCommandBuilder
import dev.terje.storage.WorkspacePaths
import dev.terje.ai.security.FileAuditLog
import dev.terje.workspace.setup.PlannedCommand
import dev.terje.workspace.setup.ProjectSetupExecutor
import dev.terje.workspace.setup.ProjectSetupPlanner
import java.io.File
import java.util.concurrent.Executors

private val buildWorker = Executors.newSingleThreadExecutor()
private val buildHandler = Handler(Looper.getMainLooper())

@Composable
fun ProjectBuildScreen(project: Project, onBack: () -> Unit) {
    val context = LocalContext.current
    val environment = remember(context) { AppLinuxEnvironment(context.applicationContext) }
    val state = environment.state()
    val plan = remember(project.id) { ProjectSetupPlanner().plan(project.detectedStack) }
    val executor = remember(project.id) {
        ProjectSetupExecutor(
            environment.prootExecutable(),
            environment.rootDirectory(),
            environment.environmentVariables(),
            ProcessExecutor(),
            FileAuditLog(File(WorkspacePaths(context).logs, "project-commands.jsonl"))
        )
    }
    val packageManager = remember(project.id) {
        val mounts = listOf(BindMount(File("/dev"), "/dev"), BindMount(File("/proc"), "/proc"), BindMount(File("/sys"), "/sys"))
        ApkPackageManager(ProotCommandBuilder(environment.prootExecutable(), environment.rootDirectory(), environment.environmentVariables(), mounts))
    }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var output by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<PlannedCommand?>(null) }

    fun installDependencies() {
        if (busy || state !is EngineState.Ready || plan.packageNames.isEmpty()) return
        busy = true
        status = "Installing project toolchain packages…"
        buildWorker.execute {
            val result = runCatching { packageManager.install(plan.packageNames) }
            buildHandler.post {
                busy = false
                result.fold(
                    { process ->
                        status = if (!process.timedOut && process.exitCode == 0) "Project packages installed."
                        else "Package installation failed (exit " + process.exitCode + ")."
                        output = process.stdout + if (process.stderr.isBlank()) "" else "\n" + process.stderr
                    },
                    { error -> status = error.message ?: "Package installation failed." }
                )
            }
        }
    }

    fun execute(command: PlannedCommand) {
        if (busy || state !is EngineState.Ready) return
        busy = true
        pending = null
        status = "Running: " + command.label + "…"
        output = ""
        buildWorker.execute {
            val result = runCatching { executor.execute(File(project.rootPath), command, approvedForThisInvocation = true) }
            buildHandler.post {
                busy = false
                result.fold(
                    { process ->
                        status = if (process.timedOut) "Command timed out." else "Finished with exit code " + process.exitCode + "."
                        output = process.stdout + if (process.stderr.isBlank()) "" else "\n[stderr]\n" + process.stderr
                    },
                    { error -> status = error.message ?: "Command failed." }
                )
            }
        }
    }

    pending?.let { command ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Approve command") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(command.label)
                    Text((listOf(command.executable) + command.arguments).joinToString(" "), style = MaterialTheme.typography.bodySmall)
                    Text("This command will execute inside the project's Linux workspace. Review it before approving.")
                }
            },
            confirmButton = { TextButton(onClick = { execute(command) }) { Text("Run command") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancel") } }
        )
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("Back") }
            Text("Build & Run", style = MaterialTheme.typography.titleLarge)
        }
        Text(project.name + " · " + project.detectedStack.name, style = MaterialTheme.typography.labelMedium)
        when (state) {
            EngineState.Missing -> Text("Install Alpine Linux from Workspace first.", color = MaterialTheme.colorScheme.error)
            EngineState.Installing -> Text("Linux environment is installing.")
            is EngineState.Failed -> Text(state.reason, color = MaterialTheme.colorScheme.error)
            is EngineState.Ready -> Text("Linux ready · " + state.architecture, color = MaterialTheme.colorScheme.primary)
        }
        if (plan.packageNames.isNotEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Required packages", style = MaterialTheme.typography.titleSmall)
                    Text(plan.packageNames.joinToString(), style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { installDependencies() }, enabled = !busy && state is EngineState.Ready) {
                        Text("Install project dependencies")
                    }
                }
            }
        }
        if (plan.setupCommands.isNotEmpty()) {
            Text("Build / setup", style = MaterialTheme.typography.titleMedium)
            plan.setupCommands.forEach { command ->
                OutlinedButton(onClick = { pending = command }, enabled = !busy && state is EngineState.Ready, modifier = Modifier.fillMaxWidth()) {
                    Text(command.label)
                }
            }
        }
        if (plan.runCommands.isNotEmpty()) {
            Text("Run", style = MaterialTheme.typography.titleMedium)
            plan.runCommands.forEach { command ->
                Button(onClick = { pending = command }, enabled = !busy && state is EngineState.Ready, modifier = Modifier.fillMaxWidth()) {
                    Text(command.label)
                }
            }
        }
        if (plan.setupCommands.isEmpty() && plan.runCommands.isEmpty() && plan.packageNames.isEmpty()) {
            Text("No automated build recipe is available for this project type yet.")
        }
        if (busy) androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        status?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        if (output.isNotBlank()) {
            Text("Output", style = MaterialTheme.typography.titleSmall)
            Text(output, modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
}
