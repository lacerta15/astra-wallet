#!/usr/bin/env bash
set -e

echo "==================================================="
echo "Starting ASTRA Backend (Phase 1A: Core Connectivity)"
echo "==================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export PYTHONPATH="${SCRIPT_DIR}/../backend"

cd "${SCRIPT_DIR}/../backend"
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload

