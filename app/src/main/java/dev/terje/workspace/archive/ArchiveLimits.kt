package dev.terje.workspace.archive

data class ArchiveLimits(
    val maxEntries: Int = 20_000,
    val maxExpandedBytes: Long = 2L * 1024 * 1024 * 1024,
    val maxEntryBytes: Long = 512L * 1024 * 1024,
    val maxPathLength: Int = 1_024
)
