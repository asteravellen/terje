package dev.terje.linux

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.attribute.FileTime

class SafeTarExtractor(
    private val maxEntries: Int = 250_000,
    private val maxExpandedBytes: Long = 4L * 1024 * 1024 * 1024
) {
    data class Report(val entries: Int, val expandedBytes: Long)

    fun extractGzip(archive: File, destination: File): Report {
        require(archive.isFile) { "Rootfs archive is missing" }
        if (!destination.exists() && !destination.mkdirs()) throw IOException("Cannot create rootfs staging directory")
        if (!destination.isDirectory || destination.list()?.isNotEmpty() == true) {
            throw IOException("Rootfs staging directory must be empty")
        }
        val root = destination.toPath().toAbsolutePath().normalize()
        val deferredLinks = mutableListOf<Pair<Path, String>>()
        val deferredHardLinks = mutableListOf<Pair<Path, String>>()
        val seenFiles = mutableSetOf<Path>()
        val seenEntries = mutableSetOf<Path>()
        var entries = 0
        var expanded = 0L

        GzipCompressorInputStream(archive.inputStream().buffered()).use { gzip ->
            TarArchiveInputStream(gzip).use { tar ->
                while (true) {
                    val entry = tar.nextEntry ?: break
                    entries++
                    if (entries > maxEntries) throw IOException("Rootfs entry limit exceeded")
                    val relative = safePath(entry.name)
                    if (relative.toString().isEmpty()) continue
                    if (!seenEntries.add(relative)) throw IOException("Duplicate rootfs path: ${entry.name}")
                    val output = root.resolve(relative).normalize()
                    if (!output.startsWith(root)) throw IOException("Tar entry escapes rootfs")

                    when {
                        entry.isDirectory -> Files.createDirectories(output)
                        entry.isSymbolicLink -> {
                            validateSymlinkTarget(relative, entry.linkName)
                            deferredLinks += output to entry.linkName
                        }
                        entry.isLink -> {
                            val target = safePath(entry.linkName)
                            deferredHardLinks += output to target.toString()
                        }
                        entry.isCharacterDevice || entry.isBlockDevice || entry.isFIFO -> {
                            if (relative.firstOrNull()?.toString() != "dev") {
                                throw IOException("Unsupported special rootfs entry: ${entry.name}")
                            }
                            Files.createDirectories(output.parent)
                        }
                        entry.isFile -> {
                            if (!seenFiles.add(relative)) throw IOException("Duplicate rootfs file: ${entry.name}")
                            Files.createDirectories(output.parent)
                            var entryBytes = 0L
                            BufferedOutputStream(FileOutputStream(output.toFile())).use { out ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    val count = tar.read(buffer)
                                    if (count < 0) break
                                    entryBytes += count
                                    expanded += count
                                    if (expanded > maxExpandedBytes || entryBytes > maxExpandedBytes) {
                                        throw IOException("Rootfs expanded-size limit exceeded")
                                    }
                                    out.write(buffer, 0, count)
                                }
                            }
                            applyMode(output, entry)
                        }
                        else -> throw IOException("Unsupported special tar entry: ${entry.name}")
                    }
                }
            }
        }

        deferredHardLinks.forEach { (link, targetName) ->
            val target = root.resolve(safePath(targetName)).normalize()
            if (!target.startsWith(root) || !Files.isRegularFile(target)) {
                throw IOException("Invalid rootfs hard link target")
            }
            Files.createDirectories(link.parent)
            Files.createLink(link, target)
        }

        deferredLinks.forEach { (link, targetName) ->
            Files.createDirectories(link.parent)
            Files.createSymbolicLink(link, Paths.get(targetName))
        }

        return Report(entries, expanded)
    }

    private fun safePath(raw: String): Path {
        var name = raw
        while (name.startsWith("./")) name = name.removePrefix("./")
        if (name.isEmpty() || name == ".") return Paths.get("")
        if (name.startsWith("/") || Regex("^[A-Za-z]:").containsMatchIn(name)) {
            throw IOException("Invalid tar entry path")
        }
        if (name.split('/').any { it == ".." }) throw IOException("Tar path traversal rejected")
        val path = Paths.get(name).normalize()
        if (path.isAbsolute || path.startsWith("..")) throw IOException("Tar path traversal rejected")
        return path
    }

    private fun validateSymlinkTarget(linkPath: Path, targetName: String) {
        if (targetName.isBlank()) throw IOException("Empty symbolic link target")
        val target = Paths.get(targetName)
        if (target.isAbsolute) return // Absolute links are interpreted inside the PRoot guest root.
        val resolved = (linkPath.parent ?: Paths.get("")).resolve(target).normalize()
        if (resolved.startsWith("..")) throw IOException("Symbolic link escapes guest root")
    }

    private fun applyMode(path: Path, entry: TarArchiveEntry) {
        val mode = entry.mode
        val file = path.toFile()
        file.setReadable((mode and 0b100100100) != 0, false)
        file.setWritable((mode and 0b010010010) != 0, false)
        file.setExecutable((mode and 0b001001001) != 0, false)
        if (entry.lastModifiedDate != null) {
            Files.setLastModifiedTime(path, FileTime.fromMillis(entry.lastModifiedDate.time))
        }
    }
}
