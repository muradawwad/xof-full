package com.fof.network.ktor

import com.fof.network.HttpClient
import com.fof.network.HttpMethod
import com.fof.network.HttpRequest
import com.fof.network.HttpResponse
import com.fof.network.NetworkConfig
import com.fof.network.NetworkException
import com.fof.network.getBytes
import com.fof.network.requireAllowedHost
import io.ktor.client.HttpClient as KtorClient
import io.ktor.client.call.body
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse as KtorResponse
import io.ktor.http.HttpMethod as KtorMethod

class KtorHttpClient(
    private val ktor: KtorClient
) : HttpClient {

    override suspend fun execute(request: HttpRequest, config: NetworkConfig): HttpResponse {
        requireAllowedHost(request.url, config)

        val response: KtorResponse = ktor.request(request.url) {
            method = when (request.method) {
                HttpMethod.GET -> KtorMethod.Get
                HttpMethod.POST -> KtorMethod.Post
                HttpMethod.PUT -> KtorMethod.Put
                HttpMethod.DELETE -> KtorMethod.Delete
            }

            val merged = config.defaultHeaders + request.headers
            merged.forEach { (k, v) -> headers.append(k, v) }

            request.body?.let { setBody(it) }
        }

        val bytes = response.body<ByteArray>()
        val headersMap = response.headers.entries().associate { it.key to it.value.joinToString(",") }

        val code = response.status.value
        if (code !in 200..299) {
            val preview = bytes.decodeToString().take(200).ifBlank { null }
            throw NetworkException.HttpFailure(statusCode = code, url = request.url, bodyPreview = preview)
        }

        return HttpResponse(
            statusCode = code,
            headers = headersMap,
            body = bytes
        )
    }
}
