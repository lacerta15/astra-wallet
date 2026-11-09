# ADR 0001: Phase 1A Core Connectivity Architecture

## Status
Accepted

## Context
ASTRA operates as a native Android AI agent running on devices like the POCO X6 Pro 5G (Android 14/15) in tandem with a RHEL 9.4 backend infrastructure. Before introducing complex Solana trading workflows, autonomous execution loops, or sensitive wallet signing boundaries, the system requires an auditable, secure, and resilient communication channel between the Android client and the backend.

The connection must satisfy the following constraints:
1. Device identity must be hardware-bound and securely paired via single-use, short-lived verification codes.
2. The communication protocol over public networks must use TLS/WSS with ephemeral session tokens (JWT/HMAC with rotation).
3. The backend must never expose unauthenticated public endpoints.
4. All commands dispatched from backend to device must carry an immutable `correlation_id` and strict timeout constraints to ensure idempotency and auditability.
5. In the event of network disruption, the Android client must automatically recover without state corruption.

## Decision
1. **Device Pairing Flow**:
   - The backend exposes an administrative pairing request endpoint generating a cryptographically secure 6-digit numeric pairing code with a 5-minute TTL.
   - The Android client transmits its unique device identifier, manufacturer/model metadata, and hardware fingerprint alongside the code.
   - Upon successful verification, the backend issues an Ed25519/HMAC signed Device Access Token (15-minute expiration) and a high-entropy Refresh Token.

2. **WebSocket Gateway (`/ws/device`)**:
   - Android establishes a persistent WSS connection passing the Device Access Token as query parameter or header.
   - A bidirectional frame protocol with typed schemas (`HEARTBEAT`, `STATUS_REPORT`, `COMMAND_REQUEST`, `COMMAND_RESPONSE`) is enforced.
   - Ping/Pong heartbeats run on a 15-second interval, capturing device telemetry (battery level, available RAM, network state, latency).

3. **Command & Response Lifecycle**:
   - The backend assigns a UUID `command_id` to every command dispatched.
   - The device processes the command, evaluates permissions, and sends back a `COMMAND_RESPONSE` carrying the matching `correlation_id`, execution status (`SUCCESS`, `FAILED`, `REJECTED`), and response payload.
   - Phase 1A implements safe, non-destructive probe commands (`ECHO`, `STATUS_REFRESH`, `LATENCY_PROBE`).

## Consequences
- **Positive**: Complete separation between control plane and device execution. Strong audit trail from day one. Prevents unauthorized device attachment.
- **Negative**: Adds initial overhead of token refresh and pairing handshakes compared to raw unauthenticated sockets.

