#!/bin/bash
# Check if GitHub repositories exist and push all modules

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

echo "🔍 Checking GitHub repositories..."
echo ""

# Check which repos exist
EXISTING_REPOS=()
MISSING_REPOS=()

for module in "${MODULES[@]}"; do
    repo_url="https://github.com/$GITHUB_USER/$module"
    
    # Try to check if repo exists (this will fail if repo doesn't exist)
    if curl -s -o /dev/null -w "%{http_code}" "$repo_url" | grep -q "200"; then
        EXISTING_REPOS+=("$module")
        echo "✅ $module - Repository exists"
    else
        MISSING_REPOS+=("$module")
        echo "❌ $module - Repository not found"
    fi
done

echo ""
echo "═══════════════════════════════════════════════════════════"

if [ ${#MISSING_REPOS[@]} -gt 0 ]; then
    echo "⚠️  Missing repositories (${#MISSING_REPOS[@]}):"
    echo ""
    for repo in "${MISSING_REPOS[@]}"; do
        echo "  - $repo"
        echo "    Create at: https://github.com/new?name=$repo"
    done
    echo ""
    echo "After creating the repositories, run this script again."
    echo ""
fi

if [ ${#EXISTING_REPOS[@]} -gt 0 ]; then
    echo "📤 Pushing to existing repositories (${#EXISTING_REPOS[@]}):"
    echo ""
    
    for module in "${EXISTING_REPOS[@]}"; do
        cd "$module"
        
        current_branch=$(git branch --show-current 2>/dev/null || echo "main")
        
        echo "📦 Pushing $module..."
        if git push -u origin "$current_branch" 2>/dev/null || git push -u origin master 2>/dev/null; then
            echo "  ✅ $module pushed successfully"
        else
            echo "  ⚠️  Failed to push $module (may need authentication)"
        fi
        
        cd "$REPO_ROOT"
        echo ""
    done
fi

# Check parent repository
echo "═══════════════════════════════════════════════════════════"
echo "Parent Repository Status:"
echo ""

if git remote | grep -q origin; then
    remote_url=$(git remote get-url origin)
    echo "✅ Remote configured: $remote_url"
    
    current_branch=$(git branch --show-current 2>/dev/null || echo "master")
    echo "📤 Pushing parent repository..."
    
    if git push origin "$current_branch" 2>/dev/null; then
        echo "  ✅ Parent repository pushed successfully"
    else
        echo "  ⚠️  Failed to push parent repository"
    fi
else
    echo "⚠️  No remote configured for parent repository"
    echo ""
    echo "To set up remote, run:"
    echo "  git remote add origin <your-repo-url>"
    echo "  git push -u origin master"
fi

echo ""
echo "✅ Done!"

