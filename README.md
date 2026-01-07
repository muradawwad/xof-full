# XoF Full Demo Workspace

This zip contains the **full demo workspace** (all modules + a Compose Multiplatform demo app) laid out side-by-side for **Gradle composite builds**.

## What's inside
- `xof-demo-app/` — Compose Multiplatform demo app (Android + iOS framework target)
- Engine modules: `xof-engine-spec`, `xof-engine-runtime`, `xof-engine-navigation`, `xof-engine-analytics`, `xof-engine-data`, `xof-engine-core`
- Renderer: `xof-renderer-compose`
- Pluggable networking:
  - `xof-network-api` (shared contract)
  - `xof-network-ktor` (KMP implementation)
  - `xof-network-retrofit-android` (Android-only implementation)
  - `xof-network-urlsession-ios` (iOS-only implementation)
- `xof-publisher/` — helper scripts to publish modules to `mavenLocal()` (optional)

## Open in Android Studio
1) Unzip so the folder structure remains the same.
2) Open **`xof-demo-app/`** as the project.

`xof-demo-app/settings.gradle.kts` automatically `includeBuild(...)`s sibling modules if they exist.

## Android SDK path (common composite-build issue)
If you see:

> SDK location not found. Define a valid SDK location...

Fix it by either:
- Setting `ANDROID_HOME` (recommended), or
- Creating `local.properties` in **each** included build (and `xof-demo-app/`) with:

```properties
sdk.dir=/Users/<you>/Library/Android/sdk
```

## Build Android
From `xof-demo-app/`:

```bash
./gradlew :composeApp:assembleDebug
```

## iOS (framework build)
From `xof-demo-app/` on macOS:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

