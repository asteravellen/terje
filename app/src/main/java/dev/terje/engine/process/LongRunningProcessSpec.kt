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
        require(executable.isNotBlank() && !executable.contains('\u0000')) {
            "Executable must be a non-empty argument"
        }
        require(arguments.none { it.contains('\u0000') }) { "Arguments cannot contain NUL bytes" }
        require(outputLimitBytes in 1..(32L * 1024 * 1024)) {
            "Output limit must be between 1 byte and 32 MiB"
        }
        require(environment.all { (key, value) ->
            key.isNotBlank() && !key.contains('=') && !key.contains('\u0000') &&
                !value.contains('\u0000')
        }) { "Invalid process environment variable" }
    }
}
