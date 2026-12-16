package dev.terje.linux

data class BootstrapManifest(
    val id: String,
    val version: String,
    val downloadUrl: String,
    val sha256: String,
    val archiveFormat: ArchiveFormat,
    val supportedAbis: Set<String>
) {
    init {
        require(downloadUrl.startsWith("https://")) { "Bootstrap downloads must use HTTPS" }
        require(sha256.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Pinned SHA-256 is required" }
        require(supportedAbis.isNotEmpty())
    }
}

enum class ArchiveFormat { TAR_GZIP, TAR_ZSTD, ZIP }
