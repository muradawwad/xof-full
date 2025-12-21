package com.fof.network.retrofit

import com.fof.network.*
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.Url

internal interface RawGetService {
    @GET
    suspend fun get(@Url url: String, @HeaderMap headers: Map<String, String>): Response<ResponseBody>
}

/** Android-only adapter that lets the engine use Retrofit/OkHttp as the HTTP stack. */
class RetrofitHttpClient(
    private val service: RawGetService
) : HttpClient {

    override suspend fun execute(request: HttpRequest, config: NetworkConfig): HttpResponse {
        requireAllowedHost(request.url, config)
        if (request.method != HttpMethod.GET) {
            throw NetworkException.Transport("RetrofitHttpClient demo supports only GET")
        }

        val mergedHeaders = config.defaultHeaders + request.headers
        return try {
            val resp = service.get(request.url, mergedHeaders)
            val code = resp.code()
            val bodyBytes = resp.body()?.bytes() ?: resp.errorBody()?.bytes() ?: ByteArray(0)

            if (!resp.isSuccessful) {
                val preview = bodyBytes.decodeToString().take(200).ifBlank { null }
                throw NetworkException.HttpFailure(code, request.url, preview)
            }

            val headers = resp.headers().toMultimap().mapValues { (_, v) -> v.joinToString(",") }
            HttpResponse(statusCode = code, headers = headers, body = bodyBytes)
        } catch (t: NetworkException) {
            throw t
        } catch (t: Throwable) {
            throw NetworkException.Transport("Network error", t)
        }
    }
}

object RetrofitHttpClientFactory {
    fun create(config: NetworkConfig = NetworkConfig()): RetrofitHttpClient {
        val ok = OkHttpClient.Builder()
            .connectTimeout(java.time.Duration.ofMillis(config.connectTimeoutMs))
            .readTimeout(java.time.Duration.ofMillis(config.readTimeoutMs))
            .callTimeout(java.time.Duration.ofMillis(config.readTimeoutMs))
            .build()

        val retrofit = Retrofit.Builder()
            // Base URL is required but overridden by @Url.
            .baseUrl("https://localhost/")
            .client(ok)
            .build()

        return RetrofitHttpClient(retrofit.create(RawGetService::class.java))
    }
}
