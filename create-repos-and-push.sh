#!/bin/bash
# Complete script to authenticate, create repos, and push all modules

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

echo "🔐 Checking GitHub authentication..."
echo ""

# Check if authenticated
if ! gh auth status &>/dev/null; then
    echo "⚠️  Not authenticated with GitHub."
    echo ""
    echo "Please authenticate by running:"
    echo "  gh auth login"
    echo ""
    echo "This will open a browser for authentication."
    echo ""
    read -p "Press Enter after you've authenticated, or Ctrl+C to cancel..."
    
    # Verify authentication
    if ! gh auth status &>/dev/null; then
        echo "❌ Still not authenticated. Please run 'gh auth login' manually."
        exit 1
    fi
fi

echo "✅ Authenticated with GitHub"
echo ""
echo "═══════════════════════════════════════════════════════════"
echo "Creating GitHub repositories..."
echo "═══════════════════════════════════════════════════════════"
echo ""

# Create repositories
CREATED=0
EXISTED=0
FAILED=0

for module in "${MODULES[@]}"; do
    echo "📦 $module..."
    
    # Check if repo already exists
    if gh repo view "$GITHUB_USER/$module" &>/dev/null; then
        echo "  ✓ Repository already exists"
        EXISTED=$((EXISTED + 1))
    else
        # Create repository
        if gh repo create "$module" --public --source="$module" --remote=origin --push 2>/dev/null; then
            echo "  ✅ Created and pushed"
            CREATED=$((CREATED + 1))
        else
            echo "  ❌ Failed to create"
            FAILED=$((FAILED + 1))
        fi
    fi
    echo ""
done

echo "═══════════════════════════════════════════════════════════"
echo "Summary:"
echo "  ✅ Created: $CREATED"
echo "  ✓ Already existed: $EXISTED"
echo "  ❌ Failed: $FAILED"
echo "═══════════════════════════════════════════════════════════"
echo ""

# If some failed, try pushing manually
if [ $FAILED -gt 0 ] || [ $EXISTED -gt 0 ]; then
    echo "📤 Pushing modules to their repositories..."
    echo ""
    
    for module in "${MODULES[@]}"; do
        if [ ! -d "$module" ]; then
            continue
        fi
        
        cd "$module"
        
        # Ensure remote is set
        if ! git remote | grep -q origin; then
            git remote add origin "https://github.com/$GITHUB_USER/$module.git" 2>/dev/null || \
            git remote set-url origin "https://github.com/$GITHUB_USER/$module.git"
        fi
        
        current_branch=$(git branch --show-current 2>/dev/null || echo "main")
        
        echo "📦 Pushing $module..."
        if git push -u origin "$current_branch" 2>/dev/null || git push -u origin master 2>/dev/null; then
            echo "  ✅ Pushed successfully"
        else
            echo "  ⚠️  Failed to push (may need to create repo first)"
        fi
        
        cd "$REPO_ROOT"
        echo ""
    done
fi

# Push parent repository
echo "═══════════════════════════════════════════════════════════"
echo "Parent Repository..."
echo "═══════════════════════════════════════════════════════════"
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
    echo "To set up and push parent repository:"
    echo "  git remote add origin <your-repo-url>"
    echo "  git push -u origin master"
fi

echo ""
echo "✅ All done!"
echo ""
echo "To clone this repository with all submodules:"
echo "  git clone --recursive <parent-repo-url>"

