# fof-engine-data Module Documentation

## Overview

The `fof-engine-data` module provides data source loading functionality and defines the BytesStore interface for platform-specific asset reading.

## Purpose

This module:
- Defines the BytesStore interface for reading bundled assets
- Provides AssetJsonDataSource for loading JSON from assets
- Handles data source loading logic
- Abstracts platform-specific asset access

## Key Components

### BytesStore Interface

**Location**: `src/commonMain/kotlin/com/fof/engine/data/BytesStore.kt`

Platform-agnostic interface for reading binary data (assets, resources, etc.).

```kotlin
interface BytesStore {
    suspend fun read(path: String): ByteArray
}
```

#### Methods

##### `suspend fun read(path: String): ByteArray`

Reads binary data from a path.

**Parameters**:
- `path`: Path to the resource (e.g., `"fof/feature/envelope.json"`)

**Returns**: ByteArray containing the file contents

**Throws**: Error if path doesn't exist

**Platform Implementations**:
- **Android**: `AndroidAssetsBytesStore` - reads from `assets/` folder
- **iOS**: `IosBundleBytesStore` - reads from app bundle resources

### InMemoryBytesStore

**Location**: `src/commonMain/kotlin/com/fof/engine/data/BytesStore.kt`

In-memory implementation for testing.

```kotlin
class InMemoryBytesStore(private val map: Map<String, ByteArray>) : BytesStore {
    override suspend fun read(path: String): ByteArray = 
        map[path] ?: error("BytesStore: missing path '$path'")
}
```

**Usage**:
```kotlin
val store = InMemoryBytesStore(mapOf(
    "feature.json" to jsonString.toByteArray()
))
```

### DataSource Interface

**Location**: `src/commonMain/kotlin/com/fof/engine/data/DataSources.kt`

Interface for loading data from various sources.

```kotlin
interface DataSource {
    suspend fun load(path: String): JsonElement
}
```

### AssetJsonDataSource

**Location**: `src/commonMain/kotlin/com/fof/engine/data/DataSources.kt`

Loads JSON data from a BytesStore (bundled assets).

```kotlin
class AssetJsonDataSource(
    private val store: BytesStore,
    private val json: Json = Json { 
        ignoreUnknownKeys = true
        isLenient = true 
    }
) : DataSource {
    override suspend fun load(path: String): JsonElement {
        val bytes = store.read(path)
        return json.parseToJsonElement(bytes.decodeToString())
    }
}
```

#### Configuration

The JSON parser is configured with:
- `ignoreUnknownKeys = true`: Ignores unknown JSON keys
- `isLenient = true`: Allows lenient JSON parsing

## Platform Implementations

### Android Implementation

**Location**: `composeApp/src/androidMain/kotlin/com/fof/demoapp/AndroidAssetsBytesStore.kt`

```kotlin
class AndroidAssetsBytesStore(private val context: Context) : BytesStore {
    override suspend fun read(path: String): ByteArray {
        return context.assets.open(path).readBytes()
    }
}
```

**Usage**:
```kotlin
val bytesStore = AndroidAssetsBytesStore(context)
val envelope = bytesStore.read("fof/feature/envelope.json")
```

### iOS Implementation

**Location**: `composeApp/src/iosMain/kotlin/com/fof/demoapp/IosBundleBytesStore.kt`

```kotlin
class IosBundleBytesStore : BytesStore {
    override suspend fun read(path: String): ByteArray {
        // iOS-specific implementation using NSBundle
        // Reads from app bundle resources
    }
}
```

## Data Source Types

The engine supports two data source types:

### 1. Asset Data Sources

**Type**: `"asset"`

Loads JSON from bundled assets using BytesStore.

**Example**:
```json
{
  "id": "meals",
  "type": "asset",
  "path": "fof/data/meals.json"
}
```

**Process**:
1. Reads file from BytesStore at specified path
2. Parses JSON
3. Stores result in dataStore

### 2. HTTP Data Sources

**Type**: `"http.getJson"`

Fetches JSON from HTTP endpoint.

**Example**:
```json
{
  "id": "search",
  "type": "http.getJson",
  "path": "https://api.example.com/search?s=${state.search}"
}
```

**Process**:
1. Resolves path bindings (e.g., `${state.search}`)
2. Makes HTTP GET request
3. Parses JSON response
4. Stores result in dataStore

## Usage Examples

### Creating BytesStore

```kotlin
// Android
val bytesStore = AndroidAssetsBytesStore(context)

// iOS
val bytesStore = IosBundleBytesStore()

// Testing
val bytesStore = InMemoryBytesStore(mapOf(
    "test.json" to """{"key": "value"}""".toByteArray()
))
```

### Loading JSON Data

```kotlin
val assetSource = AssetJsonDataSource(bytesStore)
val json = assetSource.load("fof/data/meals.json")
// Returns: JsonElement (JsonObject, JsonArray, etc.)
```

### Using in FeatureEngine

```kotlin
val engine = FeatureEngine(
    bytesStore = AndroidAssetsBytesStore(context),
    analytics = analytics,
    httpClient = httpClient,
    networkConfig = networkConfig
)

// Engine uses bytesStore internally to load envelope
engine.boot("fof/feature/envelope.json", "home")
```

## Data Source Loading Flow

1. **Screen Entered**: When a route is entered, engine loads all data sources for that screen
2. **Binding Resolution**: Paths are resolved using BindingContext (e.g., `${state.search}`)
3. **Data Loading**: 
   - Asset sources: Loaded via AssetJsonDataSource
   - HTTP sources: Loaded via HttpClient
4. **Storage**: Results stored in `dataStore` map with data source ID as key
5. **UI Update**: Snapshot published with updated data

## Error Handling

- **Missing Asset**: BytesStore throws error if path doesn't exist
- **Invalid JSON**: AssetJsonDataSource throws parsing error
- **Network Error**: HTTP sources throw NetworkException
- **Missing HttpClient**: Error if HTTP source used without httpClient

## Best Practices

1. **Use asset sources** for static/bundled data
2. **Use HTTP sources** for dynamic/live data
3. **Handle errors** gracefully in UI
4. **Cache data** if needed (not handled by engine)
5. **Validate JSON structure** before using in UI

## Testing

```kotlin
@Test
fun testAssetJsonDataSource() {
    val store = InMemoryBytesStore(mapOf(
        "data.json" to """{"key": "value"}""".toByteArray()
    ))
    val source = AssetJsonDataSource(store)
    val json = source.load("data.json")
    assertTrue(json is JsonObject)
}

@Test
fun testBytesStoreError() {
    val store = InMemoryBytesStore(emptyMap())
    assertThrows<Exception> {
        store.read("missing.json")
    }
}
```

## Dependencies

- `kotlinx.serialization`: JSON parsing
- No other FoF modules

---

*Last updated: Based on FoF Engine v1.0*


