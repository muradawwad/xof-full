package com.fof.engine.data

/**
 * Platform-provided (or app-provided) reader for bundled assets/resources.
 * Keep this tiny so you can swap in: assets, bundle, remote cache, etc.
 */
interface BytesStore {
    suspend fun read(path: String): ByteArray
}

class InMemoryBytesStore(private val map: Map<String, ByteArray>) : BytesStore {
    override suspend fun read(path: String): ByteArray = map[path]
        ?: error("BytesStore: missing path '$path'")
}
