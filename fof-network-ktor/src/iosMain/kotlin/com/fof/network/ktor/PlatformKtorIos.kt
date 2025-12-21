package com.fof.network.ktor

import com.fof.network.NetworkConfig
import io.ktor.client.*
import io.ktor.client.engine.darwin.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.logging.*

internal actual fun platformKtorClient(config: NetworkConfig): HttpClient {
    return HttpClient(Darwin) {
        install(HttpTimeout) {
            connectTimeoutMillis = config.connectTimeoutMs
            requestTimeoutMillis = config.requestTimeoutMs
        }
        if (config.enableLogging) {
            install(Logging) {
                level = LogLevel.INFO
            }
        }
    }
}
