package dev.terje.engine.process

import java.io.File
import java.time.Duration

data class CommandSpec(
    val executable: String,
    val arguments: List<String>,
    val workingDirectory: File,
    val environment: Map<String, String> = emptyMap(),
    val timeout: Duration = Duration.ofMinutes(10),
    val outputLimitBytes: Long = 4L * 1024 * 1024,
    val inheritHostEnvironment: Boolean = false
) {
    init {
        require(executable.isNotBlank())
        require(timeout.toMillis() > 0)
        require(outputLimitBytes > 0)
    }
}
