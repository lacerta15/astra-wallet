@echo off
echo ===================================================
echo Starting ASTRA Solana Trading Service (TypeScript)
echo Port: 3001
echo ===================================================

cd %~dp0..\trading-service

if not exist node_modules (
    echo Installing npm dependencies...
    call npm install
)

echo Compiling TypeScript...
call npm run build

echo Launching Trading Service...
call npm start

