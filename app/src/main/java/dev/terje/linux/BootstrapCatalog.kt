package dev.terje.linux

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Version-pinned Alpine ARM64 bootstrap metadata. The checksum is fetched over
 * TLS from the same official Alpine release directory, then the archive is
 * independently hashed before extraction.
 */
class BootstrapCatalog(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()
) {
    fun alpineArm64(): BootstrapManifest {
        val version = "3.25.1"
        val archiveUrl = "https://dl-cdn.alpinelinux.org/alpine/v3.25/releases/aarch64/alpine-minirootfs-$version-aarch64.tar.gz"
        val checksumUrl = "$archiveUrl.sha256"
        val request = Request.Builder().url(checksumUrl).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Alpine checksum endpoint returned HTTP ${response.code}")
            if (response.request.url.host != "dl-cdn.alpinelinux.org") {
                throw IOException("Unexpected Alpine checksum host")
            }
            val text = response.body?.string().orEmpty().trim()
            val checksum = text.split(Regex("\\s+")).firstOrNull().orEmpty()
            if (!checksum.matches(Regex("^[a-fA-F0-9]{64}$"))) {
                throw IOException("Alpine checksum response is malformed")
            }
            return BootstrapManifest(
                id = "alpine-aarch64",
                version = version,
                downloadUrl = archiveUrl,
                sha256 = checksum.lowercase(),
                archiveFormat = ArchiveFormat.TAR_GZIP,
                supportedAbis = setOf("arm64-v8a")
            )
        }
    }
}
