# fof-network-ktor Module Documentation

## Overview

The `fof-network-ktor` module provides a Ktor-based implementation of the `HttpClient` interface for the FoF engine. It supports Android, iOS, and Desktop platforms through Kotlin Multiplatform.

## Purpose

This module:
- Implements the HttpClient interface using Ktor
- Provides cross-platform HTTP client functionality
- Handles request/response conversion
- Implements security checks (URL allowlist)
- Provides error handling

## Key Components

### KtorHttpClient

**Location**: `src/commonMain/kotlin/com/fof/network/ktor/KtorHttpClient.kt`

Ktor-based implementation of HttpClient.

```kotlin
class KtorHttpClient(
    private val ktor: KtorClient
) : HttpClient {
    override suspend fun execute(
        request: HttpRequest, 
        config: NetworkConfig
    ): HttpResponse
}
```

#### Implementation Details

1. **Host Validation**: Checks URL against allowlist before request
2. **Method Mapping**: Maps HttpMethod enum to Ktor HttpMethod
3. **Header Merging**: Merges default headers with request headers
4. **Body Handling**: Sets request body if provided
5. **Response Conversion**: Converts Ktor response to HttpResponse
6. **Error Handling**: Throws NetworkException on HTTP errors

#### Process Flow

```kotlin
override suspend fun execute(request: HttpRequest, config: NetworkConfig): HttpResponse {
    // 1. Validate host
    requireAllowedHost(request.url, config)
    
    // 2. Build Ktor request
    val response: KtorResponse = ktor.request(request.url) {
        method = mapMethod(request.method)
        headers = mergeHeaders(config.defaultHeaders, request.headers)
        request.body?.let { setBody(it) }
    }
    
    // 3. Extract response data
    val bytes = response.body<ByteArray>()
    val headersMap = response.headers.entries().associate { ... }
    
    // 4. Check status code
    if (code !in 200..299) {
        throw NetworkException.HttpFailure(...)
    }
    
    // 5. Return response
    return HttpResponse(statusCode, headersMap, body)
}
```

### KtorHttpClientFactory

**Location**: `src/commonMain/kotlin/com/fof/network/ktor/KtorHttpClientFactory.kt`

Factory for creating KtorHttpClient instances.

```kotlin
object KtorHttpClientFactory {
    fun create(config: NetworkConfig): HttpClient
}
```

#### Methods

##### `fun create(config: NetworkConfig): HttpClient`

Creates a KtorHttpClient with appropriate configuration.

**Configuration**:
- Sets timeouts from NetworkConfig
- Configures logging if enabled
- Returns configured HttpClient

**Example**:
```kotlin
val httpClient = KtorHttpClientFactory.create(
    NetworkConfig(
        allowedHosts = setOf("api.example.com"),
        connectTimeoutMs = 10_000,
        readTimeoutMs = 15_000,
        enableLogging = true
    )
)
```

## Method Mapping

KtorHttpClient maps HttpMethod to Ktor's HttpMethod:

| HttpMethod | Ktor HttpMethod |
|------------|----------------|
| GET        | Get            |
| POST       | Post           |
| PUT        | Put            |
| DELETE     | Delete         |

## Error Handling

### HTTP Errors (4xx, 5xx)

When status code is not 2xx:
- Extracts error body preview (first 200 chars)
- Throws `NetworkException.HttpFailure`
- Includes status code, URL, and body preview

### Disallowed Host

Before making request:
- Extracts host from URL
- Checks against allowlist
- Throws `NetworkException.DisallowedHost` if not allowed

### Transport Errors

Network/transport errors (timeout, connection failed):
- Wrapped in `NetworkException.Transport`
- Original exception preserved as cause

## Usage Examples

### Basic Usage

```kotlin
val networkConfig = NetworkConfig(
    allowedHosts = setOf("api.example.com"),
    enableLogging = true
)

val httpClient = KtorHttpClientFactory.create(networkConfig)

val request = HttpRequest(
    method = HttpMethod.GET,
    url = "https://api.example.com/data"
)

val response = httpClient.execute(request, networkConfig)
val json = response.body.decodeToString()
```

