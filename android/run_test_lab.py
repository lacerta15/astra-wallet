import os
import sys
import subprocess
import json
from pathlib import Path

RELEASE_APK = Path(r"C:\ASTRA\android\app\build\outputs\apk\release\app-release.apk")
DEBUG_APK = Path(r"C:\ASTRA\android\app\build\outputs\apk\debug\app-debug.apk")
ROBO_SCRIPT = Path(r"C:\ASTRA\android\firebase_robo_script.json")
WORKFLOW_FILE = Path(r"C:\ASTRA\.github\workflows\firebase_test_lab.yml")

def check_file(path: Path, label: str):
    if path.exists():
        size_mb = path.stat().st_size / (1024 * 1024)
        print(f"[OK] {label:<22}: {path.name} ({size_mb:.2f} MB)")
        return True
    else:
        print(f"[MISSING] {label:<22}: Not found at {path}")
        return False

def check_cli(command: str):
    try:
        res = subprocess.run([command, "--version"], capture_output=True, text=True, shell=True)
        if res.returncode == 0:
            version = res.stdout.strip().split("\n")[0]
            print(f"[OK] CLI '{command}': Installed ({version})")
            return True
        else:
            print(f"[WARN] CLI '{command}': Returned error code {res.returncode}")
            return False
    except Exception:
        print(f"[NOT FOUND] CLI '{command}': Not installed on system PATH")
        return False

def check_firebase_auth():
    try:
        res = subprocess.run(["firebase", "login:list"], capture_output=True, text=True, shell=True)
        if "No authorized accounts" in res.stdout or "No authorized accounts" in res.stderr:
            print("[INFO] Firebase Auth       : Not logged in. (Run 'firebase login' in browser to connect)")
            return False
        else:
            print(f"[OK] Firebase Auth       : Authenticated ({res.stdout.strip()})")
            return True
    except Exception as e:
        print(f"[ERROR] Checking Firebase Auth: {e}")
        return False

def main():
    print("================================================================================")
    print("                 ASTRA — FIREBASE TEST LAB READINESS DIAGNOSTIC                 ")
    print("================================================================================")
    
    print("\n1. Verifying Application Binaries & Assets:")
    r_ok = check_file(RELEASE_APK, "Release APK (R8)")
    d_ok = check_file(DEBUG_APK, "Debug APK")
    s_ok = check_file(ROBO_SCRIPT, "Robo Script")
    w_ok = check_file(WORKFLOW_FILE, "GitHub Actions CI")

    print("\n2. Verifying Local CLI Tools & Authentication:")
    fb_installed = check_cli("firebase")
    gcloud_installed = check_cli("gcloud")
    fb_authed = check_firebase_auth()

    print("\n================================================================================")
    print("                        FIREBASE TEST LAB EXECUTION MODES                       ")
    print("================================================================================")
    
    print("""
MODE 1: WEB CONSOLE (Direkomendasikan - Paling Cepat & Gratis)
-------------------------------------------------------------
1. Buka browser ke: https://console.firebase.google.com/
2. Pilih / Buat project Firebase (contoh: astra-agent)
3. Pilih menu 'Test Lab' di bilah navigasi kiri
4. Klik 'Run a Test' -> Pilih 'Robo Test'
5. Drag & Drop file:
   Path: C:\\ASTRA\\android\\app\\build\\outputs\\apk\\release\\app-release.apk
6. (Opsional) Upload Robo Script untuk navigasi otomatis:
   Path: C:\\ASTRA\\android\\firebase_robo_script.json
7. Pilih perangkat uji:
   • Google Pixel 8 Pro (Physical / Virtual, Android 14)
   • Samsung Galaxy S23 (Physical, Android 13)
8. Klik 'Start Test' untuk melihat rekaman video, logcat, dan status crash.

MODE 2: CLI (Google Cloud SDK / Firebase Tools)
-------------------------------------------------------------
Jalankan perintah berikut setelah 'firebase login' atau gcloud auth:
gcloud firebase test android run \\
  --type robo \\
  --app "C:\\ASTRA\\android\\app\\build\\outputs\\apk\\release\\app-release.apk" \\
  --robo-script "C:\\ASTRA\\android\\firebase_robo_script.json" \\
  --device model=oriole,version=33,locale=en,orientation=portrait \\
  --timeout 3m

MODE 3: CI/CD GITHUB ACTIONS (Otomatisasi Setiap Commit)
-------------------------------------------------------------
Workflow telah disiapkan di:
.github/workflows/firebase_test_lab.yml
Cukup tambahkan Secret 'GCP_SA_KEY' pada repositori GitHub Anda.
""")
    print("================================================================================")

if __name__ == "__main__":
    main()

