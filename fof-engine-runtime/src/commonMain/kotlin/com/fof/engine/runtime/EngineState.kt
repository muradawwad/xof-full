package com.fof.engine.runtime

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive

class EngineState(initial: Map<String, JsonElement> = emptyMap()) {
    private val _state = MutableStateFlow(initial)
    val state: StateFlow<Map<String, JsonElement>> = _state

    fun set(key: String, value: JsonElement) {
        _state.value = _state.value.toMutableMap().also { it[key] = value }
    }

    fun get(key: String): JsonElement = _state.value[key] ?: JsonNull
}

data class BindingContext(
    val state: Map<String, JsonElement>,
    val params: Map<String, JsonElement>,
    val data: Map<String, JsonElement>,
    val item: JsonElement? = null,
    val config: Map<String, JsonElement> = emptyMap()
)
