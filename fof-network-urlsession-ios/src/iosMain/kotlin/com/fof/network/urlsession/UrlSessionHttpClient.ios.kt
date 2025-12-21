package com.fof.network.urlsession

import com.fof.network.*
import kotlinx.cinterop.*
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual class UrlSessionHttpClient actual constructor() : HttpClient {

    override suspend fun execute(request: HttpRequest, config: NetworkConfig): HttpResponse {
        requireAllowedHost(request.url, config)

        if (request.method != HttpMethod.GET) {
            throw NetworkException.Transport("UrlSessionHttpClient demo supports only GET")
        }

        val nsUrl = NSURL(string = request.url) ?: throw NetworkException.Transport("Invalid URL: ${request.url}")
        val nsReq = NSMutableURLRequest.requestWithURL(nsUrl)
        nsReq.setHTTPMethod("GET")

        val merged = config.defaultHeaders + request.headers
        merged.forEach { (k, v) -> nsReq.setValue(v, forHTTPHeaderField = k) }

        return suspendCancellableCoroutine { cont ->
            val task = NSURLSession.sharedSession.dataTaskWithRequest(nsReq) { data, response, error ->
                if (error != null) {
                    cont.resumeWithException(NetworkException.Transport("Network error", error.asThrowable()))
                    return@dataTaskWithRequest
                }

                val httpResp = response as? NSHTTPURLResponse
                val code = httpResp?.statusCode?.toInt() ?: 0
                val bytes = (data ?: NSData()).toByteArray()

                if (code !in 200..299) {
                    val preview = bytes.decodeToString().take(200).ifBlank { null }
                    cont.resumeWithException(NetworkException.HttpFailure(code, request.url, preview))
                    return@dataTaskWithRequest
                }

                cont.resume(HttpResponse(code, headers = emptyMap(), body = bytes))
            }
            task.resume()
            cont.invokeOnCancellation { task.cancel() }
        }
    }
}

private fun NSError.asThrowable(): Throwable = Throwable(localizedDescription)

private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    if (size <= 0) return ByteArray(0)

    val out = ByteArray(size)
    out.usePinned { pinned ->
        memcpy(pinned.addressOf(0), bytes, length)
    }
    return out
}