### POST Request

```kotlin
val request = HttpRequest(
    method = HttpMethod.POST,
    url = "https://api.example.com/create",
    headers = mapOf("Content-Type" to "application/json"),
    body = jsonString.toByteArray()
)

val response = httpClient.execute(request, networkConfig)
```

### Using getBytes Extension

```kotlin
val bytes = httpClient.getBytes(
    url = "https://api.example.com/data",
    headers = mapOf("Authorization" to "Bearer token"),
    config = networkConfig
)
```

### Error Handling

```kotlin
try {
    val response = httpClient.execute(request, config)
    // Handle success
} catch (e: NetworkException.HttpFailure) {
    when (e.statusCode) {
        404 -> println("Not found: ${e.url}")
        500 -> println("Server error: ${e.url}")
        else -> println("HTTP ${e.statusCode}: ${e.url}")
    }
} catch (e: NetworkException.DisallowedHost) {
    println("Host not allowed: ${e.host}")
} catch (e: NetworkException.Transport) {
    println("Network error: ${e.message}")
}
```

## Integration with FeatureEngine

```kotlin
val networkConfig = NetworkConfig(
    allowedHosts = setOf("www.themealdb.com", "themealdb.com"),
    enableLogging = true
)

val httpClient = KtorHttpClientFactory.create(networkConfig)

val engine = FeatureEngine(
    bytesStore = bytesStore,
    analytics = ConsoleAnalyticsClient(),
    httpClient = httpClient,
    networkConfig = networkConfig
)
```

## Platform Support

- **Android**: Uses Ktor's Android engine
- **iOS**: Uses Ktor's Darwin engine
- **Desktop**: Uses Ktor's JVM engine

## Dependencies

- `fof-network-api`: HttpClient interface
- `io.ktor:ktor-client-core`: Ktor HTTP client
- Platform-specific Ktor engines (Android, Darwin, JVM)

## Configuration

### Timeouts

```kotlin
NetworkConfig(
    connectTimeoutMs = 10_000,  // 10 seconds
    readTimeoutMs = 15_000      // 15 seconds
)
```

### Logging

```kotlin
NetworkConfig(
    enableLogging = true  // Enables Ktor request/response logging
)
```

### Headers

```kotlin
NetworkConfig(
    defaultHeaders = mapOf(
        "User-Agent" to "FoF-Engine/1.0",
        "Accept" to "application/json"
    )
)
```

## Best Practices

1. **Use allowlist**: Always set `allowedHosts` in production
2. **Set timeouts**: Configure appropriate timeouts
3. **Handle errors**: Gracefully handle network exceptions
4. **Use HTTPS**: Always use HTTPS for production
5. **Enable logging**: Use logging for debugging, disable in production

## Testing

```kotlin
@Test
fun testGetRequest() = runTest {
    val httpClient = KtorHttpClientFactory.create(NetworkConfig())
    val request = HttpRequest(
        method = HttpMethod.GET,
        url = "https://httpbin.org/get"
    )
    val response = httpClient.execute(request, NetworkConfig())
    assertEquals(200, response.statusCode)
}

@Test
fun testDisallowedHost() = runTest {
    val config = NetworkConfig(allowedHosts = setOf("api.example.com"))
    val httpClient = KtorHttpClientFactory.create(config)
    val request = HttpRequest(
        method = HttpMethod.GET,
        url = "https://evil.com/data"
    )
    assertThrows<NetworkException.DisallowedHost> {
        httpClient.execute(request, config)
    }
}
```

## Performance Considerations

- **Connection Pooling**: Ktor manages connection pooling automatically
- **Caching**: No built-in caching (implement at application level)
- **Concurrent Requests**: Ktor handles concurrent requests efficiently

---

*Last updated: Based on FoF Engine v1.0*


