package com.fof.engine.core

import com.fof.engine.spec.ScreenSpec
import kotlinx.serialization.json.JsonElement

data class EngineSnapshot(
    val routeId: String,
    val screen: ScreenSpec,
    val params: Map<String, JsonElement>,
    val state: Map<String, JsonElement>,
    val data: Map<String, JsonElement>
)
