package dev.terje.workspace

import android.content.Context
import dev.terje.core.model.Project
import dev.terje.workspace.archive.SafeZipExtractor
import dev.terje.workspace.detect.ProjectDetector
import java.io.File
import java.util.UUID

class ProjectWorkspace(
    context: Context,
    private val extractor: SafeZipExtractor = SafeZipExtractor(),
    private val detector: ProjectDetector = ProjectDetector()
) {
    private val projectsRoot = File(context.filesDir, "workspaces/projects").apply { mkdirs() }

    fun listProjectDirectories(): List<File> =
        projectsRoot.listFiles()?.filter { it.isDirectory && !it.name.startsWith(".staging-") }
            ?.sortedBy { it.name }.orEmpty()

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
            return Project(id, displayName.ifBlank { archive.nameWithoutExtension }, root.absolutePath, stack)
        } catch (error: Throwable) {
            staging.deleteRecursively()
            throw error
        }
    }
}
