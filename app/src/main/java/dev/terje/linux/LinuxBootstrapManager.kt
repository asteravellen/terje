package dev.terje.linux

import android.content.Context
import dev.terje.storage.WorkspacePaths
import java.io.File

class LinuxBootstrapManager(
    context: Context,
    private val catalog: BootstrapCatalog = BootstrapCatalog(),
    private val installer: BootstrapInstaller = BootstrapInstaller()
) {
    private val paths = WorkspacePaths(context.applicationContext)

    fun installAlpineArm64(): File {
        val manifest = catalog.alpineArm64()
        val archive = File(paths.downloads, "alpine-minirootfs-${manifest.version}-aarch64.tar.gz")
        val destination = File(paths.linuxRoot, "rootfs")
        return installer.install(manifest, archive, destination)
    }

    fun installedRootfs(): File = File(paths.linuxRoot, "rootfs")
}
