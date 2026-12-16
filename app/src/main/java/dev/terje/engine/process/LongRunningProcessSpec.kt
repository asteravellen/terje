package dev.terje.engine.process

import java.io.File

data class LongRunningProcessSpec(
    val executable: String,
    val arguments: List<String>,
    val workingDirectory: File,
    val environment: Map<String, String> = emptyMap(),
    val outputLimitBytes: Long = 2L * 1024 * 1024
) {
    init {
        require(executable.isNotBlank())
        require(outputLimitBytes > 0)
    }
}
