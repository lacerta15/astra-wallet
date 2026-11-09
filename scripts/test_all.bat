@echo off
echo ===================================================
echo Running ASTRA Master Automated Verification Suite
echo ===================================================

echo [1/3] Running Backend Pytest Suite...
set PYTHONPATH=%~dp0..\backend
python -m pytest %~dp0..\backend\tests -v
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Backend tests failed.
    exit /b %ERRORLEVEL%
)

echo [2/3] Running TypeScript Trading Service Vitest Suite...
cd %~dp0..\trading-service
call npm test
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Trading Service tests failed.
    exit /b %ERRORLEVEL%
)

echo [3/3] Running Android Unit Tests...
cd %~dp0..\android
call gradlew.bat testDebugUnitTest
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Android unit tests failed.
    exit /b %ERRORLEVEL%
)

echo ===================================================
echo [ALL PASS] All automated tests completed successfully!
echo ===================================================

