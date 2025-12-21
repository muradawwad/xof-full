package com.fof.network.ktor

import com.fof.network.NetworkConfig
import io.ktor.client.*
import io.ktor.client.engine.darwin.*

internal actual fun createPlatformKtorClient(config: NetworkConfig): HttpClient {
    return HttpClient(Darwin) {
        engine {
            configureRequest {
                setTimeoutInterval(config.readTimeoutMs / 1000.0)
            }
        }
    }
}
