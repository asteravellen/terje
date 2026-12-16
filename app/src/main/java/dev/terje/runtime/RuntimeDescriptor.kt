package dev.terje.runtime

data class RuntimeDescriptor(
    val id: String,
    val displayName: String,
    val executable: String,
    val packages: List<String>,
    val versionArguments: List<String> = listOf("--version"),
    val supported: Boolean = true
)

data class RuntimeStatus(val runtime: RuntimeDescriptor, val installed: Boolean, val versionOutput: String? = null)
