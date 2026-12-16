package dev.terje.storage

import android.content.Context
import java.io.File

class WorkspacePaths(context: Context) {
    val root = File(context.filesDir, "terje").apply { mkdirs() }
    val projects = File(root, "projects").apply { mkdirs() }
    val linuxRoot = File(root, "linux").apply { mkdirs() }
    val downloads = File(root, "downloads").apply { mkdirs() }
    val cache = File(root, "cache").apply { mkdirs() }
    val logs = File(root, "logs").apply { mkdirs() }
}
