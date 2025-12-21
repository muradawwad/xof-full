package com.fof.network.ktor

import com.fof.network.NetworkConfig
import io.ktor.client.*

/** Factory uses platform engines via expect/actual. */
object KtorHttpClientFactory {
    fun create(config: NetworkConfig = NetworkConfig()): KtorHttpClient {
        val ktor = createPlatformKtorClient(config)
        return KtorHttpClient(ktor)
    }
}

internal expect fun createPlatformKtorClient(config: NetworkConfig): HttpClient
