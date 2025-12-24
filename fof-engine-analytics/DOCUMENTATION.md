# fof-engine-analytics Module Documentation

## Overview

The `fof-engine-analytics` module provides analytics event tracking functionality for the FoF engine. It defines the interface for analytics clients and includes a console implementation for development.

## Purpose

This module:
- Defines the analytics client interface
- Provides a console implementation for debugging
- Handles analytics event tracking
- Supports custom analytics implementations

## Key Components

### AnalyticsClient Interface

**Location**: `src/commonMain/kotlin/com/fof/engine/analytics/Analytics.kt`

Interface that analytics implementations must implement.

```kotlin
interface AnalyticsClient {
    fun track(name: String, props: Map<String, JsonElement> = emptyMap())
}
```

#### Methods

##### `fun track(name: String, props: Map<String, JsonElement> = emptyMap())`

Tracks an analytics event.

**Parameters**:
- `name`: Event name (e.g., "button_clicked", "screen_viewed")
- `props`: Event properties (optional map of key-value pairs)

**Example**:
```kotlin
analytics.track("button_clicked", mapOf(
    "buttonId" to JsonPrimitive("search"),
    "screen" to JsonPrimitive("home")
))
```

### ConsoleAnalyticsClient

**Location**: `src/commonMain/kotlin/com/fof/engine/analytics/Analytics.kt`

Console implementation for development and debugging.

```kotlin
class ConsoleAnalyticsClient(private val prefix: String = "FOF") : AnalyticsClient {
    override fun track(name: String, props: Map<String, JsonElement>) {
        val propsStr = props.entries.joinToString(", ") { "${it.key}=${it.value}" }
        println("[$prefix] event=$name props={$propsStr}")
    }
}
```

**Output Format**:
```
[FOF] event=button_clicked props={buttonId=search, screen=home}
```

### AnalyticsEvent

**Location**: `src/commonMain/kotlin/com/fof/engine/analytics/Analytics.kt`

Serializable data class for analytics events.

```kotlin
@Serializable
data class AnalyticsEvent(
    val name: String,
    val props: Map<String, JsonElement> = emptyMap()
)
```

### Helper Functions

##### `fun propsOf(vararg pairs: Pair<String, String>): Map<String, JsonElement>`

Convenience function to create props map from string pairs.

**Example**:
```kotlin
val props = propsOf(
    "buttonId" to "search",
    "screen" to "home"
)
// Returns: mapOf("buttonId" to JsonPrimitive("search"), ...)
```

## Usage

### Basic Tracking

```kotlin
val analytics = ConsoleAnalyticsClient()

// Track simple event
analytics.track("screen_viewed")

// Track event with properties
analytics.track("button_clicked", mapOf(
    "buttonId" to JsonPrimitive("search")
))
```

### Custom Analytics Implementation

Implement `AnalyticsClient` for your analytics provider:

```kotlin
class FirebaseAnalyticsClient : AnalyticsClient {
    override fun track(name: String, props: Map<String, JsonElement>) {
        // Convert to Firebase format
        val firebaseProps = props.mapValues { 
            when (val v = it.value) {
                is JsonPrimitive -> v.content
                else -> v.toString()
            }
        }
        FirebaseAnalytics.logEvent(name, firebaseProps)
    }
}

class MixpanelAnalyticsClient : AnalyticsClient {
    override fun track(name: String, props: Map<String, JsonElement>) {
        // Convert to Mixpanel format
        Mixpanel.track(name, props)
    }
}
```

### Integration with FeatureEngine

```kotlin
val engine = FeatureEngine(
    bytesStore = bytesStore,
    analytics = FirebaseAnalyticsClient(),  // Use custom implementation
    httpClient = httpClient,
    networkConfig = networkConfig
)
```

## Analytics Events from Spec

Analytics events can be defined in the spec:

```json
{
  "type": "Button",
  "props": { "text": "Search" },
  "actions": {
    "onTap": { "type": "refresh", "params": { "dataSourceId": "search" } }
  },
  "analytics": {
    "onTap": "search_button_clicked",
    "props": {
      "buttonId": "search",
      "screen": "home"
    }
  }
}
```

The engine automatically tracks these events when actions are triggered.

## Event Types

Common event types:

- **Impression Events**: Fired when a component is displayed
  - `onImpression`: Component came into view
- **Interaction Events**: Fired when user interacts
  - `onTap`: User tapped/clicked component

## Best Practices

1. **Use descriptive event names**: `"search_button_clicked"` not `"click"`
2. **Include context in props**: Add screen, component ID, etc.
3. **Keep props consistent**: Use same prop names across events
4. **Don't track PII**: Avoid personal identifiable information
5. **Use custom implementations** for production

## Testing

```kotlin
@Test
fun testAnalyticsTracking() {
    val events = mutableListOf<AnalyticsEvent>()
    val analytics = object : AnalyticsClient {
        override fun track(name: String, props: Map<String, JsonElement>) {
            events.add(AnalyticsEvent(name, props))
        }
    }
    
    analytics.track("test_event", mapOf("key" to JsonPrimitive("value")))
    assertEquals(1, events.size)
    assertEquals("test_event", events[0].name)
}
```

## Dependencies

- `kotlinx.serialization`: For AnalyticsEvent serialization
- No other FoF modules

---

*Last updated: Based on FoF Engine v1.0*


