package dev.terje.workspace.files

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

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
        require(directory.isDirectory && !Files.isSymbolicLink(directory.toPath())) { "Path is not a directory" }
        return directory.listFiles()?.mapNotNull { file ->
            val canonical = runCatching { file.canonicalFile }.getOrNull() ?: return@mapNotNull null
            if (canonical != root && !canonical.path.startsWith(root.path + File.separator)) return@mapNotNull null
            val isDirectory = Files.isDirectory(file.toPath(), java.nio.file.LinkOption.NOFOLLOW_LINKS)
            WorkspaceEntry(
                file.name,
                root.toPath().relativize(file.toPath()).toString().replace(File.separatorChar, '/'),
                isDirectory,
                if (file.isFile && !Files.isSymbolicLink(file.toPath())) file.length() else 0L
            )
        }?.sortedWith(compareBy<WorkspaceEntry> { !it.directory }.thenBy { it.name.lowercase() }).orEmpty()
    }

    fun readText(relativePath: String): String {
        val file = resolve(relativePath)
        require(file.isFile && !Files.isSymbolicLink(file.toPath())) { "Path is not a regular file" }
        if (file.length() > maxReadBytes) throw IOException("File exceeds read limit")
        return file.readText(Charsets.UTF_8)
    }

    fun writeText(relativePath: String, content: String) {
        require(content.toByteArray(Charsets.UTF_8).size <= maxWriteBytes) { "Content exceeds write limit" }
        val destination = resolve(relativePath)
        require(destination != root) { "Cannot overwrite workspace root" }
        require(!Files.isSymbolicLink(destination.toPath())) { "Cannot write through symbolic links" }
        destination.parentFile?.let {
            if (!it.exists() && !it.mkdirs()) throw IOException("Cannot create parent directory")
            require(isInsideRoot(it.canonicalFile)) { "Parent directory escapes workspace" }
        }
        val parent = destination.parentFile ?: throw IOException("Destination has no parent directory")
        val temporary = Files.createTempFile(parent.toPath(), ".terje-", ".tmp").toFile()
        try {
            temporary.writeText(content, Charsets.UTF_8)
            try {
                Files.move(temporary.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: java.nio.file.AtomicMoveNotSupportedException) {
                Files.move(temporary.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            temporary.delete()
        }
    }

    fun createFile(relativePath: String) {
        val target = resolve(relativePath)
        require(target != root) { "Cannot create a file at workspace root" }
        val parent = target.parentFile ?: throw IOException("Target has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Cannot create parent directory")
        require(isInsideRoot(parent.canonicalFile)) { "Parent directory escapes workspace" }
        if (!target.createNewFile()) throw IOException("An entry with this name already exists")
    }

    fun createDirectory(relativePath: String) {
        val target = resolve(relativePath)
        require(target != root) { "Cannot create a directory at workspace root" }
        val parent = target.parentFile ?: throw IOException("Target has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Cannot create parent directory")
        require(isInsideRoot(parent.canonicalFile)) { "Parent directory escapes workspace" }
        if (!target.mkdir()) throw IOException("Unable to create directory; it may already exist")
    }

    fun rename(relativePath: String, newName: String): String {
        require(newName.isNotBlank() && newName != "." && newName != ".." &&
            !newName.contains('/') && !newName.contains('\\') && !newName.contains('\u0000')) {
            "Enter a valid file or folder name"
        }
        val source = resolve(relativePath)
        require(source != root && source.exists()) { "Source entry does not exist" }
        require(!Files.isSymbolicLink(source.toPath())) { "Renaming symbolic links is not supported" }
        val destination = File(source.parentFile, newName)
        require(!destination.exists()) { "An entry with this name already exists" }
        if (!source.renameTo(destination)) throw IOException("Unable to rename entry")
        return root.toPath().relativize(destination.toPath()).toString().replace(File.separatorChar, '/')
    }

    fun delete(relativePath: String) {
        require(relativePath.isNotBlank() && !relativePath.startsWith("/") &&
            !relativePath.split('/', '\\').contains("..")) {
            "Path must remain inside the workspace"
        }
        // Preserve the final path component so a symlink is unlinked, never
        // canonicalized into (and recursively deleted as) its target.
        val lexical = root.toPath().resolve(relativePath).normalize()
        require(lexical.startsWith(root.toPath()) && lexical != root.toPath()) {
            "Cannot delete workspace root or escape the workspace"
        }
        val parentPath = lexical.parent ?: throw IOException("Invalid workspace entry")
        rejectSymlinkComponents(parentPath)
        val parent = parentPath.toFile().canonicalFile
        require(isInsideRoot(parent)) { "Parent directory escapes workspace" }
        val target = lexical.toFile()
        if (Files.isSymbolicLink(lexical)) {
            Files.deleteIfExists(lexical)
            return
        }
        val canonical = target.canonicalFile
        require(isInsideRoot(canonical)) { "Path escapes workspace root" }
        if (canonical.exists() && !canonical.deleteRecursively()) {
            throw IOException("Unable to delete workspace entry")
        }
    }

    private fun resolve(relativePath: String): File {
        require(!relativePath.startsWith("/") && !relativePath.split('/', '\\').contains("..")) {
            "Path must remain inside the workspace"
        }
        val lexical = root.toPath().resolve(relativePath).normalize()
        require(lexical.startsWith(root.toPath())) { "Path escapes workspace root" }
        rejectSymlinkComponents(lexical)
        val resolved = lexical.toFile().canonicalFile
        require(isInsideRoot(resolved)) { "Path escapes workspace root" }
        return resolved
    }

    private fun rejectSymlinkComponents(path: java.nio.file.Path) {
        val relative = root.toPath().relativize(path.normalize())
        var current = root.toPath()
        for (part in relative) {
            current = current.resolve(part)
            require(!Files.isSymbolicLink(current)) {
                "Symbolic links are not allowed in workspace paths"
            }
        }
    }

    private fun isInsideRoot(file: File) =
        file == root || file.path.startsWith(root.path + File.separator)
}
