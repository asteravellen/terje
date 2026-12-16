package dev.terje.workspace

import android.content.Context
import dev.terje.core.model.Project
import dev.terje.core.model.ProjectStack
import dev.terje.workspace.archive.SafeZipExtractor
import dev.terje.workspace.detect.ProjectDetector
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.util.UUID

class ProjectWorkspace(
    context: Context,
    private val extractor: SafeZipExtractor = SafeZipExtractor(),
    private val detector: ProjectDetector = ProjectDetector()
) {
    private val projectsRoot = File(context.filesDir, "workspaces/projects").apply { mkdirs() }
    private val metadataRoot = File(projectsRoot, ".metadata").apply { mkdirs() }

    fun listProjects(): List<Project> = metadataRoot.listFiles()
        ?.filter { it.isFile && it.extension == "json" }
        ?.mapNotNull { file ->
            runCatching {
                val json = JSONObject(file.readText())
                Project(
                    id = json.getString("id"),
                    name = json.getString("name"),
                    rootPath = json.getString("rootPath"),
                    detectedStack = runCatching {
                        ProjectStack.valueOf(json.getString("detectedStack"))
                    }.getOrDefault(ProjectStack.UNKNOWN),
                    createdAt = Instant.parse(json.getString("createdAt"))
                )
            }.getOrNull()
        }?.sortedByDescending { it.createdAt }.orEmpty()

    fun listProjectDirectories(): List<File> =
        projectsRoot.listFiles()?.filter {
            it.isDirectory && it.name != ".metadata" && !it.name.startsWith(".staging-")
        }?.sortedBy { it.name }.orEmpty()

    fun importZip(archive: File, displayName: String): Project {
        val id = UUID.randomUUID().toString()
        val staging = File(projectsRoot, ".staging-$id")
        val finalDirectory = File(projectsRoot, id)
        try {
            extractor.extract(archive, staging)
            val children = staging.listFiles().orEmpty()
            val nestedRoot = children.singleOrNull()?.takeIf { it.isDirectory }
            val detectedRoot = nestedRoot ?: staging
            val stack = detector.detect(detectedRoot)
            if (!staging.renameTo(finalDirectory)) throw IllegalStateException("Unable to finalize import")
            val root = nestedRoot?.let { File(finalDirectory, it.name) } ?: finalDirectory
            val project = Project(
                id = id,
                name = displayName.ifBlank { archive.nameWithoutExtension },
                rootPath = root.absolutePath,
                detectedStack = stack
            )
            val metadata = JSONObject()
                .put("id", project.id)
                .put("name", project.name)
                .put("rootPath", project.rootPath)
                .put("detectedStack", project.detectedStack.name)
                .put("createdAt", project.createdAt.toString())
            File(metadataRoot, "$id.json").writeText(metadata.toString())
            return project
        } catch (error: Throwable) {
            staging.deleteRecursively()
            finalDirectory.deleteRecursively()
            throw error
        }
    }

    fun removeProject(id: String) {
        require(id.matches(Regex("^[a-fA-F0-9-]{36}$"))) { "Invalid project id" }
        File(metadataRoot, "$id.json").delete()
        File(projectsRoot, id).deleteRecursively()
    }
}
