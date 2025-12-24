# fof-engine-runtime Module Documentation

## Overview

The `fof-engine-runtime` module provides runtime functionality for the FoF engine, including state management, binding resolution, and action definitions. It handles the dynamic aspects of feature execution.

## Purpose

This module:
- Manages engine state (mutable key-value store)
- Resolves binding expressions (e.g., `${state.key}`, `${data.source.field}`)
- Defines action types and execution context
- Provides binding context for UI rendering

## Key Components

### EngineState

**Location**: `src/commonMain/kotlin/com/fof/engine/runtime/EngineState.kt`

Manages mutable application state using Kotlin Flow.

#### Class Definition

```kotlin
class EngineState(initial: Map<String, JsonElement> = emptyMap()) {
    private val _state = MutableStateFlow(initial)
    val state: StateFlow<Map<String, JsonElement>>
    
    fun set(key: String, value: JsonElement)
    fun get(key: String): JsonElement
}
```

#### Methods

##### `fun set(key: String, value: JsonElement)`

Sets a state value by key.

**Parameters**:
- `key`: State key (e.g., "search", "email")
- `value`: JSON value (can be JsonPrimitive, JsonObject, JsonArray, etc.)

**Example**:
```kotlin
engineState.set("search", JsonPrimitive("pasta"))
engineState.set("user", JsonObject(mapOf(
    "name" to JsonPrimitive("John"),
    "age" to JsonPrimitive(30)
)))
```

##### `fun get(key: String): JsonElement`

Gets a state value by key, returns `JsonNull` if not found.

**Example**:
```kotlin
val searchValue = engineState.get("search")
// Returns JsonPrimitive("pasta") or JsonNull
```

##### `val state: StateFlow<Map<String, JsonElement>>`

Reactive state flow that emits the current state map.

**Usage**:
```kotlin
engineState.state.collect { stateMap ->
    // React to state changes
}
```

### BindingContext

**Location**: `src/commonMain/kotlin/com/fof/engine/runtime/EngineState.kt`

Context object passed to binding resolution containing all available data.

```kotlin
data class BindingContext(
    val state: Map<String, JsonElement>,      // Engine state
    val params: Map<String, JsonElement>,      // Route parameters
    val data: Map<String, JsonElement>,        // Data source results
    val item: JsonElement? = null             // Current item (for LazyColumn)
)
```

**Usage**:
```kotlin
val binding = BindingContext(
    state = engineState.state.value,
    params = mapOf("id" to JsonPrimitive("52772")),
    data = dataStore,
    item = currentListItem
)
```

### BindingResolver

**Location**: `src/commonMain/kotlin/com/fof/engine/runtime/BindingResolver.kt`

Resolves binding expressions to actual values.

#### Supported Binding Roots

1. **`state.<key>`**: Access engine state
   - Example: `${state.search}` → value of "search" in state

2. **`params.<key>`**: Access route parameters
   - Example: `${params.id}` → route parameter "id"

3. **`data.<sourceId>.<path>`**: Access data source results
   - Example: `${data.search.meals[0].strMeal}` → nested JSON path

4. **`item.<path>`**: Access current list item (in LazyColumn templates)
   - Example: `${item.strMeal}` → property of current item

#### Path Syntax

Paths support:
- **Dot notation**: `data.search.meals`
- **Array indexing**: `meals[0]` or `meals[0].strMeal`
- **Nested paths**: `data.detail.meals[0].strInstructions`

#### Functions

##### `fun resolveStringOrJson(value: String, ctx: BindingContext): JsonElement`

Resolves a string that may contain binding expressions.

**Behavior**:
- If string is exactly `${expr}`, returns the resolved JSON value
- If string contains `${expr}`, performs string interpolation
- Otherwise, returns the string as JsonPrimitive

**Examples**:
```kotlin
// Full binding - returns JSON value
resolveStringOrJson("${state.search}", ctx) 
// → JsonPrimitive("pasta") or JsonNull

// String interpolation
resolveStringOrJson("Searching for ${state.search}", ctx)
// → JsonPrimitive("Searching for pasta")

// No binding
resolveStringOrJson("Hello World", ctx)
// → JsonPrimitive("Hello World")
```

##### `fun resolveJson(elem: JsonElement, ctx: BindingContext): JsonElement`

Recursively resolves bindings in a JSON element.

**Process**:
1. If JsonPrimitive (string), resolves bindings in the string
2. If JsonObject, recursively resolves all values
3. If JsonArray, recursively resolves all elements
4. Otherwise, returns as-is

**Example**:
```kotlin
val json = JsonObject(mapOf(
    "text" to JsonPrimitive("${data.meals[0].strMeal}"),
    "count" to JsonPrimitive("${state.count}")
))
val resolved = BindingResolver.resolveJson(json, binding)
// Resolves all bindings in the object
```

