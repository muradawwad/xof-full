# Guide: Pushing Changes with All Modules

This guide explains how to push changes in a monorepo with Git submodules.

## Current Structure

- **Parent Repository**: `xof-full` (at `/Users/muradawwad/Downloads/xof-full`)
- **Submodules**: 
  - `xof-demo-app` (currently configured)
  - Other modules (`xof-engine-*`, `xof-network-*`, etc.) may need to be added as submodules

## Option 1: Push xof-demo-app as a Submodule (Current Setup)

If you only have changes in `xof-demo-app`:

### Step 1: Push changes in the submodule

```bash
cd /Users/muradawwad/Downloads/xof-full/xof-demo-app
git add .
git commit -m "Your commit message"
git push origin main  # or master, depending on your branch
```

### Step 2: Update parent repository to reference the new submodule commit

```bash
cd /Users/muradawwad/Downloads/xof-full
git add xof-demo-app
git commit -m "Update xof-demo-app submodule"
git push origin main  # or master
```

## Option 2: Add All Modules as Submodules

If you want to track all modules as separate repositories:

### Step 1: Check if modules are already Git repositories

```bash
cd /Users/muradawwad/Downloads/xof-full
for dir in xof-engine-* xof-network-* xof-renderer-compose xof-publisher; do
  if [ -d "$dir" ]; then
    echo "Checking $dir..."
    cd "$dir"
    if [ -d .git ] || [ -f .git ]; then
      echo "  ✓ $dir is already a Git repo"
    else
      echo "  ✗ $dir is NOT a Git repo"
    fi
    cd ..
  fi
done
```

### Step 2: Initialize modules as Git repositories (if needed)

For each module that needs to be a repository:

```bash
# Example for xof-engine-core
cd /Users/muradawwad/Downloads/xof-full/xof-engine-core
git init
git add .
git commit -m "Initial commit"
# Create remote repository on GitHub, then:
git remote add origin https://github.com/muradawwad/xof-engine-core.git
git push -u origin main
```

### Step 3: Add modules as submodules in parent repository

```bash
cd /Users/muradawwad/Downloads/xof-full

# Remove existing directories (they'll be replaced by submodules)
git rm -r xof-engine-core  # repeat for each module

# Add as submodule
git submodule add https://github.com/muradawwad/xof-engine-core.git xof-engine-core

# Commit the .gitmodules update
git add .gitmodules
git commit -m "Add xof-engine-core as submodule"
```

### Step 4: Push everything

After all modules are set up as submodules:

```bash
# Push each submodule's changes
cd /Users/muradawwad/Downloads/xof-full
git submodule foreach 'git push'

# Or push them individually:
cd xof-demo-app && git push && cd ..
cd xof-engine-core && git push && cd ..
# ... repeat for each module

# Then update parent repository
cd /Users/muradawwad/Downloads/xof-full
git add .
git commit -m "Update all submodules"
git push origin main
```

## Option 3: Monorepo (All modules in one repository)

If you prefer a single repository instead of submodules:

### Step 1: Add all modules to the parent repository

```bash
cd /Users/muradawwad/Downloads/xof-full
git add xof-demo-app xof-engine-* xof-network-* xof-renderer-compose xof-publisher
git commit -m "Add all modules to monorepo"
git push origin main
```

**Note**: This approach means all modules are tracked in one repository. You won't be able to version them independently.

## Recommended Workflow for Submodules

### Daily workflow:

1. **Make changes in a module:**
   ```bash
   cd xof-demo-app
   # ... make changes ...
   git add .
   git commit -m "Description of changes"
   git push
   ```

2. **Update parent to reference new commit:**
   ```bash
   cd ..  # back to xof-full
   git add xof-demo-app
   git commit -m "Update xof-demo-app"
   git push
   ```

### Bulk update script:

Create a script to push all submodules at once:

```bash
#!/bin/bash
# push-all-modules.sh

cd /Users/muradawwad/Downloads/xof-full

# Push all submodules
git submodule foreach 'git push'

# Update parent repository
git add .
git commit -m "Update all submodules"
git push
```

## Troubleshooting

### Submodule shows as modified when it shouldn't:

```bash
cd /Users/muradawwad/Downloads/xof-full
git submodule update --init --recursive
```

### Submodule is on wrong commit:

```bash
cd /Users/muradawwad/Downloads/xof-full/xof-demo-app
git checkout main  # or the branch you want
git pull
cd ..
git add xof-demo-app
git commit -m "Update submodule to latest"
```

### Clone repository with all submodules:

```bash
git clone --recursive https://github.com/muradawwad/xof-full.git
# or if already cloned:
git submodule update --init --recursive
```

## Quick Reference

| Task | Command |
|------|---------|
| Push submodule changes | `cd <submodule> && git push` |
| Update parent after submodule push | `cd .. && git add <submodule> && git commit && git push` |
| Push all submodules | `git submodule foreach 'git push'` |
| Check submodule status | `git submodule status` |
| Initialize submodules | `git submodule update --init --recursive` |

