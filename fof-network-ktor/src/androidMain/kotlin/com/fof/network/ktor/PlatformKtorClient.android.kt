package com.fof.network.ktor

import com.fof.network.NetworkConfig
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*

internal actual fun createPlatformKtorClient(config: NetworkConfig): HttpClient {
    return HttpClient(OkHttp) {
        engine {
            config {
                // OkHttp timeouts are configured in seconds; keep it simple.
                callTimeout(java.time.Duration.ofMillis(config.readTimeoutMs))
                connectTimeout(java.time.Duration.ofMillis(config.connectTimeoutMs))
                readTimeout(java.time.Duration.ofMillis(config.readTimeoutMs))
            }
        }
    }
}
