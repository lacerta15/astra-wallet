#!/usr/bin/env bash
set -e

echo "==================================================="
echo "Running ASTRA Master Automated Verification Suite"
echo "==================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export PYTHONPATH="${SCRIPT_DIR}/../backend"

echo "[1/3] Running Backend Pytest Suite..."
python3 -m pytest "${SCRIPT_DIR}/../backend/tests" -v

echo "[2/3] Running TypeScript Trading Service Vitest Suite..."
cd "${SCRIPT_DIR}/../trading-service"
npm test

echo "[3/3] Running Android Unit Tests..."
cd "${SCRIPT_DIR}/../android"
./gradlew testDebugUnitTest

echo "==================================================="
echo "[ALL PASS] All automated tests completed successfully!"
echo "==================================================="
