#!/usr/bin/env bash
set -euo pipefail

MODULES=(
  "fof-engine-spec"
  "fof-engine-runtime"
  "fof-engine-navigation"
  "fof-engine-analytics"
  "fof-engine-data"
  "fof-engine-core"
  "fof-renderer-compose"
)

ROOT="$(pwd)"

for m in "${MODULES[@]}"; do
  if [[ ! -d "$ROOT/$m" ]]; then
    echo "Missing folder: $m (did you unzip all projects side-by-side?)"
    exit 1
  fi
done

for m in "${MODULES[@]}"; do
  echo "==> Publishing $m to mavenLocal..."
  (cd "$ROOT/$m" && ./gradlew publishToMavenLocal)
done

echo ""
echo "✅ Done. All modules published to mavenLocal()."
echo "Now you can build the demo app (if present):"
echo "  cd fof-demo-app && ./gradlew :composeApp:assembleDebug"
