# FoF Full Demo Workspace

This zip contains the **full demo workspace** (all modules + a Compose Multiplatform demo app) laid out side-by-side for **Gradle composite builds**.

## What's inside
- `fof-demo-app/` — Compose Multiplatform demo app (Android + iOS framework target)
- Engine modules: `fof-engine-spec`, `fof-engine-runtime`, `fof-engine-navigation`, `fof-engine-analytics`, `fof-engine-data`, `fof-engine-core`
- Renderer: `fof-renderer-compose`
- Pluggable networking:
  - `fof-network-api` (shared contract)
  - `fof-network-ktor` (KMP implementation)
  - `fof-network-retrofit-android` (Android-only implementation)
  - `fof-network-urlsession-ios` (iOS-only implementation)
- `fof-publisher/` — helper scripts to publish modules to `mavenLocal()` (optional)

## Open in Android Studio
1) Unzip so the folder structure remains the same.
2) Open **`fof-demo-app/`** as the project.

`fof-demo-app/settings.gradle.kts` automatically `includeBuild(...)`s sibling modules if they exist.

## Android SDK path (common composite-build issue)
If you see:

> SDK location not found. Define a valid SDK location...

Fix it by either:
- Setting `ANDROID_HOME` (recommended), or
- Creating `local.properties` in **each** included build (and `fof-demo-app/`) with:

```properties
sdk.dir=/Users/<you>/Library/Android/sdk
```

## Build Android
From `fof-demo-app/`:

```bash
./gradlew :composeApp:assembleDebug
```

## iOS (framework build)
From `fof-demo-app/` on macOS:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

