#!/usr/bin/env bash
set -euo pipefail

echo "=== WiFi Lens Termux Build Helper ==="

# 1. Locate project root
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT"

if [[ ! -f "settings.gradle.kts" || ! -f "gradlew" ]]; then
  echo "ERROR: Could not locate settings.gradle.kts or gradlew in $PROJECT_ROOT"
  exit 1
fi

# 2. Check Java (AGP 8.7.2 + Gradle 8.9 requires JDK 17)
if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: Java is not installed. Run: pkg install openjdk-17"
  exit 1
fi

JAVA_VER="$(java -version 2>&1 | head -n 1)"
echo "Found Java: $JAVA_VER"

# 3. Check Android SDK availability
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_DIR" || ! -d "$SDK_DIR" ]]; then
  echo ""
  echo "LIMITATION: Android SDK (ANDROID_HOME / ANDROID_SDK_ROOT) is not installed in this Termux environment."
  echo "Compiling native Android APKs with Gradle requires Android SDK platforms/35 and build-tools."
  echo ""
  echo "Recommended reliable workflow from Termux:"
  echo "  1. Push this repo to GitHub."
  echo "  2. GitHub Actions (.github/workflows/android-build.yml) builds the APK automatically."
  echo "  3. Download the APK artifact from GitHub Actions directly on your phone (see docs/TERMUX_APK_BUILD.md)."
  exit 2
fi

echo "Using Android SDK: $SDK_DIR"
chmod +x ./gradlew

# 4. Run unit tests and debug APK build
./gradlew testDebugUnitTest assembleDebug --no-daemon

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [[ -f "$APK_PATH" ]]; then
  echo ""
  echo "SUCCESS: Debug APK generated at:"
  echo "  $PROJECT_ROOT/$APK_PATH"
else
  echo "ERROR: Build finished but $APK_PATH was not found."
  exit 1
fi
