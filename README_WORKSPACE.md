# FoF Full Demo Workspace

This workspace contains the demo Compose Multiplatform app plus all engine modules (including pluggable network clients).

## Open in Android Studio
Open **fof-demo-app** as the main project:

- `FoFFull/fof-demo-app`

The demo app uses **composite builds** (`includeBuild`) to pick up sibling modules automatically.

## Folder layout
- `fof-demo-app` (Compose Multiplatform demo app)
- `fof-engine-*` (spec/runtime/navigation/analytics/data/core)
- `fof-renderer-compose` (JSON UI renderer)
- `fof-network-api` (shared HTTP client interface)
- `fof-network-ktor` (KMP Ktor implementation)
- `fof-network-retrofit-android` (Android-only Retrofit implementation)
- `fof-network-urlsession-ios` (iOS-only URLSession implementation)
- `fof-publisher` (scripts to publish modules to mavenLocal)

## SDK location error (composite build)
If you see:
"SDK location not found ... local.properties"

Fix by either:
1) Setting ANDROID_HOME, or
2) Creating `local.properties` in the folders that apply the Android Gradle plugin (demo app + android library modules), containing:

sdk.dir=/Users/<you>/Library/Android/sdk

## Build demo (Android)
From `fof-demo-app`:

```bash
./gradlew :composeApp:assembleDebug
```
