# fof-engine-spec Module Documentation

## Overview

The `fof-engine-spec` module defines the data models, serialization, and validation logic for Feature on Feature (FoF) specifications. It provides the foundation for all feature definitions in JSON format.

## Purpose

This module:
- Defines the structure of feature envelopes and specifications
- Provides JSON serialization/deserialization
- Validates spec integrity and structure
- Computes and verifies SHA-256 checksums

## Key Components

### Data Models

#### FeatureEnvelope

**Location**: `src/commonMain/kotlin/com/fof/engine/spec/SpecModels.kt`

The top-level container for a feature specification.

```kotlin
@Serializable
data class FeatureEnvelope(
    val specVersion: Int,              // Version of the spec format
    val minEngineVersion: Int,        // Minimum engine version required
    val featureId: String,             // Unique identifier for the feature
    val checksumSha256: String,        // SHA-256 hash of payload for integrity
    val signature: String? = null,    // Optional cryptographic signature
    val payload: FeatureSpec           // The actual feature specification
)
```

**Fields**:
- `specVersion`: Format version (currently 1)
- `minEngineVersion`: Minimum engine version needed (for compatibility checks)
- `featureId`: Unique identifier (e.g., "meal-demo")
- `checksumSha256`: SHA-256 hash of the payload JSON (for integrity verification)
- `signature`: Optional signature for authenticity (future use)
- `payload`: The feature specification containing routes and screens

#### FeatureSpec

The payload containing routes and screens.

```kotlin
@Serializable
data class FeatureSpec(
    val routes: List<RouteSpec>,      // Navigation routes
    val screens: List<ScreenSpec>     // Screen definitions
)
```

#### RouteSpec

Defines a navigation route.

```kotlin
@Serializable
data class RouteSpec(
    val id: String,                   // Unique route identifier
    val screenId: String,             // ID of the screen to display
    val path: String,                 // URL path pattern (e.g., "/meal/{id}")
    val deepLinks: List<String> = emptyList()  // Deep link patterns
)
```

**Example**:
```json
{
  "id": "detail",
  "screenId": "detailScreen",
  "path": "/meal/{id}",
  "deepLinks": ["fof://meal/{id}"]
}
```

#### ScreenSpec

Defines a screen with its data sources and UI tree.

```kotlin
@Serializable
data class ScreenSpec(
    val id: String,                    // Unique screen identifier
    val title: String? = null,         // Optional screen title
    val dataSources: List<DataSourceSpec> = emptyList(),  // Data sources
    val root: NodeSpec                // Root UI node
)
```

#### DataSourceSpec

Defines a data source for a screen.

```kotlin
@Serializable
data class DataSourceSpec(
    val id: String,                    // Unique data source ID
    val type: String = "asset",       // Type: "asset" or "http.getJson"
    val path: String                  // Path/URL (supports bindings)
)
```

**Types**:
- `"asset"`: Loads JSON from bundled assets
- `"http.getJson"`: Fetches JSON from HTTP endpoint

**Example**:
```json
{
  "id": "search",
  "type": "http.getJson",
  "path": "https://api.example.com/search?s=${state.search}"
}
```

#### NodeSpec

Defines a UI component node in the tree.

```kotlin
@Serializable
data class NodeSpec(
    val id: String? = null,            // Optional node ID
    val type: String,                  // Component type (e.g., "Text", "Button")
    val props: Map<String, JsonElement> = emptyMap(),  // Component properties
    val children: List<NodeSpec> = emptyList(),  // Child nodes
    val actions: Map<String, ActionSpec> = emptyMap(),  // Action handlers
    val analytics: AnalyticsSpec? = null,  // Analytics configuration
    val itemTemplate: NodeSpec? = null  // Template for list items (LazyColumn)
)
```

**Component Types**:
- `Column`, `Row`: Layout containers
- `Text`, `Button`, `TextField`: UI components
- `Card`, `LazyColumn`: Container components
- `Spacer`, `Divider`: Utility components
- `Image`: Media component

#### ActionSpec

Defines an action to execute.

```kotlin
@Serializable
data class ActionSpec(
    val type: String,                  // Action type
    val params: Map<String, JsonElement> = emptyMap()  // Action parameters
)
```

**Action Types**:
- `setState`: Update engine state
- `track`: Send analytics event
- `refresh`: Refresh a data source
- `navigate`: Navigate to a route
- `back`: Navigate back

#### AnalyticsSpec

Defines analytics events for a node.

```kotlin
@Serializable
data class AnalyticsSpec(
    val onImpression: String? = null,  // Event name on impression
    val onTap: String? = null,        // Event name on tap
    val props: Map<String, JsonElement> = emptyMap()  // Event properties
)
```

### SpecCodec

**Location**: `src/commonMain/kotlin/com/fof/engine/spec/SpecCodec.kt`

Handles JSON serialization/deserialization and checksum computation.

