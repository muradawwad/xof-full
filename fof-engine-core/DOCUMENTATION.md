# fof-engine-core Module Documentation

## Overview

The `fof-engine-core` module is the central orchestrator of the Feature on Feature (FoF) engine. It coordinates all other engine modules (spec, runtime, navigation, analytics, data) to load, validate, and execute feature specifications defined in JSON format.

## Purpose

This module provides the main `FeatureEngine` class that:
- Loads and validates feature envelope JSON files
- Manages application state and navigation
- Coordinates data source fetching
- Handles user actions and dispatches them to appropriate handlers
- Publishes engine snapshots for UI rendering

## Architecture

```
FeatureEngine
├── Spec Loading & Validation (fof-engine-spec)
├── State Management (fof-engine-runtime)
├── Navigation (fof-engine-navigation)
├── Analytics (fof-engine-analytics)
├── Data Sources (fof-engine-data)
└── Network (fof-network-api)
```

## Key Components

### FeatureEngine Class

**Location**: `src/commonMain/kotlin/com/fof/engine/core/FeatureEngine.kt`

The main engine class that orchestrates all functionality.

#### Constructor Parameters

```kotlin
class FeatureEngine(
    private val bytesStore: BytesStore,           // Platform-specific asset reader
    private val analytics: AnalyticsClient,        // Analytics event handler
    private val httpClient: HttpClient? = null,   // Optional HTTP client for live data
    private val networkConfig: NetworkConfig = NetworkConfig(),  // Network security config
    private val scope: CoroutineScope = ...,      // Coroutine scope for async operations
    private val engineVersion: Int = 1            // Engine version for compatibility
)
```

#### Public API

##### `suspend fun boot(envelopePath: String, initialRouteId: String)`

Boots the engine by loading and validating a feature envelope.

**Parameters**:
- `envelopePath`: Path to the feature envelope JSON file in the BytesStore
- `initialRouteId`: The route ID to navigate to after boot

**Process**:
1. Reads the envelope JSON from BytesStore
2. Decodes and validates the envelope
3. Checks engine version compatibility
4. Validates spec structure
5. Builds internal maps (screenById, routeToScreen, routeDefs)
6. Initializes navigation stack
7. Enters the initial route and loads data sources

**Example**:
```kotlin
engine.boot(
    envelopePath = "fof/feature/meal_demo_envelope.json",
    initialRouteId = "home"
)
```

##### `fun handleDeepLink(url: String)`

Handles deep link URLs and navigates to the appropriate route.

**Parameters**:
- `url`: Deep link URL (e.g., `"fof://meal/52772"`)

**Process**:
1. Resolves the deep link using `DeepLinkResolver`
2. Extracts route ID and parameters
3. Navigates to the resolved route

**Example**:
```kotlin
engine.handleDeepLink("fof://meal/52772")
```

##### `fun dispatch(action: EngineAction)`

Dispatches an action to the engine for processing.

**Parameters**:
- `action`: The action to execute (setState, track, refresh, navigate, back)

**Supported Actions**:
- `setState`: Updates engine state with a key-value pair
- `track`: Sends analytics event
- `refresh`: Refreshes a data source
- `navigate`: Navigates to a new route
- `back`: Navigates back in the navigation stack

**Example**:
```kotlin
engine.dispatch(EngineAction(
    type = "setState",
    params = mapOf(
        "key" to JsonPrimitive("search"),
        "value" to JsonPrimitive("pasta")
    )
))
```

##### `val snapshot: StateFlow<EngineSnapshot?>`

A reactive state flow that emits engine snapshots whenever the UI should update.

**EngineSnapshot Structure**:
```kotlin
data class EngineSnapshot(
    val routeId: String,                    // Current route ID
    val screen: ScreenSpec,                  // Current screen specification
    val params: Map<String, JsonElement>,    // Route parameters
    val state: Map<String, JsonElement>,     // Engine state
    val data: Map<String, JsonElement>        // Data source results
)
```

