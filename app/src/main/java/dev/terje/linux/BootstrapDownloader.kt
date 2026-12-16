package dev.terje.linux

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID
import java.util.concurrent.TimeUnit

class BootstrapDownloader(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.MINUTES)
        .callTimeout(10, TimeUnit.MINUTES)
        .build(),
    private val maximumBytes: Long = 2L * 1024 * 1024 * 1024
) {
    init {
        require(maximumBytes > 0) { "Maximum download size must be positive" }
    }

    fun download(manifest: BootstrapManifest, destination: File): File {
        val parent = destination.absoluteFile.parentFile
            ?: throw IOException("Bootstrap destination has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) {
            throw IOException("Cannot create bootstrap destination directory")
        }
        val staging = File(parent, "${destination.name}.${UUID.randomUUID()}.part")
        val request = Request.Builder().url(manifest.downloadUrl).get().build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Bootstrap server returned HTTP ${response.code}")
                }
                val expectedHost = java.net.URL(manifest.downloadUrl).host
                val finalUrl = response.request.url
                if (!finalUrl.isHttps || !finalUrl.host.equals(expectedHost, ignoreCase = true)) {
                    throw IOException("Bootstrap redirected to an unexpected or insecure host")
                }
                val body = response.body ?: throw IOException("Bootstrap response is empty")
                if (body.contentLength() > maximumBytes) {
                    throw IOException("Bootstrap archive exceeds size limit")
                }

                var written = 0L
                staging.outputStream().buffered().use { output ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            if (count == 0) continue
                            written += count
                            if (written > maximumBytes) {
                                throw IOException("Bootstrap archive exceeds size limit")
                            }
                            output.write(buffer, 0, count)
                        }
                    }
                }
            }

            if (!BootstrapVerifier.verifySha256(staging, manifest.sha256)) {
                throw IOException("Bootstrap SHA-256 verification failed")
            }

            try {
                Files.move(
                    staging.toPath(),
                    destination.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(
                    staging.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                )
            }
            return destination
        } catch (error: IOException) {
            staging.delete()
            throw error
        } catch (error: RuntimeException) {
            staging.delete()
            throw error
        }
    }
}
