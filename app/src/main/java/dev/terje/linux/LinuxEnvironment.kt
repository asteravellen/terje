package dev.terje.linux

import dev.terje.core.model.EngineState
import java.io.File

interface LinuxEnvironment {
    fun state(): EngineState
    fun rootDirectory(): File
    fun shellExecutable(): File
    fun environmentVariables(): Map<String, String>
}
