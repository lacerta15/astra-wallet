@echo off
echo ===================================================
echo ASTRA Full Stack Launcher (Backend + Trading)
echo ===================================================

echo [1/2] Starting Python FastAPI Backend on port 8000...
start "ASTRA Backend (Port 8000)" cmd /k "%~dp0run_backend.bat"

timeout /t 2 /nobreak >nul

echo [2/2] Starting TypeScript Trading Service on port 3001...
start "ASTRA Trading Service (Port 3001)" cmd /k "%~dp0run_trading.bat"

echo ===================================================
echo All services launched in separate windows!
echo - Backend API:        http://localhost:8000/docs
echo - Trading Service:    http://localhost:3001/api/v1/health
echo ===================================================

