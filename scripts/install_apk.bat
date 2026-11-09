@echo off
echo ===================================================
echo Installing ASTRA Debug APK to Android Device
echo Target: POCO X6 Pro 5G / Connected adb device
echo ===================================================

set APK_PATH=%~dp0..\android\app\build\outputs\apk\debug\app-debug.apk

if not exist "%APK_PATH%" (
    echo [ERROR] APK not found at %APK_PATH%
    echo Building debug APK first...
    call "%~dp0build_android.bat"
)

echo Checking connected adb devices...
adb devices

echo Installing %APK_PATH%...
adb install -r -d "%APK_PATH%"
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] adb install failed. Make sure your POCO X6 Pro is connected via USB and USB debugging is enabled.
    exit /b %ERRORLEVEL%
)

echo Launching ASTRA MainActivity...
adb shell am start -n com.astra.agent/.MainActivity

echo ===================================================
echo [SUCCESS] ASTRA installed and launched on device!
echo ===================================================

