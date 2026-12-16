package dev.terje.workspace.detect

import dev.terje.core.model.ProjectStack
import java.io.File

class ProjectDetector {
    fun detect(root: File): ProjectStack {
        if (!root.isDirectory) return ProjectStack.UNKNOWN
        val files = root.list()?.toSet().orEmpty()
        return when {
            File(root, "app/src/main/AndroidManifest.xml").isFile -> ProjectStack.ANDROID
            "settings.gradle" in files || "settings.gradle.kts" in files ||
                "gradlew" in files || "build.gradle" in files || "build.gradle.kts" in files -> ProjectStack.GRADLE
            "Cargo.toml" in files -> ProjectStack.RUST
            "go.mod" in files -> ProjectStack.GO
            "pyproject.toml" in files || "requirements.txt" in files || "Pipfile" in files -> ProjectStack.PYTHON
            "package.json" in files -> ProjectStack.NODE
            "CMakeLists.txt" in files -> ProjectStack.CMAKE
            "index.html" in files -> ProjectStack.WEB_STATIC
            else -> ProjectStack.UNKNOWN
        }
    }
}
