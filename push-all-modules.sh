#!/bin/bash
# Script to push all changes in xof-full monorepo with submodules

set -e  # Exit on error

REPO_ROOT="/Users/muradawwad/Downloads/xof-full"

cd "$REPO_ROOT"

echo "🚀 Pushing all modules in xof-full..."
echo ""

# Function to push a module if it's a git repository
push_module() {
    local module_path=$1
    local module_name=$(basename "$module_path")
    
    if [ ! -d "$module_path" ]; then
        echo "⏭️  Skipping $module_name (directory doesn't exist)"
        return
    fi
    
    cd "$module_path"
    
    # Check if it's a git repository (either .git directory or .git file for submodules)
    if [ -d .git ] || [ -f .git ]; then
        echo "📦 Pushing $module_name..."
        
        # Check if there are changes
        if [ -n "$(git status --porcelain)" ] || [ -n "$(git log origin/master..master 2>/dev/null)" ] || [ -n "$(git log origin/main..main 2>/dev/null)" ]; then
            # Determine current branch
            current_branch=$(git branch --show-current)
            remote_branch=$(git rev-parse --abbrev-ref --symbolic-full-name @{u} 2>/dev/null || echo "")
            
            if [ -z "$remote_branch" ]; then
                # Try to set upstream
                if git ls-remote --heads origin main 2>/dev/null | grep -q main; then
                    git branch --set-upstream-to=origin/main main 2>/dev/null || true
                    current_branch="main"
                elif git ls-remote --heads origin master 2>/dev/null | grep -q master; then
                    git branch --set-upstream-to=origin/master master 2>/dev/null || true
                    current_branch="master"
                fi
            fi
            
            # Stage all changes
            git add .
            
            # Commit if there are staged changes
            if [ -n "$(git diff --cached --name-only)" ]; then
                echo "  💾 Committing changes in $module_name..."
                git commit -m "Update $module_name" || true
            fi
            
            # Push changes
            echo "  📤 Pushing $module_name to remote..."
            git push origin "$current_branch" || git push || echo "  ⚠️  Failed to push $module_name"
        else
            echo "  ✓ $module_name is up to date"
        fi
    else
        echo "⏭️  Skipping $module_name (not a git repository)"
    fi
    
    cd "$REPO_ROOT"
    echo ""
}

# List of modules to check
MODULES=(
    "xof-demo-app"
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

# Push each module
for module in "${MODULES[@]}"; do
    push_module "$module"
done

# Now update parent repository
echo "📦 Updating parent repository (xof-full)..."
cd "$REPO_ROOT"

# Add all changes including submodule updates
git add .

# Check if there are changes to commit
if [ -n "$(git status --porcelain)" ]; then
    echo "💾 Committing changes in parent repository..."
    git commit -m "Update all modules" || true
    
    # Determine branch
    current_branch=$(git branch --show-current 2>/dev/null || echo "master")
    if [ -z "$current_branch" ]; then
        current_branch="master"
    fi
    
    # Push parent repository
    echo "📤 Pushing parent repository..."
    if git remote | grep -q origin; then
        git push origin "$current_branch" || git push || echo "⚠️  Failed to push parent repository"
    else
        echo "⚠️  No remote 'origin' configured for parent repository"
        echo "   To set up remote, run:"
        echo "   git remote add origin <your-repo-url>"
    fi
else
    echo "✓ Parent repository is up to date"
fi

echo ""
echo "✅ Done!"

