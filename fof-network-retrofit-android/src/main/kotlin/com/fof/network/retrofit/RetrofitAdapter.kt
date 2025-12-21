package com.fof.network.retrofit

import com.fof.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

/**
 * Android-only adapter using Retrofit (OkHttp underneath).
 */
class RetrofitHttpClientAdapter(
    private val config: NetworkConfig,
    private val service: RawService,
) : com.fof.network.HttpClient {

    override suspend fun execute(request: HttpRequest): HttpResponse {
        try {
            requireAllowedHost(request.url, config)
            if (request.method != HttpMethod.GET) {
                // Keep it simple for now.
                throw IllegalArgumentException("Retrofit adapter currently supports GET only")
            }

            val mergedHeaders = config.defaultHeaders + request.headers
            val resp: Response<ResponseBody> = withContext(Dispatchers.IO) {
                service.get(request.url, mergedHeaders)
            }

            val code = resp.code()
            val bodyBytes = resp.body()?.bytes() ?: ByteArray(0)

            if (code !in 200..299) {
                val preview = bodyBytes.decodeToString().take(512)
                throw NetworkError.HttpStatus(code, preview)
            }

            val headers = resp.headers().names().associateWith { name -> resp.headers()[name].orEmpty() }
            return HttpResponse(statusCode = code, headers = headers, body = bodyBytes)
        } catch (t: Throwable) {
            throw mapThrowable(t)
        }
    }

    interface RawService {
        @GET
        suspend fun get(
            @Url url: String,
            @HeaderMap headers: Map<String, String>,
        ): Response<ResponseBody>
    }
}

object RetrofitClientFactory {
    fun create(config: NetworkConfig): com.fof.network.HttpClient {
        val ok = OkHttpClient.Builder()
            .connectTimeout(config.connectTimeoutMs, TimeUnit.MILLISECONDS)
            .readTimeout(config.requestTimeoutMs, TimeUnit.MILLISECONDS)
            .callTimeout(config.requestTimeoutMs, TimeUnit.MILLISECONDS)
            .apply {
                if (config.enableLogging) {
                    addInterceptor(okhttp3.logging.HttpLoggingInterceptor().apply {
                        level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC
                    })
                }
            }
            .build()

        // Retrofit requires a baseUrl; we won't use it because we pass @Url dynamically.
        val retrofit = Retrofit.Builder()
            .baseUrl("https://example.com/")
            .client(ok)
            .build()

        val service = retrofit.create(RetrofitHttpClientAdapter.RawService::class.java)
        return RetrofitHttpClientAdapter(config, service)
    }
}
