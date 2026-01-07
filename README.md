# XoF Full Monorepo

Complete XOF (Feature on Feature) framework monorepo containing all modules and the demo application.

## 🚀 Quick Start

### Clone Everything

```bash
# Clone with all submodules
git clone --recursive https://github.com/muradawwad/xof-full.git
cd xof-full

# Or if already cloned, initialize submodules
git submodule update --init --recursive
```

### Clone Just xof-demo-app

If you only want the demo app and its dependencies:

```bash
# Use the automated setup script
./clone-xof-demo-app.sh

# Or clone manually
mkdir xof-workspace && cd xof-workspace
git clone https://github.com/muradawwad/xof-demo-app.git
# ... clone dependencies (see CLONING_MODULE_GUIDE.md)
```

## 📦 Modules

This monorepo contains the following modules:

### Core Engine
- **xof-engine-core** - Main feature engine
- **xof-engine-runtime** - Runtime execution and state management
- **xof-engine-spec** - Specification models and validation
- **xof-engine-navigation** - Navigation and routing
- **xof-engine-analytics** - Analytics integration
- **xof-engine-data** - Data sources and storage

### Renderer
- **xof-renderer-compose** - Jetpack Compose renderer for Android/iOS

### Network
- **xof-network-api** - Network abstraction layer
- **xof-network-ktor** - Ktor implementation (Android)
- **xof-network-urlsession-ios** - URLSession implementation (iOS)
- **xof-network-retrofit-android** - Retrofit implementation (Android)

### Applications
- **xof-demo-app** - Demo application showing XOF capabilities

### Tools
- **xof-publisher** - Publishing utilities

## 📁 Structure

```
xof-full/
├── xof-demo-app/              # Demo application
├── xof-engine-core/           # Core engine
├── xof-engine-runtime/        # Runtime
├── xof-engine-spec/           # Specifications
├── xof-engine-navigation/     # Navigation
├── xof-engine-analytics/      # Analytics
├── xof-engine-data/           # Data layer
├── xof-renderer-compose/      # Compose renderer
├── xof-network-api/           # Network API
├── xof-network-ktor/          # Ktor implementation
├── xof-network-urlsession-ios/# iOS network
├── xof-network-retrofit-android/ # Retrofit
└── xof-publisher/             # Publishing tools
```

## 🛠️ Development

### Working with Submodules

```bash
# Update all submodules to latest
git submodule update --remote

# Pull changes in all submodules
git submodule foreach git pull

# Push changes in all submodules
./push-all-modules-complete.sh
```

### Building the Demo App

```bash
cd xof-demo-app
./gradlew build

# Android
./gradlew :composeApp:installDebug

# iOS
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

## 📚 Documentation

- **[CLONING_MODULE_GUIDE.md](CLONING_MODULE_GUIDE.md)** - Detailed guide on cloning individual modules
- **[PUSHING_GUIDE.md](PUSHING_GUIDE.md)** - Guide on pushing changes with submodules
- **[SUBMODULE_SETUP_COMPLETE.md](SUBMODULE_SETUP_COMPLETE.md)** - Submodule setup documentation

## 🔗 Individual Repositories

All modules are also available as individual repositories:
- [xof-demo-app](https://github.com/muradawwad/xof-demo-app)
- [xof-engine-core](https://github.com/muradawwad/xof-engine-core)
- [xof-engine-runtime](https://github.com/muradawwad/xof-engine-runtime)
- [xof-engine-spec](https://github.com/muradawwad/xof-engine-spec)
- [xof-engine-navigation](https://github.com/muradawwad/xof-engine-navigation)
- [xof-engine-analytics](https://github.com/muradawwad/xof-engine-analytics)
- [xof-engine-data](https://github.com/muradawwad/xof-engine-data)
- [xof-renderer-compose](https://github.com/muradawwad/xof-renderer-compose)
- [xof-network-api](https://github.com/muradawwad/xof-network-api)
- [xof-network-ktor](https://github.com/muradawwad/xof-network-ktor)
- [xof-network-urlsession-ios](https://github.com/muradawwad/xof-network-urlsession-ios)
- [xof-network-retrofit-android](https://github.com/muradawwad/xof-network-retrofit-android)
- [xof-publisher](https://github.com/muradawwad/xof-publisher)

## 🤝 Contributing

Each module is a separate repository. To contribute:

1. Fork the specific module repository
2. Make your changes
3. Create a pull request

## 📝 License

[Add your license information here]
