package dev.terje.linux

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class BootstrapDownloader(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.MINUTES)
        .callTimeout(10, TimeUnit.MINUTES)
        .build(),
    private val maximumBytes: Long = 2L * 1024 * 1024 * 1024
) {
    fun download(manifest: BootstrapManifest, destination: File): File {
        require(destination.parentFile?.exists() == true || destination.parentFile?.mkdirs() == true)
        val request = Request.Builder().url(manifest.downloadUrl).get().build()
        val staging = File(destination.parentFile, destination.name + ".part")
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Bootstrap server returned HTTP ${response.code}")
                val expectedHost = java.net.URL(manifest.downloadUrl).host
                if (response.request.url.host != expectedHost) throw IOException("Bootstrap redirected to an unexpected host")
                val body = response.body ?: throw IOException("Bootstrap response is empty")
                if (body.contentLength() > maximumBytes) throw IOException("Bootstrap archive exceeds size limit")
                var written = 0L
                staging.outputStream().buffered().use { output ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            written += count
                            if (written > maximumBytes) throw IOException("Bootstrap archive exceeds size limit")
                            output.write(buffer, 0, count)
                        }
                    }
                }
            }
            if (!BootstrapVerifier.verifySha256(staging, manifest.sha256)) {
                throw IOException("Bootstrap SHA-256 verification failed")
            }
            if (destination.exists() && !destination.delete()) throw IOException("Cannot replace existing archive")
            if (!staging.renameTo(destination)) throw IOException("Cannot finalize downloaded bootstrap")
            return destination
        } catch (error: Throwable) {
            staging.delete()
            throw error
        }
    }
}
