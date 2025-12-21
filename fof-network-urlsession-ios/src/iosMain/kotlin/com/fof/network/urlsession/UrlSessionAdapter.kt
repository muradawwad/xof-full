package com.fof.network.urlsession

import com.fof.network.*
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.*
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * iOS-only adapter implementing `com.fof.network.HttpClient` using NSURLSession.
 */
class UrlSessionHttpClientAdapter(
    private val config: NetworkConfig,
    private val session: NSURLSession = NSURLSession.sharedSession,
) : com.fof.network.HttpClient {

    override suspend fun execute(request: HttpRequest): HttpResponse {
        try {
            requireAllowedHost(request.url, config)

            val nsUrl = NSURL(string = request.url) ?: throw NetworkError.InvalidUrl(request.url)
            val req = NSMutableURLRequest.requestWithURL(nsUrl)
            req.HTTPMethod = when (request.method) {
                HttpMethod.GET -> "GET"
                HttpMethod.POST -> "POST"
                HttpMethod.PUT -> "PUT"
                HttpMethod.DELETE -> "DELETE"
            }

            // headers
            val merged = config.defaultHeaders + request.headers
            merged.forEach { (k, v) -> req.setValue(v, forHTTPHeaderField = k) }

            request.body?.let { req.HTTPBody = it.toNSData() }

            val (data, response) = perform(req)
            val http = response as? NSHTTPURLResponse
            val status = http?.statusCode?.toInt() ?: 0

            val bytes = data?.toByteArray() ?: ByteArray(0)

            if (status !in 200..299) {
                val preview = bytes.decodeToString().take(512)
                throw NetworkError.HttpStatus(status, preview)
            }

            val headers = (http?.allHeaderFields as? Map<*, *>)
                ?.mapNotNull { (k, v) ->
                    val key = k?.toString() ?: return@mapNotNull null
                    val value = v?.toString() ?: return@mapNotNull null
                    key to value
                }
                ?.toMap()
                ?: emptyMap()

            return HttpResponse(statusCode = status, headers = headers, body = bytes)
        } catch (t: Throwable) {
            throw mapThrowable(t)
        }
    }

    private suspend fun perform(req: NSURLRequest): Pair<NSData?, NSURLResponse?> {
        return suspendCancellableCoroutine { cont ->
            val task = session.dataTaskWithRequest(req) { data, response, error ->
                if (error != null) {
                    cont.resumeWithException(error)
                } else {
                    cont.resume(data to response)
                }
            }
            cont.invokeOnCancellation { task.cancel() }
            task.resume()
        }
    }
}

object UrlSessionClientFactory {
    fun create(config: NetworkConfig): com.fof.network.HttpClient {
        return UrlSessionHttpClientAdapter(config)
    }
}

private fun ByteArray.toNSData(): NSData {
    return NSData.create(bytes = this, length = this.size.toULong())
}

private fun NSData.toByteArray(): ByteArray {
    val length = this.length.toInt()
    val byteArray = ByteArray(length)
    memScoped {
        val ptr = byteArray.refTo(0)
        this@toByteArray.getBytes(ptr, length.toULong())
    }
    return byteArray
}
