package dev.terje.linux

import java.io.File
import java.io.IOException

class BootstrapInstaller(
    private val downloader: BootstrapDownloader = BootstrapDownloader(),
    private val tarExtractor: SafeTarExtractor = SafeTarExtractor()
) {
    fun install(manifest: BootstrapManifest, archiveFile: File, destinationRoot: File): File {
        val deviceAbi = android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
        require(deviceAbi in manifest.supportedAbis) {
            "Bootstrap does not support device ABI: $deviceAbi"
        }
        require(manifest.archiveFormat == ArchiveFormat.TAR_GZIP) {
            "This installer currently supports gzip-compressed tar rootfs archives only"
        }
        val parent = destinationRoot.absoluteFile.parentFile
            ?: throw IOException("Invalid rootfs destination")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Cannot create rootfs parent")
        val staging = File(parent, destinationRoot.name + ".installing")
        val backup = File(parent, destinationRoot.name + ".previous")
        staging.deleteRecursively()
        backup.deleteRecursively()

        try {
            downloader.download(manifest, archiveFile)
            tarExtractor.extractGzip(archiveFile, staging)
            LinuxRootfsValidator.validate(staging)?.let { throw IOException(it) }

            if (destinationRoot.exists() && !destinationRoot.renameTo(backup)) {
                throw IOException("Cannot move existing rootfs to backup")
            }
            if (!staging.renameTo(destinationRoot)) {
                if (backup.exists()) backup.renameTo(destinationRoot)
                throw IOException("Cannot activate installed rootfs")
            }
            backup.deleteRecursively()
            return destinationRoot
        } catch (error: Throwable) {
            staging.deleteRecursively()
            if (!destinationRoot.exists() && backup.exists()) backup.renameTo(destinationRoot)
            throw error
        }
    }
}
