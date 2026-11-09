#!/usr/bin/env bash
set -e

echo "==================================================="
echo "ASTRA Full Stack Launcher (Backend + Trading)"
echo "==================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

trap 'kill 0' EXIT

echo "[1/2] Starting Python FastAPI Backend on port 8000..."
"$SCRIPT_DIR/run_backend.sh" &

sleep 2

echo "[2/2] Starting TypeScript Trading Service on port 3001..."
"$SCRIPT_DIR/run_trading.sh" &

echo "==================================================="
echo "Both services are running in parallel!"
echo "- Backend API:        http://localhost:8000/docs"
echo "- Trading Service:    http://localhost:3001/api/v1/health"
echo "Press Ctrl+C to terminate all services."
echo "==================================================="

wait

