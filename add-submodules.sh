#!/bin/bash
# Add all initialized modules as submodules to parent repository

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

echo "🔧 Adding modules as submodules..."
echo ""

# Backup .gitmodules
if [ -f .gitmodules ]; then
    cp .gitmodules .gitmodules.backup.$(date +%s)
fi

for module in "${MODULES[@]}"; do
    module_path="$REPO_ROOT/$module"
    
    if [ ! -d "$module_path" ]; then
        echo "⏭️  Skipping $module (not found)"
        continue
    fi
    
    cd "$module_path"
    
    # Check if it's a git repo
    if [ ! -d .git ] && [ ! -f .git ]; then
        echo "⚠️  $module is not a Git repository. Run ./init-modules-as-submodules.sh first."
        cd "$REPO_ROOT"
        continue
    fi
    
    cd "$REPO_ROOT"
    
    # Check if already in .gitmodules
    if grep -q "\[submodule \"$module\"\]" .gitmodules 2>/dev/null; then
        echo "✓ $module - Already in .gitmodules"
        continue
    fi
    
    echo "📦 Adding $module as submodule..."
    
    # Remove from git tracking if tracked (but keep files)
    if git ls-files --error-unmatch "$module" &>/dev/null 2>&1; then
        echo "  🗑️  Removing from parent repository tracking..."
        git rm -r --cached "$module" 2>/dev/null || true
    fi
    
    # Add to .gitmodules
    repo_url="https://github.com/$GITHUB_USER/$module.git"
    
    # Append to .gitmodules
    {
        echo ""
        echo "[submodule \"$module\"]"
        echo "	path = $module"
        echo "	url = $repo_url"
    } >> .gitmodules
    
    # Try to register as submodule
    # Since remote might not exist, we'll use a workaround
    echo "  📝 Registered in .gitmodules"
    
    # Get the commit hash
    cd "$module_path"
    commit_hash=$(git rev-parse HEAD 2>/dev/null || echo "")
    cd "$REPO_ROOT"
    
    if [ -n "$commit_hash" ]; then
        # Register submodule manually in .git/config
        git config -f .gitmodules "submodule.$module.path" "$module"
        git config -f .gitmodules "submodule.$module.url" "$repo_url"
        
        # Add to index
        git add "$module_path" 2>/dev/null || true
        git add .gitmodules
    fi
    
    echo "  ✓ Added"
    echo ""
done

echo "✅ All modules added to .gitmodules!"
echo ""
echo "Next steps:"
echo "  1. Create empty repositories on GitHub for each module:"
for module in "${MODULES[@]}"; do
    echo "     https://github.com/new?name=$module"
done
echo ""
echo "  2. Push each module to its remote:"
echo "     for module in ${MODULES[@]}; do"
echo "       cd \$module && git remote add origin https://github.com/$GITHUB_USER/\$module.git && git push -u origin main && cd .."
echo "     done"
echo ""
echo "  3. Commit the parent repository:"
echo "     git add .gitmodules"
echo "     git commit -m 'Add all modules as submodules'"
echo "     git push"

