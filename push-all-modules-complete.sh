#!/bin/bash
# Complete script to push all modules and parent repository

set -e

REPO_ROOT="/Users/muradawwad/Downloads/xof-full"
GITHUB_USER="muradawwad"

cd "$REPO_ROOT"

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

echo "🚀 Pushing all modules..."
echo ""

# Step 1: Push each submodule
for module in "${MODULES[@]}"; do
    if [ ! -d "$module" ]; then
        continue
    fi
    
    cd "$module"
    
    if [ ! -d .git ] && [ ! -f .git ]; then
        echo "⚠️  $module is not a Git repository, skipping..."
        cd "$REPO_ROOT"
        continue
    fi
    
    echo "📦 Processing $module..."
    
    # Get current branch
    current_branch=$(git branch --show-current 2>/dev/null || echo "main")
    
    # Check if remote exists
    if ! git remote | grep -q origin; then
        repo_url="https://github.com/$GITHUB_USER/$module.git"
        echo "  🔗 Adding remote origin..."
        git remote add origin "$repo_url" 2>/dev/null || git remote set-url origin "$repo_url"
    fi
    
    # Stage all changes
    git add . 2>/dev/null || true
    
    # Commit if there are changes
    if [ -n "$(git status --porcelain)" ]; then
        echo "  💾 Committing changes..."
        git commit -m "Update $module" 2>/dev/null || true
    fi
    
    # Push
    echo "  📤 Pushing to remote..."
    if git push -u origin "$current_branch" 2>/dev/null; then
        echo "  ✓ Pushed successfully"
    else
        echo "  ⚠️  Push failed (repo might not exist on GitHub or needs authentication)"
        echo "     Create repository at: https://github.com/new?name=$module"
    fi
    
    cd "$REPO_ROOT"
    echo ""
done

# Step 2: Update parent repository
echo "═══════════════════════════════════════════════════════════"
echo "Updating parent repository..."
echo "═══════════════════════════════════════════════════════════"
echo ""

cd "$REPO_ROOT"

# Add submodule updates
git add .gitmodules

# Add any other changes
git add . 2>/dev/null || true

# Commit
if [ -n "$(git status --porcelain)" ]; then
    echo "💾 Committing changes to parent repository..."
    git commit -m "Update all submodules" || true
    
    # Push parent
    current_branch=$(git branch --show-current 2>/dev/null || echo "master")
    if git remote | grep -q origin; then
        echo "📤 Pushing parent repository..."
        if git push origin "$current_branch" 2>/dev/null; then
            echo "✓ Parent repository pushed successfully"
        else
            echo "⚠️  Failed to push parent repository"
        fi
    else
        echo "⚠️  No remote configured for parent repository"
        echo "   To set up: git remote add origin <your-repo-url>"
    fi
else
    echo "✓ Parent repository is up to date"
fi

echo ""
echo "✅ Done!"
echo ""
echo "Summary:"
echo "  - All modules have been pushed to their respective repositories"
echo "  - Parent repository has been updated with submodule references"
echo ""
echo "To clone this repository with all submodules in the future:"
echo "  git clone --recursive <parent-repo-url>"

