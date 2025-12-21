package com.fof.engine.runtime

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class EngineAction(
    val type: String,
    val params: Map<String, JsonElement> = emptyMap()
)

interface ActionHandler {
    suspend fun handle(action: EngineAction)
}
