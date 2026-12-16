package dev.terje.ai.agent

import dev.terje.ai.security.AgentTool
import dev.terje.ai.security.ToolRisk
import dev.terje.workspace.files.WorkspaceFileService

class WorkspaceToolHandlers(private val files: WorkspaceFileService) {
    fun all(): Map<String, AgentToolHandler> {
        val read = object : AgentToolHandler {
            override val definition = AgentTool(
                "workspace.read", "Read a UTF-8 text file from the active project",
                ToolRisk.READ_ONLY, requiresApproval = false
            )
            override fun execute(arguments: Map<String, String>): String =
                files.readText(arguments.required("path"))
        }
        val list = object : AgentToolHandler {
            override val definition = AgentTool(
                "workspace.list", "List entries in the active project",
                ToolRisk.READ_ONLY, requiresApproval = false
            )
            override fun execute(arguments: Map<String, String>): String =
                files.list(arguments["path"].orEmpty()).joinToString("\n") {
                    "${if (it.directory) "DIR" else "FILE"}\t${it.sizeBytes}\t${it.relativePath}"
                }
        }
        val write = object : AgentToolHandler {
            override val definition = AgentTool(
                "workspace.write", "Create or replace a UTF-8 text file in the active project",
                ToolRisk.WORKSPACE_WRITE, requiresApproval = true
            )
            override fun execute(arguments: Map<String, String>): String {
                files.writeText(arguments.required("path"), arguments.required("content"))
                return "File written"
            }
        }
        return listOf(read, list, write).associateBy { it.definition.name }
    }

    private fun Map<String, String>.required(name: String): String =
        this[name]?.takeIf { it.isNotEmpty() } ?: throw IllegalArgumentException("Missing argument: $name")
}
