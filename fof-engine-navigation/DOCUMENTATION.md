# fof-engine-navigation Module Documentation

## Overview

The `fof-engine-navigation` module provides navigation functionality for the FoF engine, including navigation stack management and deep link resolution.

## Purpose

This module:
- Manages navigation stack (back navigation)
- Resolves deep link URLs to routes
- Handles route parameters
- Provides navigation target definitions

## Key Components

### NavStack

**Location**: `src/commonMain/kotlin/com/fof/engine/navigation/Navigation.kt`

Manages a stack of navigation targets for back navigation support.

#### Class Definition

```kotlin
class NavStack(initial: NavTarget) {
    fun current(): NavTarget
    fun push(target: NavTarget)
    fun pop(): NavTarget?
    fun asList(): List<NavTarget>
}
```

#### Methods

##### `fun current(): NavTarget`

Returns the current navigation target (top of stack).

**Returns**: The current NavTarget

##### `fun push(target: NavTarget)`

Pushes a new navigation target onto the stack.

**Parameters**:
- `target`: The navigation target to push

**Example**:
```kotlin
nav.push(NavTarget("detail", mapOf("id" to "52772")))
```

##### `fun pop(): NavTarget?`

Pops the current target and returns the previous one.

**Returns**: Previous NavTarget, or null if only one target remains

**Behavior**:
- If stack has only one target, returns null (prevents popping the root)
- Otherwise, removes current target and returns the previous one

**Example**:
```kotlin
val previous = nav.pop()
// Returns previous route, or null if at root
```

##### `fun asList(): List<NavTarget>`

Returns the entire navigation stack as a list.

**Returns**: List of NavTargets from bottom to top

### NavTarget

**Location**: `src/commonMain/kotlin/com/fof/engine/navigation/Navigation.kt`

Represents a navigation target with route ID and parameters.

```kotlin
data class NavTarget(
    val routeId: String,                    // Route identifier
    val params: Map<String, String> = emptyMap()  // Route parameters
)
```

**Example**:
```kotlin
NavTarget(
    routeId = "detail",
    params = mapOf("id" to "52772", "category" to "pasta")
)
```

### RouteDef

**Location**: `src/commonMain/kotlin/com/fof/engine/navigation/Navigation.kt`

Defines a route with its path pattern and deep links.

```kotlin
data class RouteDef(
    val id: String,                         // Route identifier
    val pathPattern: String,               // URL path pattern
    val deepLinks: List<String> = emptyList()  // Deep link patterns
)
```

**Example**:
```kotlin
RouteDef(
    id = "detail",
    pathPattern = "/meal/{id}",
    deepLinks = listOf("fof://meal/{id}")
)
```

### DeepLinkResolver

**Location**: `src/commonMain/kotlin/com/fof/engine/navigation/DeepLinkResolver.kt`

Resolves deep link URLs to navigation targets.

#### Functions

##### `fun resolve(url: String, routes: List<RouteDef>): NavTarget?`

Resolves a deep link URL to a NavTarget.

**Parameters**:
- `url`: Deep link URL (e.g., `"fof://meal/52772"` or `"fof://meal/52772?foo=bar"`)
- `routes`: List of route definitions to match against

**Returns**: NavTarget if match found, null otherwise

**Process**:
1. Splits URL into path and query parameters
2. Matches path against deep link patterns
3. Extracts route parameters from pattern placeholders
4. Merges query parameters
5. Returns NavTarget with route ID and all parameters

**Example**:
```kotlin
val routes = listOf(
    RouteDef("detail", "/meal/{id}", listOf("fof://meal/{id}"))
)

val target = DeepLinkResolver.resolve("fof://meal/52772", routes)
// Returns: NavTarget("detail", mapOf("id" to "52772"))

val targetWithQuery = DeepLinkResolver.resolve("fof://meal/52772?category=pasta", routes)
// Returns: NavTarget("detail", mapOf("id" to "52772", "category" to "pasta"))
```

## Deep Link Pattern Matching

### Pattern Syntax

Deep link patterns support parameter placeholders:

- **Literal segments**: `fof://home` matches exactly
- **Parameter placeholders**: `fof://meal/{id}` matches `fof://meal/52772` and extracts `id=52772`
- **Multiple parameters**: `fof://category/{cat}/item/{id}` extracts both parameters

### Matching Rules

1. **Exact match**: Literal segments must match exactly
2. **Parameter extraction**: `{param}` placeholders extract values
3. **Segment count**: Path must have same number of segments
4. **Query parameters**: Merged into result params

