package com.fof.engine.spec

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class FeatureEnvelope(
    val specVersion: Int,
    val minEngineVersion: Int,
    val featureId: String,
    val checksumSha256: String,
    val signature: String? = null,
    val payload: FeatureSpec
)

@Serializable
data class FeatureSpec(
    val routes: List<RouteSpec>,
    val screens: List<ScreenSpec>
)

@Serializable
data class RouteSpec(
    val id: String,
    val screenId: String,
    val path: String,
    val deepLinks: List<String> = emptyList()
)

@Serializable
data class ScreenSpec(
    val id: String,
    val title: String? = null,
    val dataSources: List<DataSourceSpec> = emptyList(),
    val root: NodeSpec
)

@Serializable
data class DataSourceSpec(
    val id: String,
    val type: String = "asset",
    val path: String
)

@Serializable
data class AnalyticsSpec(
    val onImpression: String? = null,
    val onTap: String? = null,
    val props: Map<String, JsonElement> = emptyMap()
)

@Serializable
data class ActionSpec(
    val type: String,
    val params: Map<String, JsonElement> = emptyMap()
)

@Serializable
data class NodeSpec(
    val id: String? = null,
    val type: String,
    val props: Map<String, JsonElement> = emptyMap(),
    val children: List<NodeSpec> = emptyList(),
    val actions: Map<String, ActionSpec> = emptyMap(),
    val analytics: AnalyticsSpec? = null,
    val itemTemplate: NodeSpec? = null
)
