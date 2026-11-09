@echo off
echo ===================================================
echo Building ASTRA Android Client (POCO X6 Pro / Android 13-15)
echo ===================================================

cd %~dp0..\android
call gradlew.bat assembleDebug --stacktrace
if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] APK built at android\app\build\outputs\apk\debug\app-debug.apk
) else (
    echo [FAILED] Gradle build failed with error code %ERRORLEVEL%
    exit /b %ERRORLEVEL%
)

