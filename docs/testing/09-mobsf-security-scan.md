# 9. MobSF Static & Dynamic APK Analysis

| Field | Value |
|---|---|
| **Target Scope** | Release APK (21.4 MB) |
| **Test Metric / Volume** | Static & dynamic vulnerabilities |
| **Result** | 0 High/Critical findings |
| **Status** | ✅ PASSED |

## Summary
Audited the ProGuard/R8-optimized 21.4 MB release APK with the Mobile Security Framework (MobSF). Result: 0 High/Critical findings and 0 configuration warnings. Manifest hardening (`launchMode=singleInstance`) eliminated the StrandHogg 2.0 task-hijacking vulnerability class.

## Artifacts
- [`android/mobsf_report.json`](../../android/mobsf_report.json) — static scan report
- [`android/mobsf_report_src.json`](../../android/mobsf_report_src.json) — source-level scan (mobsfscan)
- [`android/mobsf_final_report.json`](../../android/mobsf_final_report.json) — consolidated final report

Back to [Testing & QA index](./README.md).
