#!/usr/bin/env bash
set -e

echo "==================================================="
echo "Installing ASTRA Debug APK to Android Device"
echo "Target: POCO X6 Pro 5G / Connected adb device"
echo "==================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APK_PATH="$SCRIPT_DIR/../android/app/build/outputs/apk/debug/app-debug.apk"

if [ ! -f "$APK_PATH" ]; then
    echo "[INFO] APK not found, building debug APK first..."
    "$SCRIPT_DIR/build_android.sh"
fi

echo "Checking connected adb devices..."
adb devices

echo "Installing $APK_PATH..."
adb install -r -d "$APK_PATH"

echo "Launching ASTRA MainActivity..."
adb shell am start -n com.astra.agent/.MainActivity

echo "==================================================="
echo "[SUCCESS] ASTRA installed and launched on device!"
echo "==================================================="

