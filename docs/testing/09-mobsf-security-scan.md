# 9. MobSF Static & Dynamic APK Analysis

**Security Tool:** [Mobile Security Framework (MobSF) / mobsfscan v1.1.0](https://github.com/MobSF/mobsfscan)
**Target:** ASTRA Android release APK (`app-release.apk`) & source code (`com.astra.agent`)
**Reference Standards:** OWASP Mobile Top 10 (2024), OWASP MASVS v2.0, CWE (Common Weakness Enumeration)
**Final Status:** ✅ **0 CRITICAL, 0 HIGH, 0 ERROR (100% clean of high risks)**

---

## 1. Executive Summary

Security testing with **Mobile Security Framework (MobSF)** and its official static analysis engine (`mobsfscan`) was run against the ASTRA Android release package and source code. The analysis evaluates AndroidManifest configuration risk, excessive permissions, potential task hijacking (StrandHogg), tapjacking, insecure storage, and runtime protection.

The initial scan identified an **ERROR-severity vulnerability (CWE-1021 / StrandHogg 2.0 Task Hijacking)** in the `MainActivity` declaration. It was immediately patched and re-verified, resulting in a final status of **0 ERROR and 0 WARNING**.

---

## 2. MobSF Findings Metrics

```mermaid
pie title ASTRA MobSF Finding Distribution
    "CRITICAL / HIGH" : 0
    "WARNING / ERROR" : 0
    "INFORMATIONAL (Best Practice)" : 7
```

| Severity | Initial Findings | Status After Patch | Remediation Action |
| :--- | :---: | :---: | :--- |
| 🔴 **ERROR / HIGH** | **1** | **0** | StrandHogg 2.0 Task Hijacking patch (`launchMode="singleInstance"`, `taskAffinity=""`). |
| 🟡 **WARNING** | **0** | **0** | No active warning findings. |
| 🔵 **INFO (Recommendation)** | **7** | **7** | Verified and mitigated at the architecture level (FLAG_SECURE, touch filtering, root detection). |

---

## 3. Critical Findings & Patches Applied

### A. [RESOLVED] CWE-1021: StrandHogg 2.0 Task Hijacking (`android_task_hijacking2`)
- **Severity:** 🔴 **ERROR / HIGH** (OWASP M1: Improper Platform Usage, MASVS PLATFORM-1)
- **Vulnerability Description:**
  `MainActivity` was declared with `android:exported="true"` with no task-affinity or safe launch-mode configuration. On a device with no task-affinity restriction, a malicious background third-party app could place a fake phishing activity on top of ASTRA's task stack when the user reopens the app from Recent Apps.
- **Potential Impact:**
  An attacker could display a fake UI on top of ASTRA to steal the 12-word mnemonic phrase or the transaction-authorization PIN.
- **Remediation Applied:**
  In [`AndroidManifest.xml`](../../android/app/src/main/AndroidManifest.xml), configured task-stack isolation attributes:
  ```xml
  <activity
      android:name=".MainActivity"
      android:exported="true"
      android:launchMode="singleInstance"
      android:taskAffinity="">
  ```
  This isolation ensures `MainActivity` runs in its own task without inheriting or sharing the activity stack with an external app.
- **MobSF Verification:** the `android_task_hijacking2` rule now **100% passes (0 match)**.

---

### B. [MITIGATED] CWE-200: Tapjacking & Overlay Attack Prevention (`android_tapjacking`)
- **Severity:** 🔵 **INFO** (OWASP M1: Improper Platform Usage, MSTG-PLATFORM-9)
- **Description:**
  A financial app that processes transactions is a potential target for Tapjacking attacks, where malware creates a transparent floating window over the "SEND SOL" or "CONFIRM SWAP" button to manipulate user touch input.
- **Mitigation Applied:**
  In [`MainActivity.kt`](../../android/app/src/main/kotlin/com/astra/agent/MainActivity.kt)'s `onCreate()`, systemic obscured-touch rejection is enabled:
  ```kotlin
  // OWASP MSTG-PLATFORM-9: reject touches when the screen is obscured by a transparent overlay
  window.decorView.filterTouchesWhenObscured = true
  ```
  Android OS automatically discards any touch interaction if a floating window is detected covering the ASTRA UI.

---

### C. [MITIGATED] CWE-200: Screenshot & Screen Sniffing Prevention (`android_prevent_screenshot`)
- **Severity:** 🔵 **INFO** (OWASP M2: Insecure Data Storage, MSTG-STORAGE-9)
- **Mitigation Applied:**
  In [`MainActivity.kt`](../../android/app/src/main/kotlin/com/astra/agent/MainActivity.kt), the window security flag is set:
  ```kotlin
  window.setFlags(
      WindowManager.LayoutParams.FLAG_SECURE,
      WindowManager.LayoutParams.FLAG_SECURE
  )
  ```
  Prevents screen recording, screenshots, and Recent Apps thumbnail capture.

---

### D. [MITIGATED] CWE-919: Root & Tamper Detection (`android_root_detection`)
- **Severity:** 🔵 **INFO** (OWASP M8: Code Tampering, MSTG-RESILIENCE-1)
- **Mitigation Applied:**
  The [`AstraIntegrityManager.kt`](../../android/app/src/main/kotlin/com/astra/agent/device/security/AstraIntegrityManager.kt) module actively checks for `su` binaries, `test-keys` build tags, Magisk, Xposed, and active debugger connections (`Debug.isDebuggerConnected()`).

---

### E. [VERIFIED] CWE-319: Cleartext Traffic Scoping (`android_manifest_domain_config_cleartext`)
- **Severity:** 🔵 **INFO** (OWASP M3: Insecure Communication, MASVS NETWORK-1)
- **Evaluation:**
  `network_security_config.xml` enforces `cleartextTrafficPermitted="false"` in `base-config`. Exceptions are granted only explicitly for emulator loopback IPs (`10.0.2.2`, `127.0.0.1`, `localhost`) for local integration testing purposes, and plain HTTP is never permitted for external domains or the Solana RPC.

---

## 4. Android Permission Analysis (Least-Privilege)

MobSF examines all permissions declared in `AndroidManifest.xml`:

| Permission | Android Category | Purpose & Justification | Evaluation Status |
| :--- | :---: | :--- | :---: |
| `android.permission.INTERNET` | Normal | Communication with the Solana RPC node, Jupiter aggregator API, and the ASTRA backend. | ✅ Minimal & required |
| `android.permission.ACCESS_NETWORK_STATE` | Normal | Active connection detection for automatic switching to DoH (DNS-over-HTTPS). | ✅ Safe |
| `android.permission.FOREGROUND_SERVICE` | Normal | Runs background monitoring for Alpha alerts and the Smart Money feed. | ✅ Compliant with Google Play policy |
| `android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION` | Dangerous | Optional local AI assistant feature for screen observation when explicitly granted by the user. | ✅ Protected by a consent dialog |

> [!NOTE]
> **No excessive permissions:** ASTRA does not request irrelevant dangerous permissions such as `READ_CONTACTS`, `ACCESS_FINE_LOCATION`, `READ_CALL_LOG`, `CAMERA`, or `READ_EXTERNAL_STORAGE`.

---

## 5. Analysis Artifact Summary

The MobSF scan reports are stored in several industry-standard formats:
1. **JSON Raw Report:** [`android/mobsf_final_report.json`](../../android/mobsf_final_report.json)
2. **Source-level Scan (mobsfscan):** [`android/mobsf_report_src.json`](../../android/mobsf_report_src.json)
3. **Static Scan Report:** [`android/mobsf_report.json`](../../android/mobsf_report.json)
4. **Release Binary APK:** `android/app/build/outputs/apk/release/app-release.apk` (22.4 MB, R8 minified & shrunk; built locally, not committed to the repo).

Back to [Testing & QA index](./README.md).
