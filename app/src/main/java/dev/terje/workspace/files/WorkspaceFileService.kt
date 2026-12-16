package dev.terje.workspace.files

import java.io.File
import java.io.IOException
import java.nio.file.Files

data class WorkspaceEntry(
    val name: String,
    val relativePath: String,
    val directory: Boolean,
    val sizeBytes: Long
)

class WorkspaceFileService(
    workspaceRoot: File,
    private val maxReadBytes: Long = 2L * 1024 * 1024,
    private val maxWriteBytes: Long = 4L * 1024 * 1024
) {
    private val root = workspaceRoot.canonicalFile

    init { require(root.isDirectory) { "Workspace root must be a directory" } }

    fun list(relativePath: String = ""): List<WorkspaceEntry> {
        val directory = resolve(relativePath)
        require(directory.isDirectory) { "Path is not a directory" }
        return directory.listFiles()?.mapNotNull { file ->
            val canonical = runCatching { file.canonicalFile }.getOrNull() ?: return@mapNotNull null
            if (canonical != root && !canonical.path.startsWith(root.path + File.separator)) return@mapNotNull null
            WorkspaceEntry(
                file.name,
                root.toPath().relativize(file.toPath()).toString(),
                Files.isDirectory(file.toPath(), java.nio.file.LinkOption.NOFOLLOW_LINKS),
                if (file.isFile && !Files.isSymbolicLink(file.toPath())) file.length() else 0L
            )
        }?.sortedWith(compareBy<WorkspaceEntry> { !it.directory }.thenBy { it.name.lowercase() }).orEmpty()
    }

    fun readText(relativePath: String): String {
        val file = resolve(relativePath)
        require(file.isFile) { "Path is not a file" }
        if (file.length() > maxReadBytes) throw IOException("File exceeds read limit")
        return file.readText(Charsets.UTF_8)
    }

    fun writeText(relativePath: String, content: String) {
        require(content.toByteArray(Charsets.UTF_8).size <= maxWriteBytes) { "Content exceeds write limit" }
        val destination = resolve(relativePath)
        require(destination != root) { "Cannot overwrite workspace root" }
        destination.parentFile?.let { if (!it.exists() && !it.mkdirs()) throw IOException("Cannot create parent directory") }
        val temporary = File(destination.parentFile, destination.name + ".terje-tmp")
        try {
            temporary.writeText(content, Charsets.UTF_8)
            if (destination.exists() && !destination.delete()) throw IOException("Cannot replace destination")
            if (!temporary.renameTo(destination)) throw IOException("Cannot finalize file write")
        } finally {
            temporary.delete()
        }
    }

    fun delete(relativePath: String) {
        val target = resolve(relativePath)
        require(target != root) { "Cannot delete workspace root" }
        if (target.exists() && !target.deleteRecursively()) throw IOException("Unable to delete workspace entry")
    }

    private fun resolve(relativePath: String): File {
        require(!relativePath.startsWith("/") && !relativePath.split('/', '\\').contains("..")) {
            "Path must remain inside the workspace"
        }
        val resolved = File(root, relativePath).canonicalFile
        require(resolved == root || resolved.path.startsWith(root.path + File.separator)) {
            "Path escapes workspace root"
        }
        return resolved
    }
}
