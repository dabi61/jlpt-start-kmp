#!/bin/bash
set -euo pipefail

ROOT_DIR="$(cd "$SRCROOT/.." && pwd)"
FRAMEWORK_NAME="SharedApp.framework"
OUTPUT_DIR_PROJECT="$SRCROOT/Frameworks"
OUTPUT_DIR_BUILD="${BUILT_PRODUCTS_DIR:-}"

if [[ "${CONFIGURATION:-Debug}" == "Release" ]]; then
  BUILD_TYPE="Release"
else
  BUILD_TYPE="Debug"
fi
BUILD_TYPE_LOWER="$(echo "$BUILD_TYPE" | tr '[:upper:]' '[:lower:]')"

if [[ "${PLATFORM_NAME:-iphonesimulator}" == "iphoneos" ]]; then
  TARGET="iosArm64"
  TASK=":shared:app:link${BUILD_TYPE}FrameworkIosArm64"
elif [[ "${NATIVE_ARCH_64_BIT:-arm64}" == "x86_64" ]]; then
  TARGET="iosX64"
  TASK=":shared:app:link${BUILD_TYPE}FrameworkIosX64"
else
  TARGET="iosSimulatorArm64"
  TASK=":shared:app:link${BUILD_TYPE}FrameworkIosSimulatorArm64"
fi

"$ROOT_DIR/gradlew" -p "$ROOT_DIR" "$TASK"

SOURCE_PATH="$ROOT_DIR/shared/app/build/bin/$TARGET/${BUILD_TYPE_LOWER}Framework/$FRAMEWORK_NAME"
if [[ ! -d "$SOURCE_PATH" ]]; then
  echo "Expected framework not found: $SOURCE_PATH"
  exit 1
fi

mkdir -p "$OUTPUT_DIR_PROJECT"
rm -rf "$OUTPUT_DIR_PROJECT/$FRAMEWORK_NAME"
cp -R "$SOURCE_PATH" "$OUTPUT_DIR_PROJECT/"

if [[ -n "$OUTPUT_DIR_BUILD" ]]; then
  mkdir -p "$OUTPUT_DIR_BUILD"
  rm -rf "$OUTPUT_DIR_BUILD/$FRAMEWORK_NAME"
  cp -R "$SOURCE_PATH" "$OUTPUT_DIR_BUILD/"
fi
