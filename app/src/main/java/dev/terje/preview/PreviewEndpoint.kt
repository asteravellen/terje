package dev.terje.preview

import java.net.InetAddress

data class PreviewEndpoint(val port: Int, val host: String = "127.0.0.1") {
    init {
        require(port in 1..65535)
        require(host == "127.0.0.1" || host == "localhost" || host == "::1") {
            "Preview endpoints must remain loopback-only by default"
        }
    }

    val url: String get() = "http://$host:$port"
}
