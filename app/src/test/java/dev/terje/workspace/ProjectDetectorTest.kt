package dev.terje.workspace

import dev.terje.core.model.ProjectStack
import dev.terje.workspace.detect.ProjectDetector
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Files

class ProjectDetectorTest {
    @Test fun detectsNodeProject() {
        val root = Files.createTempDirectory("terje-node").toFile()
        try {
            root.resolve("package.json").writeText("{\"name\":\"sample\"}")
            assertEquals(ProjectStack.NODE, ProjectDetector().detect(root))
        } finally { root.deleteRecursively() }
    }

    @Test fun detectsRustProject() {
        val root = Files.createTempDirectory("terje-rust").toFile()
        try {
            root.resolve("Cargo.toml").writeText("[package]")
            assertEquals(ProjectStack.RUST, ProjectDetector().detect(root))
        } finally { root.deleteRecursively() }
    }
}
