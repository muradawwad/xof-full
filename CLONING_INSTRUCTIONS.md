# Cloning Instructions

This repository contains multiple projects, including `xof-demo-app` as a git submodule.

## Quick Start

### Option 1: Clone with submodules (Recommended)

```bash
# Clone the repository with all submodules
git clone --recursive https://github.com/muradawwad/xof-full.git

# Or if you already cloned without --recursive:
cd xof-full
git submodule update --init --recursive
```

### Option 2: Clone individual repositories

If you only need specific projects, you can clone them separately:

```bash
# Clone xof-demo-app only
git clone https://github.com/muradawwad/xof-demo-app.git

# Clone any engine project
git clone https://github.com/muradawwad/xof-engine-core.git
# etc.
```

## Working with Submodules

### Updating submodules

```bash
# Update all submodules to latest commits
git submodule update --remote

# Or update a specific submodule
git submodule update --remote xof-demo-app
```

### Making changes to a submodule

1. Navigate into the submodule directory:
   ```bash
   cd xof-demo-app
   ```

2. Make your changes and commit them:
   ```bash
   git add .
   git commit -m "Your changes"
   git push
   ```

3. Go back to the parent repository and update the submodule reference:
   ```bash
   cd ..
   git add xof-demo-app
   git commit -m "Update xof-demo-app submodule"
   git push
   ```

### Cloning on a new machine

When you clone `xof-full` on a new machine, remember to initialize submodules:

```bash
git clone https://github.com/muradawwad/xof-full.git
cd xof-full
git submodule update --init --recursive
```

## Project Structure

- `xof-demo-app/` - Demo application (git submodule)
- `xof-engine-*/` - Engine modules (standalone projects)
- `xof-renderer-compose/` - Compose renderer (standalone project)
- `xof-network-*/` - Network modules (standalone projects)

