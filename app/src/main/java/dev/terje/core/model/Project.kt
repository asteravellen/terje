package dev.terje.core.model

import java.time.Instant

data class Project(
    val id: String,
    val name: String,
    val rootPath: String,
    val detectedStack: ProjectStack,
    val createdAt: Instant = Instant.now(),
    val lastOpenedAt: Instant? = null
)

enum class ProjectStack { ANDROID, GRADLE, NODE, PYTHON, RUST, GO, CMAKE, WEB_STATIC, UNKNOWN }