**Usage**:
```kotlin
val snap by engine.snapshot.collectAsState()
// Use snap.screen.root to render UI
```

## Internal Architecture

### State Management

The engine maintains three types of state:

1. **Engine State** (`engineState`): Mutable state managed by the engine (e.g., form inputs)
2. **Data Store** (`dataStore`): Results from data sources (e.g., API responses)
3. **Navigation Stack** (`nav`): Stack of navigation targets for back navigation

### Action Handling

The engine processes actions asynchronously in a coroutine scope:

```kotlin
private suspend fun handle(action: EngineAction) {
    when (action.type) {
        "setState" -> { /* Update state */ }
        "track" -> { /* Send analytics */ }
        "refresh" -> { /* Refresh data source */ }
        "navigate" -> { /* Navigate to route */ }
        "back" -> { /* Pop navigation stack */ }
    }
}
```

### Data Source Loading

Data sources are loaded when entering a route:

1. **Asset Data Sources**: Loaded from BytesStore (bundled JSON files)
2. **HTTP Data Sources**: Loaded via HttpClient (live API calls)

Both support binding expressions in paths (e.g., `${state.search}`, `${params.id}`).

### Snapshot Publishing

The engine publishes snapshots whenever:
- A route is entered
- State is updated
- A data source is refreshed

The snapshot contains all information needed to render the current screen.

## Dependencies

- `fof-engine-spec`: Spec models, validation, and codec
- `fof-engine-runtime`: State management and binding resolution
- `fof-engine-navigation`: Navigation stack and deep link resolution
- `fof-engine-analytics`: Analytics event tracking
- `fof-engine-data`: Data source loading
- `fof-network-api`: HTTP client interface

## Usage Example

```kotlin
// Create engine
val engine = FeatureEngine(
    bytesStore = AndroidAssetsBytesStore(context),
    analytics = ConsoleAnalyticsClient(),
    httpClient = KtorHttpClientFactory.create(networkConfig),
    networkConfig = NetworkConfig(
        allowedHosts = setOf("api.example.com"),
        enableLogging = true
    )
)

// Boot engine
lifecycleScope.launch {
    engine.boot(
        envelopePath = "fof/feature/app.json",
        initialRouteId = "home"
    )
}

// Observe snapshots
val snap by engine.snapshot.collectAsState()
snap?.let { snapshot ->
    RenderNode(
        node = snapshot.screen.root,
        ctx = RenderContext(
            binding = BindingContext(
                state = snapshot.state,
                params = snapshot.params,
                data = snapshot.data
            ),
            onAction = { action, binding ->
                val resolved = BindingResolver.resolveJson(
                    JsonObject(action.params), 
                    binding
                )
                engine.dispatch(EngineAction(
                    action.type,
                    (resolved as? JsonObject)?.toMap() ?: action.params
                ))
            }
        )
    )
}
```

## Error Handling

The engine handles errors gracefully:

- **Spec Validation Errors**: Logged but don't prevent boot (allows development)
- **Missing Data Sources**: Returns null/empty data
- **Network Errors**: Propagated as NetworkException
- **Unknown Routes**: Throws error (fail-fast for configuration issues)

## Threading Model

- All operations run in the provided `CoroutineScope`
- Snapshot updates are thread-safe (StateFlow)
- Actions are dispatched asynchronously

## Best Practices

1. **Always check snapshot for null** before rendering
2. **Handle boot errors** in your UI (show error state)
3. **Resolve bindings** in action params before dispatching
4. **Use proper NetworkConfig** with allowedHosts for security
5. **Provide analytics client** for production tracking

## Testing

The engine can be tested by:
- Providing mock BytesStore implementations
- Using InMemoryBytesStore for test data
- Mocking HttpClient for network tests
- Verifying snapshot emissions

## Version Compatibility

The engine checks `minEngineVersion` in the envelope:
- If spec requires engine > current version, boot fails
- This ensures forward compatibility

---

*Last updated: Based on FoF Engine v1.0*


