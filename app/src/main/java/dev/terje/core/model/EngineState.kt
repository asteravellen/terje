package dev.terje.core.model

sealed interface EngineState {
    data object Missing : EngineState
    data object Installing : EngineState
    data class Ready(val rootPath: String, val architecture: String) : EngineState
    data class Failed(val reason: String) : EngineState
}
