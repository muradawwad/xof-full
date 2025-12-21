package com.fof.engine.spec

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

object SpecCodec {
    val json = Json {
        ignoreUnknownKeys = false
        isLenient = true
        explicitNulls = false
        encodeDefaults = true
    }

    fun decodeEnvelope(text: String): FeatureEnvelope = json.decodeFromString(text)

    fun encodeCanonicalPayload(payload: FeatureSpec): String = json.encodeToString(payload)

    fun sha256Hex(text: String): String = Sha256.hex(text.encodeToByteArray())

    fun verifyChecksum(envelope: FeatureEnvelope): Boolean {
        val canonical = encodeCanonicalPayload(envelope.payload)
        val expected = envelope.checksumSha256.lowercase()
        val actual = sha256Hex(canonical).lowercase()
        return expected == actual
    }
}
