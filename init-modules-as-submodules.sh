#!/bin/bash
# Automated script to initialize all modules as Git repos and prepare for submodule setup

set -e

REPO_ROOT="/Users/muradawwad/Downloads/xof-full"
GITHUB_USER="muradawwad"

cd "$REPO_ROOT"

MODULES=(
    "xof-engine-analytics"
    "xof-engine-core"
    "xof-engine-data"
    "xof-engine-navigation"
    "xof-engine-runtime"
    "xof-engine-spec"
    "xof-network-api"
    "xof-network-ktor"
    "xof-network-retrofit-android"
    "xof-network-urlsession-ios"
    "xof-renderer-compose"
    "xof-publisher"
)

echo "🔧 Initializing modules as Git repositories..."
echo ""

for module in "${MODULES[@]}"; do
    module_path="$REPO_ROOT/$module"
    
    if [ ! -d "$module_path" ]; then
        echo "⏭️  Skipping $module (not found)"
        continue
    fi
    
    cd "$module_path"
    
    # Skip if already a git repo
    if [ -d .git ] || [ -f .git ]; then
        echo "✓ $module - Already a Git repository"
        cd "$REPO_ROOT"
        continue
    fi
    
    echo "📦 Initializing $module..."
    
    # Initialize git
    git init -q
    
    # Create .gitignore if missing
    if [ ! -f .gitignore ]; then
        cat > .gitignore << 'EOF'
.gradle/
build/
.idea/
*.iml
*.iws
*.ipr
out/
*.apk
*.ap_
*.aab
*.dex
*.class
bin/
gen/
local.properties
proguard/
*.xcodeproj/xcuserdata/
*.xcworkspace/xcuserdata/
*.xcworkspace/xcshareddata/
Pods/
DerivedData/
*.xcuserstate
.DS_Store
*.kt.swp
*.kt~
EOF
    fi
    
    # Add and commit
    git add . >/dev/null 2>&1 || true
    if git diff --cached --quiet 2>/dev/null; then
        echo "  ⚠️  No files to commit"
    else
        git commit -q -m "Initial commit: $module" 2>/dev/null || true
        echo "  ✓ Committed"
    fi
    
    cd "$REPO_ROOT"
done

echo ""
echo "✅ All modules initialized as Git repositories!"
echo ""
echo "Next: Run './setup-submodules.sh' to add them as submodules"
echo "      (Make sure GitHub repositories exist first)"

