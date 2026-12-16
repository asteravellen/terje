package dev.terje.linux

import java.io.File
import java.nio.file.Files

/**
 * Validates the minimum guest contract TERJE relies on before exposing Linux as Ready.
 * Existence of a few top-level directories is not enough: the shell, env launcher,
 * and Alpine package manager must all resolve to executable files inside the rootfs.
 */
object LinuxRootfsValidator {
    private val requiredDirectories = listOf("etc", "usr", "bin", "sbin")
    private val requiredExecutables = listOf("bin/sh", "usr/bin/env", "sbin/apk")

    fun validate(root: File): String? {
        if (!root.isDirectory) return "Linux root filesystem directory is missing"
        val canonicalRoot = runCatching { root.canonicalFile }.getOrNull()
            ?: return "Linux root filesystem path cannot be resolved"

        for (name in requiredDirectories) {
            val path = File(root, name)
            if (!Files.exists(path.toPath())) return "Linux root filesystem is incomplete: missing $name"
            val resolved = runCatching { path.canonicalFile }.getOrNull()
                ?: return "Linux root filesystem path cannot be resolved: $name"
            if (!resolved.toPath().startsWith(canonicalRoot.toPath())) {
                return "Linux root filesystem path escapes its root: $name"
            }
        }

        for (name in requiredExecutables) {
            val executable = File(root, name)
            if (!Files.isRegularFile(executable.toPath()) || !Files.isExecutable(executable.toPath())) {
                return "Linux root filesystem is incomplete: $name is missing or not executable"
            }
            val resolved = runCatching { executable.canonicalFile }.getOrNull()
                ?: return "Linux executable cannot be resolved: $name"
            if (!resolved.toPath().startsWith(canonicalRoot.toPath())) {
                return "Linux executable escapes its root filesystem: $name"
            }
        }
        return null
    }
}
