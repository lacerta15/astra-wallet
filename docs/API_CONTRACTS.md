# ASTRA Master API Contracts & Protocol Specifications

This document defines the complete HTTP REST and WebSocket interface contracts for the ASTRA monorepo across the **Python FastAPI Backend** (port 8000) and the **TypeScript Solana Trading Service** (port 3001).

---

## 1. FastAPI Backend API (`http://localhost:8000/api/v1`)

### 1.1 Device Pairing & Authentication
- **`POST /api/v1/devices/pair`**
  - Consumes a 6-digit single-use pairing code and returns JWT credentials.
  - Body: `{ "pairing_code": "849201", "device_id": "poco-x6pro", "device_name": "POCO X6 Pro 5G", "model": "2311DRK48G", "os_version": "Android 15", "app_version": "1.0.0" }`
  - Response: `{ "device_id": "...", "status": "PAIRED", "access_token": "...", "refresh_token": "...", "ws_endpoint": "/ws/device" }`
- **`POST /api/v1/devices/pairing-codes`**
  - Generates a new 6-digit code with TTL (default 300s).
- **`POST /api/v1/auth/refresh`**
  - Issues a refreshed 15-minute access token.

### 1.2 On-Device Command Dispatch
- **`POST /api/v1/commands/dispatch`**
  - Body: `{ "device_id": "...", "action": "OPEN_APP"|"READ_SCREEN"|"TAP_ELEMENT"|"TYPE_TEXT"|"SWIPE"|"READ_NOTIFICATIONS"|"CAPTURE_SCREEN", "payload": { ... } }`
  - Enforces accessibility boundaries; password fields and financial signing screens are strictly blocked.
- **`GET /api/v1/commands/{command_id}`**
  - Returns correlated execution result (`SUCCESS`, `BLOCKED`, `FAILED`).

### 1.3 AI Agent Reasoning Core
- **`POST /api/v1/agent/chat`**
  - Multi-turn ReAct orchestration with provider fallback (Gemini -> Claude -> OpenAI -> Mock).
  - Body: `{ "query": "Audit BONK mint and quote swap 0.5 SOL", "device_id": "...", "provider": "gemini" }`
  - Response:
    ```json
    {
      "session_id": "sess_8f1b2c",
      "response": "BONK mint and freeze authorities are revoked. Best swap route prepared via Raydium CPMM.",
      "provider": "gemini",
      "model": "gemini-1.5-pro",
      "steps_count": 2,
      "steps": [
        {
          "iteration": 1,
          "tool_name": "crypto.get_token_info",
          "tool_arguments": {"mint": "DezXAZ8z..."},
          "policy_allowed": true,
          "skill_result": {"mintAuthority": null, "freezeAuthority": null}
        }
      ],
      "tokens": {"prompt": 450, "completion": 92, "total": 542},
      "latency_ms": 284.5
    }
    ```
- **`GET /api/v1/agent/skills`**
  - Lists all 16 registered allowlisted skills across device, crypto, trading, and automation categories.
- **`GET /api/v1/agent/providers`**
  - Returns provider availability and cumulative token usage counters.

### 1.4 Trading & Risk Gateway Bridge
- **`GET /api/v1/trading/status`**
  - Returns trading engine status, market data connectivity, wallet signer status, and kill switch state.
- **`POST /api/v1/trading/kill-switch`**
  - Body: `{ "active": true|false }`
  - Instantly revokes keypair signers and halts all trading operations.

### 1.5 Rule-Based Automation Engine
- **`POST /api/v1/automation/rules`**
  - Body: `{ "name": "...", "token_mint": "...", "token_symbol": "...", "trigger_type": "PRICE_ABOVE"|"PRICE_BELOW"|"VOLUME_SPIKE_PCT"|"SMART_MONEY_BUY", "threshold_value": 0.000040, "action_type": "NOTIFY_USER"|"QUEUE_APPROVAL"|"EXECUTE_SWAP", "action_payload": {} }`
- **`GET /api/v1/automation/rules`**
  - Lists active trigger rules with trigger counts and statuses.