### Examples

```kotlin
// Pattern: "fof://meal/{id}"
"fof://meal/52772"           // ✅ Matches, params: {"id": "52772"}
"fof://meal/52772?foo=bar"   // ✅ Matches, params: {"id": "52772", "foo": "bar"}
"fof://meal"                 // ❌ No match (missing segment)
"fof://meal/52772/extra"     // ❌ No match (too many segments)

// Pattern: "fof://category/{cat}/item/{id}"
"fof://category/pasta/item/52772"  // ✅ Matches, params: {"cat": "pasta", "id": "52772"}
```

## Navigation Flow

### Forward Navigation

```kotlin
// 1. User triggers navigation action
val action = EngineAction(
    type = "navigate",
    params = mapOf(
        "routeId" to JsonPrimitive("detail"),
        "params" to JsonObject(mapOf("id" to JsonPrimitive("52772")))
    )
)

// 2. Engine pushes new target
nav.push(NavTarget("detail", mapOf("id" to "52772")))

// 3. Engine enters the route
enterRoute("detail", params)
```

### Back Navigation

```kotlin
// 1. User triggers back action
val action = EngineAction(type = "back", params = emptyMap())

// 2. Engine pops current target
val previous = nav.pop()  // Returns previous NavTarget

// 3. Engine enters previous route
if (previous != null) {
    enterRoute(previous.routeId, previous.params)
}
```

### Deep Link Navigation

```kotlin
// 1. App receives deep link
val url = "fof://meal/52772"

// 2. Resolve deep link
val target = DeepLinkResolver.resolve(url, routeDefs)
// Returns: NavTarget("detail", mapOf("id" to "52772"))

// 3. Navigate to resolved target
nav.push(target)
enterRoute(target.routeId, target.params.mapValues { JsonPrimitive(it.value) })
```

## Usage Examples

### Basic Navigation

```kotlin
// Initialize navigation stack
val nav = NavStack(NavTarget("home"))

// Navigate forward
nav.push(NavTarget("detail", mapOf("id" to "52772")))
val current = nav.current()  // NavTarget("detail", ...)

// Navigate back
val previous = nav.pop()  // Returns NavTarget("home")
```

### Deep Link Handling

```kotlin
val routeDefs = listOf(
    RouteDef("home", "/", listOf("fof://home")),
    RouteDef("detail", "/meal/{id}", listOf("fof://meal/{id}"))
)

// Resolve deep link
val url = "fof://meal/52772?category=pasta"
val target = DeepLinkResolver.resolve(url, routeDefs)
// Returns: NavTarget("detail", mapOf("id" to "52772", "category" to "pasta"))

if (target != null) {
    // Navigate to resolved target
    nav.push(target)
}
```

### Route Definition

```kotlin
val routes = envelope.payload.routes.map { route ->
    RouteDef(
        id = route.id,
        pathPattern = route.path,
        deepLinks = route.deepLinks
    )
}
```

## Integration with FeatureEngine

The navigation module is used by FeatureEngine:

1. **Initialization**: NavStack created with initial route
2. **Navigation**: Engine pushes/pops targets on navigate/back actions
3. **Deep Links**: Engine uses DeepLinkResolver to handle deep links
4. **Route Mapping**: Engine maps route IDs to screen IDs

## Dependencies

- No external dependencies (pure Kotlin)

## Thread Safety

- NavStack is not thread-safe (should be accessed from single thread/coroutine)
- DeepLinkResolver is stateless and thread-safe

## Best Practices

1. **Always check pop() result** - may return null if at root
2. **Use route IDs consistently** - match between routes and navigation
3. **Validate deep link patterns** - ensure they match route paths
4. **Handle query parameters** - merge with route parameters
5. **Prevent stack overflow** - limit navigation depth if needed

## Testing

```kotlin
@Test
fun testNavigationStack() {
    val nav = NavStack(NavTarget("home"))
    nav.push(NavTarget("detail", mapOf("id" to "1")))
    assertEquals("detail", nav.current().routeId)
    
    val previous = nav.pop()
    assertEquals("home", previous?.routeId)
}

@Test
fun testDeepLinkResolution() {
    val routes = listOf(
        RouteDef("detail", "/meal/{id}", listOf("fof://meal/{id}"))
    )
    val target = DeepLinkResolver.resolve("fof://meal/52772", routes)
    assertEquals("detail", target?.routeId)
    assertEquals("52772", target?.params?.get("id"))
}
```

---

*Last updated: Based on FoF Engine v1.0*


