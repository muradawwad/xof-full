package com.fof.network.urlsession

import com.fof.network.HttpClient

/**
 * Actual implementation lives in iosMain.
 * This class exists for consistent API usage.
 */
expect class UrlSessionHttpClient() : HttpClient {
    override suspend fun execute(request: com.fof.network.HttpRequest, config: com.fof.network.NetworkConfig): com.fof.network.HttpResponse
}
