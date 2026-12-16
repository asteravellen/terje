package dev.terje.linux

import java.io.File

data class BindMount(
    val hostPath: File,
    val guestPath: String,
    val readOnly: Boolean = false
) {
    init {
        require(guestPath.startsWith("/") && !guestPath.contains(".."))
    }
}
