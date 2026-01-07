#!/bin/bash
# Automated script to clone xof-demo-app with all its dependencies

set -e

WORKSPACE_DIR="${1:-xof-workspace}"
GITHUB_USER="muradawwad"

# Required modules for xof-demo-app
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

echo "🚀 Cloning xof-demo-app with all dependencies..."
echo "📁 Workspace directory: $WORKSPACE_DIR"
echo ""

# Create workspace directory
if [ ! -d "$WORKSPACE_DIR" ]; then
    mkdir -p "$WORKSPACE_DIR"
    echo "✅ Created directory: $WORKSPACE_DIR"
else
    echo "⚠️  Directory $WORKSPACE_DIR already exists"
    read -p "Continue anyway? (y/n) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

cd "$WORKSPACE_DIR"

# Clone each module
SUCCESS=0
FAILED=0
SKIPPED=0

for module in "${MODULES[@]}"; do
    if [ -d "$module" ]; then
        echo "⏭️  $module - Already exists (skipping)"
        SKIPPED=$((SKIPPED + 1))
    else
        echo "📥 Cloning $module..."
        if git clone "https://github.com/$GITHUB_USER/$module.git" 2>/dev/null; then
            echo "  ✅ $module cloned successfully"
            SUCCESS=$((SUCCESS + 1))
        else
            echo "  ❌ Failed to clone $module"
            FAILED=$((FAILED + 1))
        fi
    fi
    echo ""
done

echo "═══════════════════════════════════════════════════════════"
echo "Summary:"
echo "  ✅ Successfully cloned: $SUCCESS"
echo "  ⏭️  Skipped (already exists): $SKIPPED"
echo "  ❌ Failed: $FAILED"
echo "═══════════════════════════════════════════════════════════"
echo ""

# Verify structure
if [ $FAILED -eq 0 ]; then
    echo "📁 Directory structure:"
    ls -1 | sed 's/^/  /'
    echo ""
    
    # Check if xof-demo-app exists
    if [ -d "xof-demo-app" ]; then
        echo "✅ Setup complete!"
        echo ""
        echo "Next steps:"
        echo "  1. Navigate to the demo app:"
        echo "     cd $WORKSPACE_DIR/xof-demo-app"
        echo ""
        echo "  2. Build the project:"
        echo "     ./gradlew build"
        echo ""
        echo "  3. Run on Android:"
        echo "     ./gradlew :composeApp:installDebug"
        echo ""
        echo "  4. Build for iOS:"
        echo "     ./gradlew :composeApp:linkDebugFrameworkIosArm64"
    else
        echo "⚠️  Warning: xof-demo-app was not cloned successfully"
    fi
else
    echo "⚠️  Some modules failed to clone. Please check the errors above."
    echo "   You may need to create the repositories on GitHub first."
fi

