#!/bin/bash
# Script to configure all modules as Git submodules

set -e

REPO_ROOT="/Users/muradawwad/Downloads/xof-full"
GITHUB_USER="muradawwad"  # Update this with your GitHub username

cd "$REPO_ROOT"

# List of modules to configure (excluding xof-demo-app which is already a submodule)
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

echo "🔧 Setting up modules as Git submodules..."
echo ""
echo "This script will:"
echo "  1. Initialize each module as a Git repository"
echo "  2. Create initial commits"
echo "  3. Add them as submodules to the parent repository"
echo ""
echo "⚠️  IMPORTANT: Before running this script, make sure you have created"
echo "   empty repositories on GitHub for each module."
echo ""
read -p "Have you created the GitHub repositories? (y/n) " -n 1 -r
echo ""

if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo ""
    echo "Please create the repositories first. You can use these URLs:"
    echo ""
    for module in "${MODULES[@]}"; do
        echo "  https://github.com/$GITHUB_USER/$module"
    done
    echo ""
    echo "Then run this script again."
    exit 1
fi

# Function to setup a module as a Git repository
setup_module() {
    local module=$1
    local module_path="$REPO_ROOT/$module"
    local repo_url="https://github.com/$GITHUB_USER/$module.git"
    
    if [ ! -d "$module_path" ]; then
        echo "⏭️  Skipping $module (directory doesn't exist)"
        return
    fi
    
    echo "📦 Setting up $module..."
    cd "$module_path"
    
    # Check if already a git repo
    if [ -d .git ] || [ -f .git ]; then
        echo "  ✓ Already a Git repository"
        cd "$REPO_ROOT"
        return
    fi
    
    # Initialize Git repository
    echo "  🔨 Initializing Git repository..."
    git init
    
    # Create .gitignore if it doesn't exist
    if [ ! -f .gitignore ]; then
        echo "  📝 Creating .gitignore..."
        cat > .gitignore << 'EOF'
# Gradle
.gradle/
build/
gradle-app.setting
!gradle-wrapper.jar

# IntelliJ IDEA
.idea/
*.iml
*.iws
*.ipr
out/

# Android Studio
*.apk
*.ap_
*.aab
*.dex
*.class
bin/
gen/
local.properties
proguard/

# iOS
*.xcodeproj/xcuserdata/
*.xcworkspace/xcuserdata/
*.xcworkspace/xcshareddata/
Pods/
DerivedData/
*.xcuserstate
*.xcworkspace/contents.xcworkspacedata

# macOS
.DS_Store

# Kotlin
*.kt.swp
*.kt~
EOF
    fi
    
    # Add all files
    echo "  ➕ Adding files..."
    git add .
    
    # Create initial commit
    echo "  💾 Creating initial commit..."
    git commit -m "Initial commit: $module" || {
        echo "  ⚠️  No changes to commit in $module"
        cd "$REPO_ROOT"
        return
    }
    
    # Add remote
    echo "  🔗 Adding remote origin..."
    git remote add origin "$repo_url" || {
        echo "  ⚠️  Remote already exists, updating URL..."
        git remote set-url origin "$repo_url"
    }
    
    # Determine branch name (master or main)
    git branch -M main 2>/dev/null || git branch -M master 2>/dev/null || true
    
    # Push to remote (this will fail if repo doesn't exist, but that's OK - user can push manually)
    echo "  📤 Attempting to push to remote..."
    current_branch=$(git branch --show-current)
    if git ls-remote --heads origin "$current_branch" &>/dev/null; then
        git push -u origin "$current_branch" || echo "  ⚠️  Failed to push (repo might not exist or need authentication)"
    else
        echo "  ⚠️  Branch doesn't exist on remote yet. You'll need to push manually:"
        echo "     cd $module_path"
        echo "     git push -u origin $current_branch"
    fi
    
    cd "$REPO_ROOT"
    echo ""
}

# Step 1: Setup each module as a Git repository
echo "═══════════════════════════════════════════════════════════"
echo "Step 1: Initializing modules as Git repositories"
echo "═══════════════════════════════════════════════════════════"
echo ""

for module in "${MODULES[@]}"; do
    setup_module "$module"
done

# Step 2: Remove modules from parent repo tracking (if tracked)
echo "═══════════════════════════════════════════════════════════"
echo "Step 2: Adding modules as submodules"
echo "═══════════════════════════════════════════════════════════"
echo ""

cd "$REPO_ROOT"

for module in "${MODULES[@]}"; do
    if [ ! -d "$module" ]; then
        continue
    fi
    
    echo "📦 Adding $module as submodule..."
    
    # Check if already in .gitmodules
    if grep -q "\[submodule \"$module\"\]" .gitmodules 2>/dev/null; then
        echo "  ✓ Already in .gitmodules"
        continue
    fi
    
    # Remove from parent git tracking if it's being tracked
    if git ls-files --error-unmatch "$module" &>/dev/null; then
        echo "  🗑️  Removing from parent repository tracking..."
        git rm -r --cached "$module" 2>/dev/null || true
    fi
    
    # Get the commit hash of the module
    cd "$module"
    commit_hash=$(git rev-parse HEAD 2>/dev/null || echo "")
    cd "$REPO_ROOT"
    
    if [ -z "$commit_hash" ]; then
        echo "  ⚠️  Module doesn't have a commit yet, skipping submodule addition"
        continue
    fi
    
    # Add to .gitmodules manually
    repo_url="https://github.com/$GITHUB_USER/$module.git"
    echo "" >> .gitmodules
    echo "[submodule \"$module\"]" >> .gitmodules
    echo "	path = $module" >> .gitmodules
    echo "	url = $repo_url" >> .gitmodules
    
    # Register submodule
    git submodule add -f "$repo_url" "$module" || {
        echo "  ⚠️  Failed to add as submodule (might already be registered)"
        # Try to fix it
        git submodule sync "$module" 2>/dev/null || true
    }
    
    echo "  ✓ Added as submodule"
    echo ""
done

# Step 3: Commit changes to parent repository
echo "═══════════════════════════════════════════════════════════"
echo "Step 3: Committing changes to parent repository"
echo "═══════════════════════════════════════════════════════════"
echo ""

cd "$REPO_ROOT"

git add .gitmodules

if [ -n "$(git status --porcelain .gitmodules)" ]; then
    echo "💾 Committing .gitmodules..."
    git commit -m "Add all modules as submodules" || true
else
    echo "✓ .gitmodules is up to date"
fi

echo ""
echo "✅ Setup complete!"
echo ""
echo "Next steps:"
echo "  1. Push each module to its remote repository:"
echo "     for module in ${MODULES[@]}; do"
echo "       cd \$module && git push -u origin main && cd .."
echo "     done"
echo ""
echo "  2. Commit and push the parent repository:"
echo "     git add ."
echo "     git commit -m 'Configure all modules as submodules'"
echo "     git push"
echo ""
echo "  3. To clone with all submodules in the future:"
echo "     git clone --recursive <parent-repo-url>"

