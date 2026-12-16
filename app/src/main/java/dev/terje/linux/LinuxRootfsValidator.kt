package dev.terje.linux

import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Validates the minimum guest contract TERJE relies on before exposing Linux as Ready.
 * Symlinks are resolved using Linux guest-root semantics: an absolute link such as
 * /bin/busybox points inside the rootfs, never at the Android host's /bin directory.
 */
object LinuxRootfsValidator {
    private val requiredDirectories = listOf("etc", "usr", "bin", "sbin")
    private val requiredExecutables = listOf("bin/sh", "usr/bin/env", "sbin/apk")

    fun validate(root: File): String? {
        if (!root.isDirectory) return "Linux root filesystem directory is missing"
        val canonicalRoot = runCatching { root.canonicalFile.toPath().normalize() }.getOrNull()
            ?: return "Linux root filesystem path cannot be resolved"

        for (name in requiredDirectories) {
            val resolved = resolveGuestPath(canonicalRoot, Paths.get(name))
                ?: return "Linux root filesystem is incomplete: missing $name"
            if (!Files.isDirectory(resolved)) {
                return "Linux root filesystem entry is not a directory: $name"
            }
        }

        for (name in requiredExecutables) {
            val resolved = resolveGuestPath(canonicalRoot, Paths.get(name))
                ?: return "Linux root filesystem is incomplete: $name is missing or not executable"
            if (!Files.isRegularFile(resolved, LinkOption.NOFOLLOW_LINKS) || !Files.isExecutable(resolved)) {
                return "Linux root filesystem is incomplete: $name is missing or not executable"
            }
        }
        return null
    }

    private fun resolveGuestPath(root: Path, relative: Path): Path? {
        if (relative.isAbsolute || relative.any { it.toString() == ".." }) return null
        var pending = relative.map { it.toString() }
        var current = root
        var linksFollowed = 0
        var index = 0

        while (index < pending.size) {
            val part = pending[index]
            when (part) {
                "", "." -> Unit
                ".." -> {
                    current = current.parent ?: return null
                    if (!current.startsWith(root)) return null
                }
                else -> {
                    val candidate = current.resolve(part).normalize()
                    if (!candidate.startsWith(root)) return null
                    if (Files.isSymbolicLink(candidate)) {
                        linksFollowed++
                        if (linksFollowed > 40) return null
                        val target = Files.readSymbolicLink(candidate)
                        val targetPath = if (target.isAbsolute) {
                            root.resolve(target.toString().removePrefix("/"))
                        } else {
                            candidate.parent.resolve(target)
                        }.normalize()
                        if (!targetPath.startsWith(root)) return null
                        val remaining = pending.drop(index + 1)
                        val resolvedParts = root.relativize(targetPath).map { it.toString() }
                        pending = resolvedParts + remaining
                        current = root
                        index = 0
                        continue
                    }
                    current = candidate
                }
            }
            index++
        }
        return current.takeIf { it.startsWith(root) && Files.exists(it, LinkOption.NOFOLLOW_LINKS) }
    }
}
