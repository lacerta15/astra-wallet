@echo off
echo ===================================================
echo Starting ASTRA Backend (Phase 1A: Core Connectivity)
echo ===================================================

set PYTHONPATH=%~dp0..\backend
cd %~dp0..\backend
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload

