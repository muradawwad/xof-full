# Cloning Instructions

This repository contains multiple projects, including `fof-demo-app` as a git submodule.

## Quick Start

### Option 1: Clone with submodules (Recommended)

```bash
# Clone the repository with all submodules
git clone --recursive https://github.com/muradawwad/fof-full.git

# Or if you already cloned without --recursive:
cd fof-full
git submodule update --init --recursive
```

### Option 2: Clone individual repositories

If you only need specific projects, you can clone them separately:

```bash
# Clone fof-demo-app only
git clone https://github.com/muradawwad/fof-demo-app.git

# Clone any engine project
git clone https://github.com/muradawwad/fof-engine-core.git
# etc.
```

## Working with Submodules

### Updating submodules

```bash
# Update all submodules to latest commits
git submodule update --remote

# Or update a specific submodule
git submodule update --remote fof-demo-app
```

### Making changes to a submodule

1. Navigate into the submodule directory:
   ```bash
   cd fof-demo-app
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
   git add fof-demo-app
   git commit -m "Update fof-demo-app submodule"
   git push
   ```

### Cloning on a new machine

When you clone `fof-full` on a new machine, remember to initialize submodules:

```bash
git clone https://github.com/muradawwad/fof-full.git
cd fof-full
git submodule update --init --recursive
```

## Project Structure

- `fof-demo-app/` - Demo application (git submodule)
- `fof-engine-*/` - Engine modules (standalone projects)
- `fof-renderer-compose/` - Compose renderer (standalone project)
- `fof-network-*/` - Network modules (standalone projects)