- **`POST /api/v1/automation/rules/{rule_id}/evaluate`**
  - Evaluates live market conditions against the trigger condition.

### 1.6 Smart Money & Whale Tracking Bridge
- **`GET /api/v1/smart-money/wallets`**
  - Returns tracked wallets with labels and win-rates.
- **`POST /api/v1/smart-money/track`**
  - Registers a new high-conviction wallet to monitor.
- **`GET /api/v1/smart-money/activity`**
  - Returns real-time buy/sell trades executed by tracked wallets.

### 1.7 Cryptographic Chained Audit Trail
- **`GET /api/v1/audit/logs`**
  - Returns paginated audit events with event-type filtering.
- **`GET /api/v1/audit/verify`**
  - Walks the entire chain from Genesis block $H_0$ to head, mathematically validating SHA-256 hash chaining:
    ```json
    {
      "valid": true,
      "total_entries": 32,
      "error": null,
      "head_hash": "a4f89b...",
      "genesis_hash": "c19b02..."
    }
    ```

---

## 2. Solana Trading Service API (`http://localhost:3001/api/v1`)

### 2.1 System Health
- **`GET /api/v1/health`**
  - Returns Jupiter V2 API connectivity, RPC status, and kill switch state.

### 2.2 Market Data & Token Intelligence
- **`GET /api/v1/market/price?mint={mint}`**
  - Returns sub-second USD and SOL prices via Jupiter Price API V2.
- **`GET /api/v1/market/token/:mint`**
  - Direct Solana RPC deserialization of SPL Mint: verifies mint authority and freeze authority (detects unrenounced honeypots).
- **`GET /api/v1/market/holders/:mint`**
  - Inspects top 10 token accounts and computes holder concentration percentages (`top10Percentage > 50%` flag).

### 2.3 Jupiter Swap V2 Execution & Simulation
- **`POST /api/v1/swap/quote`**
  - Optimal routing quotes across DEX liquidity pools.
- **`POST /api/v1/swap/build`**
  - Constructs versioned transaction serialized in base64.
- **`POST /api/v1/swap/simulate`**
  - Pre-flight RPC simulation measuring compute units and logs prior to broadcast.
- **`POST /api/v1/swap/execute`**
  - Submits signed transaction to Solana network with risk policy enforcement and idempotency protection.

### 2.4 Risk Management Engine
- **`POST /api/v1/risk/kill-switch`**
  - Body: `{ "active": true|false }`
  - Immediately toggles emergency kill switch and manages keypair revocation.

### 2.5 Smart Money Tracking
- **`POST /api/v1/smart-money/track`**
  - Tracks a wallet (`tier`: `WHALE`, `KOL`, `SNIPER`, `SMART_MONEY`).
- **`DELETE /api/v1/smart-money/track/:address`**
  - Removes a tracked wallet.
- **`GET /api/v1/smart-money/wallets`**
  - Lists tracked wallets.
- **`GET /api/v1/smart-money/activity?limit=20`**
  - Normalized on-chain trades.
- **`POST /api/v1/smart-money/scan`**
  - Triggers on-chain signature scan via Solana RPC.

---

## 3. WebSocket Gateway Protocol (`/ws/device`)

The WebSocket connection operates over authenticated TLS/WSS.

### Inbound Frames (Device -> Server)
- **`HEARTBEAT`**: Periodic keepalive (every 15s) with battery, network type, free RAM, and latency.
- **`COMMAND_RESPONSE`**: Contains command result payload (`SUCCESS`, `BLOCKED`, `FAILED`).
- **`TELEMETRY`**: General device state frame.

### Outbound Frames (Server -> Device)
- **`CONNECTION_ACK`**: Issued immediately upon handshake confirmation.
- **`HEARTBEAT_ACK`**: Confirms heartbeat receipt with server timestamp.
- **`COMMAND_REQUEST`**: Dispatches on-device action requests to `DeviceCommandExecutor`.
- **`AUTOMATION_TRIGGER`**: Proactive push notification when a price/volume rule fires.
- **`SMART_MONEY_ALERT`**: Real-time copy-trade alert when a whale executes a buy/sell.
