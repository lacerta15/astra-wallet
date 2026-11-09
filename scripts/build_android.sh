#!/usr/bin/env bash
set -e

echo "==================================================="
echo "Building ASTRA Android Client (POCO X6 Pro / Android 13-15)"
echo "==================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "${SCRIPT_DIR}/../android"
./gradlew assembleDebug --stacktrace
echo "[SUCCESS] APK built at android/app/build/outputs/apk/debug/app-debug.apk"

