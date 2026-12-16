package dev.terje.workspace.setup

import dev.terje.core.model.ProjectStack

data class PlannedCommand(
    val label: String,
    val executable: String,
    val arguments: List<String>,
    val requiresApproval: Boolean = true
)

data class ProjectSetupPlan(
    val stack: ProjectStack,
    val packageNames: List<String>,
    val setupCommands: List<PlannedCommand>,
    val runCommands: List<PlannedCommand>,
    val defaultPreviewPort: Int? = null
)
