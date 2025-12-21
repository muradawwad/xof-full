package com.fof.engine.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

interface DataSource {
    suspend fun load(path: String): JsonElement
}

/**
 * Loads JSON from a BytesStore path (bundled resources, assets, etc).
 */
class AssetJsonDataSource(
    private val store: BytesStore,
    private val json: Json = Json { ignoreUnknownKeys = true; isLenient = true }
) : DataSource {
    override suspend fun load(path: String): JsonElement {
        val bytes = store.read(path)
        return json.parseToJsonElement(bytes.decodeToString())
    }
}