#### Functions

##### `fun decodeEnvelope(text: String): FeatureEnvelope`

Decodes a JSON string into a FeatureEnvelope.

##### `fun verifyChecksum(envelope: FeatureEnvelope): Boolean`

Verifies the SHA-256 checksum of the payload matches the envelope's checksum.

**Process**:
1. Serializes the payload to compact JSON
2. Computes SHA-256 hash
3. Compares with envelope's checksumSha256

##### `fun computeChecksum(payload: FeatureSpec): String`

Computes the SHA-256 checksum of a FeatureSpec.

### SpecValidator

**Location**: `src/commonMain/kotlin/com/fof/engine/spec/SpecValidator.kt`

Validates feature envelope structure and semantics.

#### Functions

##### `fun validate(envelope: FeatureEnvelope): List<Error>`

Validates the envelope and returns a list of errors.

**Validation Rules**:
1. `specVersion` must be > 0
2. `featureId` must not be blank
3. Checksum must match payload
4. Route IDs must be unique
5. Route `screenId` must reference an existing screen
6. Route paths must start with "/"
7. Screen IDs must not be blank
8. Root node must have a type

**Error Structure**:
```kotlin
data class Error(
    val path: String,      // JSON path to the error (e.g., "$.payload.routes[0].id")
    val message: String    // Error message
)
```

### Sha256

**Location**: `src/commonMain/kotlin/com/fof/engine/spec/Sha256.kt`

Utility for computing SHA-256 hashes.

## JSON Format

### Complete Envelope Example

```json
{
  "specVersion": 1,
  "minEngineVersion": 1,
  "featureId": "meal-demo",
  "checksumSha256": "abc123...",
  "signature": "",
  "payload": {
    "routes": [
      {
        "id": "home",
        "screenId": "homeScreen",
        "path": "/",
        "deepLinks": ["fof://home"]
      }
    ],
    "screens": [
      {
        "id": "homeScreen",
        "title": "Meals",
        "dataSources": [
          {
            "id": "search",
            "type": "http.getJson",
            "path": "https://api.example.com/search?s=${state.search}"
          }
        ],
        "root": {
          "id": "root",
          "type": "Column",
          "props": {},
          "children": [
            {
              "id": "title",
              "type": "Text",
              "props": {
                "text": "Meals",
                "style": "title"
              },
              "children": [],
              "actions": {}
            }
          ],
          "actions": {}
        }
      }
    ]
  }
}
```

## Checksum Computation

The checksum is computed as follows:

1. Serialize the `payload` (FeatureSpec) to compact JSON (no whitespace)
2. Compute SHA-256 hash of the JSON string
3. Store as hexadecimal string in `checksumSha256`

**Example**:
```kotlin
val payloadJson = json.encodeToString(FeatureSpec.serializer(), payload)
val checksum = Sha256.compute(payloadJson)
```

## Validation

The validator performs both structural and semantic validation:

### Structural Validation
- Required fields are present
- Types match expected types
- Arrays/lists are properly formed

### Semantic Validation
- Route IDs are unique
- Route screenId references exist
- Paths follow conventions
- Checksums match

## Usage

### Encoding

```kotlin
val envelope = FeatureEnvelope(
    specVersion = 1,
    minEngineVersion = 1,
    featureId = "my-feature",
    checksumSha256 = "",
    payload = featureSpec
)
val checksum = SpecCodec.computeChecksum(envelope.payload)
val finalEnvelope = envelope.copy(checksumSha256 = checksum)
val json = SpecCodec.json.encodeToString(FeatureEnvelope.serializer(), finalEnvelope)
```

### Decoding

```kotlin
val text = bytesStore.read("feature.json").decodeToString()
val envelope = SpecCodec.decodeEnvelope(text)
```

### Validation

```kotlin
val errors = SpecValidator.validate(envelope)
if (errors.isNotEmpty()) {
    errors.forEach { println("${it.path}: ${it.message}") }
}
```

## Dependencies

- `kotlinx.serialization`: JSON serialization
- No other FoF modules (this is a foundation module)

## Best Practices

1. **Always compute checksum** after modifying payload
2. **Validate envelopes** before using them
3. **Use unique IDs** for routes and screens
4. **Keep specVersion** consistent across features
5. **Set minEngineVersion** appropriately for new features

## Testing

Test spec validation and encoding/decoding:

```kotlin
@Test
fun testEnvelopeValidation() {
    val envelope = createTestEnvelope()
    val errors = SpecValidator.validate(envelope)
    assertTrue(errors.isEmpty())
}

@Test
fun testChecksumVerification() {
    val envelope = createTestEnvelope()
    val checksum = SpecCodec.computeChecksum(envelope.payload)
    val verified = SpecCodec.verifyChecksum(envelope.copy(checksumSha256 = checksum))
    assertTrue(verified)
}
```

---

*Last updated: Based on FoF Engine v1.0*


