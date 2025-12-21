package com.fof.engine.spec

/**
 * Lightweight semantic validation (not full JSON Schema).
 * Keep this strict and versioned, so the engine can fail closed.
 */
object SpecValidator {
    data class Error(val path: String, val message: String)

    fun validate(envelope: FeatureEnvelope): List<Error> {
        val errors = mutableListOf<Error>()
        if (envelope.specVersion <= 0) errors += Error("$.specVersion", "must be > 0")
        if (envelope.featureId.isBlank()) errors += Error("$.featureId", "must not be blank")
        if (!SpecCodec.verifyChecksum(envelope)) errors += Error("$.checksumSha256", "checksum mismatch")

        val routeIds = mutableSetOf<String>()
        val screenIds = envelope.payload.screens.map { it.id }.toSet()

        envelope.payload.routes.forEachIndexed { idx, r ->
            if (!routeIds.add(r.id)) errors += Error("$.payload.routes[$idx].id", "duplicate route id")
            if (r.id.isBlank()) errors += Error("$.payload.routes[$idx].id", "must not be blank")
            if (r.screenId !in screenIds) errors += Error("$.payload.routes[$idx].screenId", "unknown screenId '${r.screenId}'")
            if (!r.path.startsWith("/")) errors += Error("$.payload.routes[$idx].path", "must start with '/'")
        }

        envelope.payload.screens.forEachIndexed { idx, s ->
            if (s.id.isBlank()) errors += Error("$.payload.screens[$idx].id", "must not be blank")
            if (s.root.type.isBlank()) errors += Error("$.payload.screens[$idx].root.type", "root must have type")
        }

        return errors
    }
}
