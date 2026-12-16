package dev.terje.workspace.archive

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Paths
import java.util.zip.ZipInputStream

/** ZIP extraction with traversal, collision, and expanded-size guards. Use a private staging directory. */
class SafeZipExtractor(private val limits: ArchiveLimits = ArchiveLimits()) {
    data class ExtractionReport(val entries: Int, val expandedBytes: Long)

    fun extract(source: File, destination: File): ExtractionReport {
        require(source.isFile) { "Archive does not exist" }
        if (!destination.exists() && !destination.mkdirs()) throw IOException("Cannot create extraction directory")
        val root = destination.canonicalFile
        var entries = 0
        var expanded = 0L
        val seenEntries = mutableSetOf<String>()
        ZipInputStream(source.inputStream().buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                if (entries > limits.maxEntries) throw IOException("Archive entry limit exceeded")
                val name = entry.name
                val normalizedName = name.replace('\\', '/')
                val segments = normalizedName.split('/')
                val meaningfulSegments = if (normalizedName.endsWith('/')) segments.dropLast(1) else segments
                if (name.isBlank() || name.length > limits.maxPathLength ||
                    normalizedName.startsWith('/') ||
                    Regex("^[A-Za-z]:").containsMatchIn(normalizedName) ||
                    meaningfulSegments.isEmpty() ||
                    meaningfulSegments.any { it.isEmpty() || it == "." || it == ".." }) {
                    throw IOException("Unsafe archive path: $name")
                }
                val relative = Paths.get(normalizedName).normalize()
                if (relative.isAbsolute || relative.startsWith("..")) {
                    throw IOException("Archive path escapes extraction root")
                }
                val entryKey = relative.toString()
                if (!seenEntries.add(entryKey)) throw IOException("Duplicate archive entry: $name")

                val output = File(root, entryKey).canonicalFile
                if (output != root && !output.path.startsWith(root.path + File.separator)) {
                    throw IOException("Archive path escapes extraction root")
                }
                if (entry.isDirectory) {
                    if (output.exists() && !output.isDirectory) {
                        throw IOException("Archive directory collides with a file: $name")
                    }
                    if (!output.exists() && !output.mkdirs()) throw IOException("Cannot create directory")
                } else {
                    if (output.exists() && output.isDirectory) {
                        throw IOException("Archive file collides with a directory: $name")
                    }
                    output.parentFile?.let {
                        if (it.exists() && !it.isDirectory) throw IOException("Archive parent is not a directory")
                        if (!it.exists() && !it.mkdirs()) throw IOException("Cannot create parent")
                    }
                    var entryBytes = 0L
                    BufferedOutputStream(FileOutputStream(output)).use { out ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val count = zip.read(buffer)
                            if (count < 0) break
                            entryBytes += count
                            expanded += count
                            if (entryBytes > limits.maxEntryBytes || expanded > limits.maxExpandedBytes) {
                                throw IOException("Archive expanded-size limit exceeded")
                            }
                            out.write(buffer, 0, count)
                        }
                    }
                }
                zip.closeEntry()
            }
        }
        return ExtractionReport(entries, expanded)
    }
}
