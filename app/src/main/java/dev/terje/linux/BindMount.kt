package dev.terje.linux

import java.io.File

data class BindMount(
    val hostPath: File,
    val guestPath: String
) {
    init {
        require(guestPath.startsWith("/") && !guestPath.split('/').contains(".."))
    }
}
