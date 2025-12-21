package com.fof.engine.analytics

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

interface AnalyticsClient {
    fun track(name: String, props: Map<String, JsonElement> = emptyMap())
}

class ConsoleAnalyticsClient(private val prefix: String = "FOF") : AnalyticsClient {
    override fun track(name: String, props: Map<String, JsonElement>) {
        val propsStr = props.entries.joinToString(", ") { "${it.key}=${it.value}" }
        println("[$prefix] event=$name props={$propsStr}")
    }
}

@Serializable
data class AnalyticsEvent(val name: String, val props: Map<String, JsonElement> = emptyMap())

fun propsOf(vararg pairs: Pair<String, String>): Map<String, JsonElement> =
    pairs.associate { it.first to JsonPrimitive(it.second) }
