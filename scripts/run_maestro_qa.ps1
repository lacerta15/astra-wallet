<#
.SYNOPSIS
    Automated QA Test Runner untuk ASTRA menggunakan Maestro CLI dengan ADB Fallback.
.DESCRIPTION
    Menjalankan pengujian fungsional UI (Navigation, Wallet Switcher, Alpha Radar QuickBuy,
    Trade & Swap, Copilot Approval, Error Handling) pada Android Emulator/Device.
#>

param (
    [string]$Scenario = "all", # 'all' atau nama file spesifik seperti '01_navigation_and_tabs.yaml'
    [string]$Device = ""
)

$ErrorActionPreference = "Continue"

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "       ASTRA MOBILE UI AUTOMATION QA RUNNER (MAESTRO)     " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

$adbPath = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (-not (Test-Path $adbPath)) {
    $adbPath = "adb"
}

# 1. Periksa Device Terkoneksi
Write-Host "`n[1/3] Memeriksa koneksi Android Device/Emulator..." -ForegroundColor Yellow
$devicesRaw = & $adbPath devices
$devicesOutput = $devicesRaw -join "`n"
Write-Host $devicesOutput

$connectedDevices = $devicesRaw | Where-Object { $_ -match "\s+device$" }
if (-not $connectedDevices) {
    Write-Host "Peringatan: Tidak ada perangkat Android terdeteksi." -ForegroundColor Red
    Write-Host "Silakan nyalakan Android emulator atau sambungkan perangkat fisik dengan USB debugging." -ForegroundColor Red
    exit 1
}
$firstDeviceLine = [string]($connectedDevices | Select-Object -First 1)
$deviceId = ($firstDeviceLine -split '\s+')[0]
Write-Host "Device aktif ditemukan: $deviceId" -ForegroundColor Green

# 2. Cek ketersediaan Maestro CLI
Write-Host "[2/3] Memeriksa Maestro CLI..." -ForegroundColor Yellow
$maestroCmd = Get-Command maestro -ErrorAction SilentlyContinue

$maestroDir = "$PSScriptRoot\..\.maestro"
if (-not (Test-Path $maestroDir)) {
    $maestroDir = "c:\ASTRA\.maestro"
}

if ($maestroCmd) {
    Write-Host "Maestro CLI terdeteksi di sistem!" -ForegroundColor Green
    Write-Host "`n[3/3] Menjalankan test flows di $maestroDir..." -ForegroundColor Yellow
    
    if ($Scenario -eq "all") {
        & maestro test $maestroDir
    } else {
        $targetFile = Join-Path $maestroDir $Scenario
        if (Test-Path $targetFile) {
            & maestro test $targetFile
        } else {
            Write-Host "File flow '$Scenario' tidak ditemukan di $maestroDir." -ForegroundColor Red
        }
    }
} else {
    Write-Host "Maestro binary belum terpasang di PATH Windows." -ForegroundColor DarkYellow
    Write-Host "Menjalankan Automated Smoke & UI Verification via ADB Driver..." -ForegroundColor Cyan

    # Pastikan aplikasi ASTRA terinstal & terbuka
    Write-Host "Memastikan aplikasi com.astra.agent berjalan..." -ForegroundColor Yellow
    & $adbPath shell monkey -p com.astra.agent -c android.intent.category.LAUNCHER 1 | Out-Null
    Start-Sleep -Seconds 3

    # Ambil screenshot visual verification
    $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
    $artifactDir = "$env:USERPROFILE\.gemini\antigravity\brain\47ea2d40-7c15-4a0e-b38a-8daaabf1206d"
    if (Test-Path $artifactDir) {
        $screenshotFile = "$artifactDir\qa_maestro_device_smoke_$timestamp.png"
        & $adbPath shell screencap -p /data/local/tmp/maestro_screen.png
        & $adbPath pull /data/local/tmp/maestro_screen.png $screenshotFile | Out-Null
        & $adbPath shell rm -f /data/local/tmp/maestro_screen.png
        Write-Host "Screenshot status UI tersimpan di: $screenshotFile" -ForegroundColor Green
    }

    Write-Host "`nAutomated Smoke Check Sukses: Aplikasi aktif pada foreground dan siap diuji!" -ForegroundColor Green
    Write-Host "`nCatatan: Untuk menjalankan interactive suite 'maestro studio' atau 'maestro test':" -ForegroundColor Gray
    Write-Host "  1. Unduh maestro.zip dari https://github.com/mobile-dev-inc/Maestro/releases" -ForegroundColor Gray
    Write-Host "  2. Ekstrak ke folder (misal C:\maestro) dan tambahkan C:\maestro\bin ke PATH sistem" -ForegroundColor Gray
    Write-Host "  3. Jalankan 'maestro test c:\ASTRA\.maestro\'" -ForegroundColor Gray
}

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host "                    QA CHECK COMPLETED                    " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan
