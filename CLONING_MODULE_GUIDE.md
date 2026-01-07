# Guide: Cloning xof-demo-app with All Dependencies

This guide explains how to clone `xof-demo-app` and set up all its required dependency modules.

## Understanding the Architecture

`xof-demo-app` uses **composite builds** in Gradle, which means it looks for sibling modules in the parent directory. The required modules are listed in `settings.gradle.kts`.

### Required Dependencies

Based on `settings.gradle.kts` and `build.gradle.kts`, `xof-demo-app` needs these modules:

**Core Engine Modules:**
- `xof-engine-spec`
- `xof-engine-runtime`
- `xof-engine-navigation`
- `xof-engine-analytics`
- `xof-engine-data`
- `xof-engine-core`

**Renderer:**
- `xof-renderer-compose`

**Network:**
- `xof-network-api`
- `xof-network-ktor` (Android)
- `xof-network-retrofit-android` (Android - if needed)
- `xof-network-urlsession-ios` (iOS)

## Method 1: Clone from Monorepo (Recommended - Easiest)

If you want everything set up automatically, clone the entire monorepo:

```bash
# Clone the full repository with all submodules
git clone --recursive https://github.com/muradawwad/xof-full.git

# Navigate to the demo app
cd xof-full/xof-demo-app

# Build the project
./gradlew build
```

This is the easiest method because:
- ✅ All modules are automatically cloned
- ✅ Directory structure is correct
- ✅ Everything is ready to use

## Method 2: Clone Only xof-demo-app and Its Dependencies

If you only want `xof-demo-app` and its dependencies (not the entire monorepo):

### Step 1: Create the parent directory structure

```bash
# Create parent directory
mkdir -p xof-workspace
cd xof-workspace

# Clone xof-demo-app
git clone https://github.com/muradawwad/xof-demo-app.git
```

### Step 2: Clone all required dependency modules

```bash
# From within xof-workspace directory
git clone https://github.com/muradawwad/xof-engine-spec.git
git clone https://github.com/muradawwad/xof-engine-runtime.git
git clone https://github.com/muradawwad/xof-engine-navigation.git
git clone https://github.com/muradawwad/xof-engine-analytics.git
git clone https://github.com/muradawwad/xof-engine-data.git
git clone https://github.com/muradawwad/xof-engine-core.git
git clone https://github.com/muradawwad/xof-renderer-compose.git
git clone https://github.com/muradawwad/xof-network-api.git
git clone https://github.com/muradawwad/xof-network-ktor.git
git clone https://github.com/muradawwad/xof-network-urlsession-ios.git
```

### Step 3: Verify the structure

Your directory structure should look like this:

```
xof-workspace/
├── xof-demo-app/
│   ├── composeApp/
│   ├── settings.gradle.kts
│   └── build.gradle.kts
├── xof-engine-spec/
├── xof-engine-runtime/
├── xof-engine-navigation/
├── xof-engine-analytics/
├── xof-engine-data/
├── xof-engine-core/
├── xof-renderer-compose/
├── xof-network-api/
├── xof-network-ktor/
└── xof-network-urlsession-ios/
```

### Step 4: Build the project

```bash
cd xof-demo-app
./gradlew build
```

## Method 3: Automated Setup Script

Use this script to automate the setup:

```bash
#!/bin/bash
# clone-xof-demo-app.sh

WORKSPACE_DIR="xof-workspace"
GITHUB_USER="muradawwad"

# Required modules
MODULES=(
    "xof-demo-app"
    "xof-engine-spec"
    "xof-engine-runtime"
    "xof-engine-navigation"
    "xof-engine-analytics"
    "xof-engine-data"
    "xof-engine-core"
    "xof-renderer-compose"
    "xof-network-api"
    "xof-network-ktor"
    "xof-network-urlsession-ios"
)

echo "📦 Cloning xof-demo-app with all dependencies..."
echo ""

# Create workspace directory
mkdir -p "$WORKSPACE_DIR"
cd "$WORKSPACE_DIR"

# Clone each module
for module in "${MODULES[@]}"; do
    if [ -d "$module" ]; then
        echo "✓ $module already exists (skipping)"
    else
        echo "📥 Cloning $module..."
        git clone "https://github.com/$GITHUB_USER/$module.git"
    fi
done

echo ""
echo "✅ Setup complete!"
echo ""
echo "Directory structure:"
ls -1
echo ""
echo "To build xof-demo-app:"
echo "  cd $WORKSPACE_DIR/xof-demo-app"
echo "  ./gradlew build"
```

Save this as `clone-xof-demo-app.sh`, make it executable, and run it:

```bash
chmod +x clone-xof-demo-app.sh
./clone-xof-demo-app.sh
```

## Method 4: Using Gradle Include Builds (Alternative Structure)

If you want to keep modules in a different location, you can modify `settings.gradle.kts`:

```kotlin
// Instead of looking in parent directory, use absolute or relative paths
includeBuild("../xof-engine-core")
includeBuild("../xof-engine-runtime")
// ... etc
```

Or use environment variables:

```kotlin
val xofModulesDir = System.getenv("XOF_MODULES_DIR") 
    ?: settingsDir.parentFile?.absolutePath
    ?: throw GradleException("XOF_MODULES_DIR not set")

listOf(
    "xof-engine-spec",
    // ... etc
).forEach { n ->
    val f = File(xofModulesDir, n)
    if (f.exists()) includeBuild(f)
}
```

Then set the environment variable:
```bash
export XOF_MODULES_DIR=/path/to/your/modules
cd xof-demo-app
./gradlew build
```

## Verifying the Setup

After cloning, verify everything is set up correctly:

```bash
cd xof-demo-app

# Check if Gradle can see all modules
./gradlew projects

# Should show:
# Root project 'xof-demo-app'
# +--- Project ':composeApp'
# +--- Project ':xof-engine-core' (composite build)
# +--- Project ':xof-engine-runtime' (composite build)
# ... etc
```

## Building and Running

### Android

```bash
cd xof-demo-app
./gradlew :composeApp:assembleDebug

# Or install on connected device
./gradlew :composeApp:installDebug
```

### iOS

```bash
cd xof-demo-app
./gradlew :composeApp:linkDebugFrameworkIosX64
# Or for ARM64
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

## Troubleshooting

### Module not found errors

If you see errors like "Could not find module xof-engine-core":

1. **Check directory structure**: Make sure all modules are siblings of `xof-demo-app`
2. **Verify module exists**: `ls -la ../xof-engine-core`
3. **Check settings.gradle.kts**: Ensure the module name matches the directory name

### Build failures

1. **Update modules**: Make sure all modules are up to date
   ```bash
   for dir in ../xof-*/; do (cd "$dir" && git pull); done
   ```

2. **Clean build**: Sometimes Gradle cache causes issues
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

3. **Check Gradle wrapper**: Ensure you're using the correct Gradle version
   ```bash
   ./gradlew --version
   ```

### Using Published Artifacts (Alternative)

If modules are published to Maven Central or a repository:

1. Update `build.gradle.kts` to use published versions instead of composite builds
2. Remove or comment out the `includeBuild` statements in `settings.gradle.kts`
3. Dependencies will be resolved from the repository instead

```kotlin
// In build.gradle.kts, dependencies are already using versions:
implementation("com.xof:xof-engine-core:0.1.0")
// This will work if modules are published to a repository
```

## Quick Reference

| Method | Pros | Cons |
|--------|------|------|
| Clone monorepo | ✅ Easiest, everything ready | ❌ Gets all modules, even unused ones |
| Clone dependencies manually | ✅ Only what you need | ❌ More setup steps |
| Use setup script | ✅ Automated, consistent | ❌ Requires script |
| Published artifacts | ✅ No cloning needed | ❌ Requires modules to be published |

## Summary

**Recommended approach**: Use **Method 1** (clone the full monorepo) if you want everything ready immediately, or **Method 3** (use the setup script) if you only want the demo app and its dependencies.

