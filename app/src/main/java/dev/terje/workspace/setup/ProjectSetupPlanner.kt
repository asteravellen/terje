package dev.terje.workspace.setup

import dev.terje.core.model.ProjectStack

/**
 * Produces reviewable setup proposals only. It never installs packages or runs
 * project scripts; a separate policy-gated executor must do that after approval.
 */
class ProjectSetupPlanner {
    fun plan(stack: ProjectStack): ProjectSetupPlan = when (stack) {
        ProjectStack.NODE -> ProjectSetupPlan(
            stack,
            listOf("nodejs", "npm"),
            listOf(PlannedCommand("Install project dependencies", "npm", listOf("install"))),
            listOf(PlannedCommand("Start development server", "npm", listOf("run", "dev", "--", "--host", "127.0.0.1"))),
            3000
        )
        ProjectStack.PYTHON -> ProjectSetupPlan(
            stack,
            listOf("python3", "py3-pip", "py3-virtualenv"),
            listOf(
                PlannedCommand("Create virtual environment", "python3", listOf("-m", "venv", ".venv")),
                PlannedCommand("Install Python dependencies", ".venv/bin/pip", listOf("install", "-r", "requirements.txt"))
            ),
            listOf(PlannedCommand("Run application", ".venv/bin/python", listOf("main.py")))
        )
        ProjectStack.RUST -> ProjectSetupPlan(
            stack,
            listOf("rust", "cargo"),
            listOf(PlannedCommand("Build Rust project", "cargo", listOf("build"))),
            listOf(PlannedCommand("Run Rust project", "cargo", listOf("run")))
        )
        ProjectStack.GO -> ProjectSetupPlan(
            stack,
            listOf("go"),
            listOf(PlannedCommand("Download Go modules", "go", listOf("mod", "download"))),
            listOf(PlannedCommand("Run Go application", "go", listOf("run", ".")))
        )
        ProjectStack.CMAKE -> ProjectSetupPlan(
            stack,
            listOf("build-base", "cmake", "ninja"),
            listOf(
                PlannedCommand("Configure CMake", "cmake", listOf("-S", ".", "-B", "build", "-G", "Ninja")),
                PlannedCommand("Build project", "cmake", listOf("--build", "build"))
            ),
            emptyList()
        )
        ProjectStack.GRADLE, ProjectStack.ANDROID -> ProjectSetupPlan(
            stack,
            listOf("openjdk17", "gradle"),
            listOf(PlannedCommand("Build Gradle project", "./gradlew", listOf("build"))),
            emptyList()
        )
        ProjectStack.WEB_STATIC -> ProjectSetupPlan(
            stack,
            listOf("python3"),
            emptyList(),
            listOf(PlannedCommand("Start static preview server", "python3", listOf("-m", "http.server", "3000", "--bind", "127.0.0.1"))),
            3000
        )
        ProjectStack.UNKNOWN -> ProjectSetupPlan(stack, emptyList(), emptyList(), emptyList())
    }
}
