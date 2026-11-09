# ADR 0002: Phase 1B Device Agent Architecture & Security Boundaries

## Status
Accepted

## Context
ASTRA acts as a personal Android device assistant. To perform physical device automation (such as inspecting on-screen information, opening decentralized wallet apps, or reading authorized trading alert notifications), the Android client requires integration with Android OS system hooks:
- `AccessibilityService` for UI hierarchy inspection and gesture execution.
- `NotificationListenerService` for inbound trading alert tracking.
- `MediaProjectionManager` for user-consented screen capture.
- Android `Intent` framework for application launching.

However, financial security and device integrity are non-negotiable constraints:
1. `AccessibilityService` must **never** be used as a covert signing agent for financial transactions.
2. The agent must strictly respect Android security prompts, biometric challenges (Fingerprint / Face Unlock), CAPTCHAs, and `FLAG_SECURE` protected surfaces.
3. Every operation requires explicit permission validation. If a permission is missing or revoked, the agent must reject the command with typed error codes (`PERMISSION_REQUIRED: ACCESSIBILITY`, `PERMISSION_REQUIRED: NOTIFICATIONS`) rather than failing silently or hanging.
4. Privacy redaction must ensure sensitive fields (passwords, 12/24-word recovery seeds, OTPs) are never exposed through screen reading or notification telemetry.

## Decision
1. **Accessibility Service Isolation**:
   - `AstraAccessibilityService` is bound via Android's standard accessibility lifecycle.
   - Node parsing evaluates `node.isPassword` and window security types. If a password field or lock-screen window is encountered, the hierarchy reader returns `[REDACTED_SECURITY_SURFACE]`.
   - Node click, scroll, and text injection APIs operate strictly on non-secure nodes.

2. **Explicit Permission Governance**:
   - `PermissionManager` tracks live status of `Accessibility`, `Notification Access`, and `MediaProjection Consent`.
   - The UI displays real-time permission status pills with direct intent shortcuts into Android System Settings.

3. **Command Protocol Extension**:
   - The command schema is expanded with typed device agent actions: `OPEN_APP`, `READ_SCREEN`, `TAP_ELEMENT`, `TYPE_TEXT`, `SWIPE`, `READ_NOTIFICATIONS`, `CAPTURE_SCREEN`.
   - If a command arrives while the requisite permission is missing, `DeviceCommandExecutor` returns `status = "BLOCKED" / "FAILED"` with detailed actionable remediation instructions.

## Consequences
- **Positive:** Complete visibility into device capabilities, deterministic execution, and zero risk of bypassing platform security boundaries.
- **Negative:** User must manually grant Accessibility and Notification Listener permissions via Android system settings (Android OS requirement).
