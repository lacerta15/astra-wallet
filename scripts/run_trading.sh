#!/usr/bin/env bash
set -e

echo "==================================================="
echo "Starting ASTRA Solana Trading Service (TypeScript)"
echo "Port: 3001"
echo "==================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/../trading-service"

if [ ! -d "node_modules" ]; then
    echo "Installing npm dependencies..."
    npm install
fi

echo "Compiling TypeScript..."
npm run build

echo "Launching Trading Service..."
npm start

