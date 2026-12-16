package dev.terje.preview

import java.net.InetSocketAddress
import java.net.Socket

object PortProbe {
    fun isAcceptingConnections(endpoint: PreviewEndpoint, timeoutMillis: Int = 500): Boolean {
        return runCatching {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(endpoint.host, endpoint.port), timeoutMillis)
                true
            }
        }.getOrDefault(false)
    }
}