### EngineAction

**Location**: `src/commonMain/kotlin/com/fof/engine/runtime/Actions.kt`

Defines actions that can be dispatched to the engine.

```kotlin
data class EngineAction(
    val type: String,                          // Action type
    val params: Map<String, JsonElement>        // Action parameters
)
```

#### Action Types

##### `setState`

Updates engine state.

**Parameters**:
- `key`: State key (string)
- `value`: New value (any JSON element)

**Example**:
```kotlin
EngineAction(
    type = "setState",
    params = mapOf(
        "key" to JsonPrimitive("search"),
        "value" to JsonPrimitive("pasta")
    )
)
```

##### `track`

Sends analytics event.

**Parameters**:
- `name`: Event name (string)
- `props`: Event properties (JsonObject)

**Example**:
```kotlin
EngineAction(
    type = "track",
    params = mapOf(
        "name" to JsonPrimitive("button_clicked"),
        "props" to JsonObject(mapOf(
            "buttonId" to JsonPrimitive("search")
        ))
    )
)
```

##### `refresh`

Refreshes a data source.

**Parameters**:
- `dataSourceId`: ID of data source to refresh (string)

**Example**:
```kotlin
EngineAction(
    type = "refresh",
    params = mapOf(
        "dataSourceId" to JsonPrimitive("search")
    )
)
```

##### `navigate`

Navigates to a route.

**Parameters**:
- `routeId`: Target route ID (string)
- `params`: Route parameters (JsonObject, optional)

**Example**:
```kotlin
EngineAction(
    type = "navigate",
    params = mapOf(
        "routeId" to JsonPrimitive("detail"),
        "params" to JsonObject(mapOf(
            "id" to JsonPrimitive("52772")
        ))
    )
)
```

##### `back`

Navigates back in the navigation stack.

**Parameters**: None

**Example**:
```kotlin
EngineAction(
    type = "back",
    params = emptyMap()
)
```

## Binding Expression Examples

### State Bindings

```kotlin
// Simple state access
"${state.search}"                    // → "pasta"

// In string interpolation
"Searching: ${state.search}"         // → "Searching: pasta"
```

### Parameter Bindings

```kotlin
// Route parameter
"${params.id}"                       // → "52772"

// In URL
"https://api.com/meal/${params.id}"  // → "https://api.com/meal/52772"
```

### Data Source Bindings

```kotlin
// Simple property
"${data.search.meals}"               // → JsonArray of meals

// Nested property
"${data.detail.meals[0].strMeal}"   // → "Arrabiata"

// Array access
"${data.search.meals[0].idMeal}"    // → "52772"
```

### Item Bindings (LazyColumn)

```kotlin
// In item template
"${item.strMeal}"                    // → Current item's meal name
"${item.strMealThumb}"               // → Current item's image URL
```

## Usage Examples

### Resolving Bindings in Action Params

```kotlin
val action = ActionSpec(
    type = "navigate",
    params = mapOf(
        "routeId" to JsonPrimitive("detail"),
        "params" to JsonObject(mapOf(
            "id" to JsonPrimitive("${item.idMeal}")
        ))
    )
)

// Resolve before dispatching
val resolved = BindingResolver.resolveJson(
    JsonObject(action.params),
    binding
)
val finalParams = (resolved as? JsonObject)?.toMap() ?: action.params
engine.dispatch(EngineAction(action.type, finalParams))
```

### Using State in UI

```kotlin
val binding = BindingContext(
    state = engineState.state.value,
    params = currentParams,
    data = dataStore
)

// Resolve text with state binding
val textEl = node.props["text"]
val resolved = BindingResolver.resolveJson(textEl, binding)
val text = (resolved as? JsonPrimitive)?.content ?: ""
```

## Dependencies

- `kotlinx.serialization`: JSON element types
- `kotlinx.coroutines.flow`: StateFlow for reactive state

## Thread Safety

- `EngineState` is thread-safe (uses StateFlow)
- `BindingResolver` is stateless and thread-safe
- `BindingContext` is immutable data class

## Best Practices

1. **Always resolve bindings** in action params before dispatching
2. **Use proper JSON types** for state values
3. **Handle JsonNull** when accessing resolved values
4. **Validate paths** exist before accessing nested data
5. **Use item bindings** only within LazyColumn item templates

## Performance Considerations

- Binding resolution is recursive - avoid deeply nested structures
- State updates trigger snapshot emissions - batch updates when possible
- String interpolation creates new strings - cache if needed

---

*Last updated: Based on FoF Engine v1.0*


