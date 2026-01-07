# XoF Full Demo Workspace

This workspace contains the demo Compose Multiplatform app plus all engine modules (including pluggable network clients).

## Open in Android Studio
Open **xof-demo-app** as the main project:

- `XoFFull/xof-demo-app`

The demo app uses **composite builds** (`includeBuild`) to pick up sibling modules automatically.

## Folder layout
- `xof-demo-app` (Compose Multiplatform demo app)
- `xof-engine-*` (spec/runtime/navigation/analytics/data/core)
- `xof-renderer-compose` (JSON UI renderer)
- `xof-network-api` (shared HTTP client interface)
- `xof-network-ktor` (KMP Ktor implementation)
- `xof-network-retrofit-android` (Android-only Retrofit implementation)
- `xof-network-urlsession-ios` (iOS-only URLSession implementation)
- `xof-publisher` (scripts to publish modules to mavenLocal)

## SDK location error (composite build)
If you see:
"SDK location not found ... local.properties"

Fix by either:
1) Setting ANDROID_HOME, or
2) Creating `local.properties` in the folders that apply the Android Gradle plugin (demo app + android library modules), containing:

sdk.dir=/Users/<you>/Library/Android/sdk

## Build demo (Android)
From `xof-demo-app`:

```bash
./gradlew :composeApp:assembleDebug
```
