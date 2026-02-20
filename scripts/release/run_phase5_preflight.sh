#!/bin/bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

start_ts=$(date +%s)

echo "[phase5-preflight] 1/4 shared full test matrix"
./gradlew :shared:test --console=plain

echo "[phase5-preflight] 2/4 android lint + debug apk"
./gradlew :androidApp:lint :androidApp:assembleDebug --console=plain

echo "[phase5-preflight] 3/4 shared ios framework (x64 simulator)"
./gradlew :shared:app:linkDebugFrameworkIosX64 --console=plain

SIM_ID="${IOS_SIM_ID:-}"
if [[ -z "$SIM_ID" ]]; then
  SIM_ID="$(xcrun simctl list devices available | grep -m1 'iPhone' | sed -E 's/.*\(([0-9A-F-]+)\).*/\1/')"
fi

if [[ -z "$SIM_ID" ]]; then
  echo "[phase5-preflight] no available iPhone simulator found"
  exit 1
fi

echo "[phase5-preflight] 4/4 ios host app build (simulator id=$SIM_ID)"
xcodebuild \
  -project iosApp/StartJlptIOS.xcodeproj \
  -scheme StartJlptIOS \
  -configuration Debug \
  -sdk iphonesimulator \
  -destination "id=$SIM_ID" \
  build

end_ts=$(date +%s)
duration=$((end_ts - start_ts))
echo "[phase5-preflight] success in ${duration}s"
