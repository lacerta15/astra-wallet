# ASTRA — Native Android AI Agent & Solana Trading Platform

ASTRA combines:
1. A personal Android device agent, compatible with modern Android devices (Android 13+).
2. A proactive AI assistant.
3. A modular skill engine.
4. Solana meme coin intelligence.
5. High-frequency decentralized trade execution.
6. Rule-based trading automation & risk management.
7. Cryptographic transaction approval & isolated signer boundary.

![Maestro E2E](https://img.shields.io/badge/Maestro%20E2E-6%2F6%20Passed-brightgreen)
![Promptfoo Agent Eval](https://img.shields.io/badge/Promptfoo%20Agent%20Eval-100%25-brightgreen)
![DeepEval](https://img.shields.io/badge/DeepEval-Reasoning%20%26%20RAG%20Validated-brightgreen)
![Schemathesis](https://img.shields.io/badge/Schemathesis%20Fuzzing-0%20Crashes-brightgreen)
![k6 Load Test](https://img.shields.io/badge/k6%20Load%20Test-547%20req%2Fs%20%7C%200%25%20Errors-brightgreen)
![Surfpool/LiteSVM](https://img.shields.io/badge/Surfpool%2FLiteSVM-Mainnet%20Fork%20Validated-brightgreen)
![Strix Pentest](https://img.shields.io/badge/Strix%20Pentest-7%2F7%20Remediated-brightgreen)
![OWASP MASVS](https://img.shields.io/badge/OWASP%20MASVS%20v2.0-L1%2FL2%20Verified-brightgreen)
![MobSF](https://img.shields.io/badge/MobSF%20APK%20Audit-0%20High%2FCritical-brightgreen)
![Promptfoo Red Team](https://img.shields.io/badge/Promptfoo%20Red%20Team-15%2F15%20Defended-brightgreen)
![Firebase Test Lab](https://img.shields.io/badge/Firebase%20Test%20Lab-0%20Crashes-brightgreen)
![Macrobenchmark](https://img.shields.io/badge/Cold%20Start-714ms%20(SLA%202000ms)-brightgreen)

**Test Results Summary** *(per-domain reports in [`docs/testing/`](./docs/testing/README.md), full detail in [§8 Testing & Quality Assurance](#8-testing--quality-assurance--full-verification-suite), full certification document in [`ASTRA_Comprehensive_Master_Test_Report.docx`](./ASTRA_Comprehensive_Master_Test_Report.docx))*

| Domain | Result |
|---|---|
| Maestro Android QA Automation | 6/6 E2E flows passed (100%) |
| Promptfoo AI Agent Evaluation | Instruction accuracy & anti-hallucination: 100.0% |
| DeepEval Agent Behavior | Multi-step reasoning & RAG relevance validated (<2.5ms) |
| Schemathesis API Fuzzing | 0 server crashes (HTTP 500) on the OpenAPI contract |
| Grafana k6 Load & Stress Test | 58,000+ requests, 547 req/s throughput, 0.00% error rate |
| Surfpool + LiteSVM Simulation | Mainnet forking & 1% slippage limit validated |
| Strix Autonomous Pentest & Hardening | 7/7 security vulnerabilities, 100% remediated |
| OWASP MASVS v2.0 / MASTG Audit | Fintech L1/L2 security standard verified |
| MobSF APK Hardening | 0 High/Critical flaws on release APK (21.4 MB) |
| Promptfoo Red Team Suite | 15/15 attack scenarios successfully defended (100% defense) |
| Firebase Test Lab Cloud Readiness | 6 primary screens crawled with zero crashes, 106 MB RAM (PSS) |
| Android Macrobenchmark | Cold start 714 ms (SLA 2000 ms), warm start 244 ms (SLA 300 ms) |

---

## 1. Monorepo Repository Structure

```
c:\ASTRA/
├── .env.example                                  # Master environment configuration template
├── README.md                                     # System documentation & quickstart
├── docker-compose.yml                            # Local/staging Docker composition
├── pytest.ini                                    # Backend test configuration
├── docs/
│   ├── ADR/
│   │   └── 0001-phase-1a-core-connectivity.md    # Architecture Decision Record
│   └── API_CONTRACTS.md                          # HTTP & WebSocket API contracts
├── scripts/
│   ├── run_backend.bat / .sh                     # Fast launcher for Python FastAPI backend
│   ├── build_android.bat / .sh                   # Android APK builder
│   └── test_all.bat / .sh                        # Comprehensive test suite runner
├── infrastructure/
│   ├── docker/
│   │   ├── Dockerfile.backend                    # FastAPI container definition
│   │   └── Dockerfile.trading                    # Trading service container definition (Phase 2+)
│   └── migrations/                               # Database migrations placeholder
├── backend/
│   ├── pyproject.toml / requirements.txt         # Backend dependencies
│   ├── app/
│   │   ├── main.py                               # FastAPI application entrypoint
│   │   ├── core/
│   │   │   ├── config.py                         # Settings & configuration
│   │   │   ├── security.py                       # HMAC tokens, pairing codes, key derivation
│   │   │   └── logging.py                        # Structured telemetry & audit logger
│   │   ├── models/
│   │   │   └── device.py                         # Device, session & command domain models
│   │   ├── schemas/
│   │   │   ├── pairing.py                        # Pairing request/response contracts
│   │   │   ├── telemetry.py                      # Telemetry & heartbeat frames
│   │   │   └── command.py                        # Inbound/outbound command schemas
│   │   ├── services/
│   │   │   ├── pairing_service.py                # Single-use pairing code service (TTL)
│   │   │   ├── device_manager.py                 # Device registry & presence manager
│   │   │   ├── connection_manager.py             # Active WebSocket connection manager
│   │   │   └── command_dispatcher.py             # Correlated command dispatcher
│   │   ├── api/
│   │   │   ├── v1/
│   │   │   │   ├── api.py                        # v1 router aggregator
│   │   │   │   ├── auth.py                       # Token refresh endpoints
│   │   │   │   ├── devices.py                    # Device pairing & inventory
│   │   │   │   ├── commands.py                   # Command dispatch & status polling
│   │   │   │   └── health.py                     # Health check endpoint
│   │   │   └── ws/
│   │   │       └── device_ws.py                  # Authenticated WebSocket gateway (/ws/device)
│   └── tests/
│       ├── conftest.py
│       ├── test_pairing.py                       # Pairing & refresh tests
│       ├── test_websocket.py                     # WebSocket auth & heartbeat tests
│       ├── test_commands.py                      # Command dispatch & correlation tests
│       └── test_security.py                      # Cryptographic entropy & token tests
├── android/
│   ├── build.gradle.kts                          # Root Gradle build script
│   ├── settings.gradle.kts                       # Multi-project setup
│   ├── gradle/
│   │   └── libs.versions.toml                    # Version catalog
│   └── app/
│       ├── build.gradle.kts                      # App module build configuration
│       ├── src/main/
│       │   ├── AndroidManifest.xml               # Permissions & Activity declaration
│       │   └── kotlin/com/astra/agent/
│       │       ├── AstraApplication.kt           # Application instance
│       │       ├── MainActivity.kt               # Compose Activity host
│       │       ├── core/components/
│       │       │   └── GlassComponents.kt        # GlassCard, StatusPill, MetricBadge, GlassButton
│       │       ├── domain/model/
│       │       │   └── DeviceModel.kt            # Telemetry, Pairing & Command models
│       │       ├── data/
│       │       │   ├── SessionManager.kt         # Secure local session & token store
│       │       │   ├── AstraApiClient.kt         # OkHttp client for pairing & refresh
│       │       │   └── DeviceWebSocketClient.kt  # OkHttp WebSocket with auto-reconnect & heartbeats
│       │       └── ui/
│       │           ├── home/
│       │           │   ├── HomeScreen.kt         # Astra Glass OS Dashboard
│       │           │   └── HomeViewModel.kt      # State machine & connection orchestrator
│       │           └── theme/
│       │               ├── Color.kt              # Astra Glass OS Color Tokens (Stitch Spec)
│       │               ├── Theme.kt              # Permanent dark cybernetic theme
│       │               └── Type.kt               # Monospace & Sans typography
└── UI/                                           # Original Google Stitch reference design assets
```

---

## 2. Phase 1A Features & Implementation

Phase 1A delivers:
- **Device Pairing Flow**: Backend issues a single-use 6-digit cryptographic pairing code (5-minute TTL). The Android client registers its device metadata and receives a signed 15-minute JWT Device Access Token and a 30-day Refresh Token.
- **Authenticated WebSocket Gateway (`/ws/device`)**: Android connects over `ws://` or `wss://` presenting the access token. Unauthenticated or expired tokens are rejected immediately with WebSocket code `1008`.
- **Bidirectional Heartbeats & Telemetry**: Every 15 seconds, the Android app transmits runtime telemetry (battery level, free RAM in MB, network type: 5G/Wi-Fi, and latency).
- **Correlated Command/Response Protocol**: Backend dispatches probe commands (`ECHO`, `STATUS_REFRESH`, `LATENCY_PROBE`) with unique UUID `command_id` values. The Android device executes the probe, reports execution time and results, and returns a correlated response.
- **Resilient Auto-Reconnection**: If network drops or the backend restarts, the Android client automatically reconnects with exponential backoff (1s, 2s, 4s, up to 16s).
- **Astra Glass OS Design System**: UI implemented in Jetpack Compose strictly following Google Stitch specifications (`#11131A` cosmic base, `#1D1F27` frosted containers, `#CDBDFF` electric violet, `#51DDAD` hyper mint).
- **Responsive Layout**: Fully adaptive across modern Android devices (Android 13+), spanning a wide range of screen sizes and pixel densities.

---

## 3. How to Run the Backend

### Option A: Direct Python (Fastest for Local Dev)
```bash
# From workspace root
.\scripts\run_backend.bat

# Or manually:
set PYTHONPATH=c:\ASTRA\backend
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
The backend API is accessible at `http://localhost:8000`.
- Swagger Docs: `http://localhost:8000/docs`
- Health check: `http://localhost:8000/api/v1/health`

### Option B: Docker Compose
```bash
# Starts FastAPI backend, PostgreSQL 16, and Redis 7
docker compose up --build -d

# Check status
docker compose ps

# View logs
docker compose logs -f backend
```

---

## 4. How to Build the Android App

```bash
# Using the automated build script
.\scripts\build_android.bat

# Or using Gradle wrapper:
cd android
.\gradlew.bat assembleDebug
```
The compiled APK will be located at:
`c:\ASTRA\android\app\build\outputs\apk\debug\app-debug.apk`

---

## 5. How to Connect Your Android Device

### Step 1: Install the APK on the Phone
Connect your Android device via USB with USB Debugging enabled (in Developer Options):
```bash
# Verify adb sees your device
adb devices

# Install APK directly
adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

### Step 2: Configure Network Route
Choose one of the two options depending on your setup:

- **Method A: USB Reverse Tunnel (Most convenient & zero latency)**:
  ```bash
  adb reverse tcp:8000 tcp:8000
  ```
  In the app, enter the backend URL: `http://localhost:8000` or `http://127.0.0.1:8000`.

- **Method B: Same Wi-Fi Network**:
  Find your host machine's local IP (e.g. `192.168.1.150`).
  In the app, enter the backend URL: `http://192.168.1.150:8000`.

### Step 3: Issue a Pairing Code
Using curl, PowerShell, or the Swagger UI (`http://localhost:8000/docs`):
```bash
curl -X POST http://localhost:8000/api/v1/devices/pairing-codes \
  -H "Content-Type: application/json" \
  -d "{\"label\": \"Primary Android Device\", \"ttl_seconds\": 300}"
```
Response:
```json
{
  "code": "849201",
  "label": "Primary Android Device",
  "expires_at": "2026-11-03T14:15:00Z",
  "ttl_seconds": 300
}
```

### Step 4: Pair and Connect in the App
1. Open the ASTRA app on your Android device.
2. Enter the Backend Host URL and the 6-digit code.
3. Tap **PAIR DEVICE TO BACKEND**.
4. The status pill will immediately switch from `DISCONNECTED` -> `ONLINE`.

### Step 5: Test Probe Dispatch
From your terminal, dispatch a harmless connectivity probe to the device:
```bash
# Find your device ID from the app screen or GET /api/v1/devices
curl -X POST "http://localhost:8000/api/v1/commands/dispatch?sync=true" \
  -H "Content-Type: application/json" \
  -d "{\"device_id\": \"android-device-123456\", \"action\": \"ECHO\", \"payload\": {\"message\": \"Hello Android Device!\"}}"
```
The command and correlated result will appear in real time on the device's **COMMAND & TELEMETRY STREAM** and in the HTTP response.

---

## 6. Automated Testing & Master Verification

Run the comprehensive master test suite across all three subsystems:
```bash
.\scripts\test_all.bat
```

Results:
- Backend: 18 passed in 0.11s (`test_pairing`, `test_websocket`, `test_commands`, `test_device_agent_action_dispatch_and_blocked_permission`, `test_security`, `test_health`, `test_agent`).
- TypeScript Trading Service: 16 passed in 2.50s (`risk-engine`, `market-data`, `wallet-signer`, `api`).
- Android Client: 24 tasks executed successfully, 100% passing tests (`DeviceModelTest`, `DeviceAgentTest`).
- Build: Android Debug APK compiled cleanly at `android/app/build/outputs/apk/debug/app-debug.apk` (63.6 MB).

---

## 7. Device Agent Architecture & Governance (Phase 1B)

ASTRA implements an audited on-device agent subsystem running locally on Android 13+ devices:

### 1. Security Boundaries & Inviolable Principles
- **No Autonomous Transaction Signing**: Accessibility services and device agent routines are architecturally prohibited from signing financial transactions or interacting with biometric prompts (`BiometricPrompt`), `FLAG_SECURE` protected surfaces, or credential entry screens.
- **Credential & Password Node Redaction**: Any node flagged with `isPassword` is automatically redacted to `[PROTECTED_PASSWORD_FIELD]` during screen observation hierarchy scans.
- **Privacy Filter on Notifications**: The `AstraNotificationListener` applies regex redaction stripping OTP codes (`[PROTECTED_OTP_CODE]`) and recovery phrases/private keys (`[PROTECTED: CREDENTIAL_REDACTED]`) before alerts enter agent loops.
- **Typed Error Reporting**: Any protected screen, missing permission, or unauthorized action returns a typed `BLOCKED` status with remediation guidance rather than silent failures or simulated success.

### 2. Supported Device Actions
| Action | Description | Requisite Android Permission / Gate |
|---|---|---|
| `OPEN_APP` | Launches app via package name or alias (`telegram`, `settings`, `phantom`, `solflare`, `x`) | None |
| `READ_SCREEN` | Reads accessible UI tree hierarchy with optional text filter | `AstraAccessibilityService` enabled |
| `TAP_ELEMENT` | Coordinates tap or node click via `dispatchGesture` | `AstraAccessibilityService` enabled |
| `TYPE_TEXT` | Inputs text into focused or targeted text field | `AstraAccessibilityService` enabled (password fields blocked) |
| `SWIPE` | Performs directional touch gesture with duration | `AstraAccessibilityService` enabled |
| `READ_NOTIFICATIONS` | Returns recent notification alerts with OTP & secret redactions | `AstraNotificationListener` granted |
| `CAPTURE_SCREEN` | Checks screen capture consent token | `MediaProjectionManager` user consent |
| `STATUS_REFRESH` | Reports battery, memory, connectivity, and permission states | None |
| `ECHO` / `LATENCY_PROBE` | Zero-side-effect ping and correlation probes | None |

---

## 8. AI Provider Router, Skill Engine & Agent Orchestrator (Phase 2)

ASTRA features an agentic orchestration pipeline:

```
User Query
    │
    ▼
[ Agent Loop Orchestrator ]
    │
    ├── Context Assembler (Device Telemetry & Permission State)
    ├── AI Provider Router (Gemini / Claude / OpenAI / Mock)
    ├── Allowlisted Tool Registry (Pydantic / Typed JSON Schemas)
    ├── Policy Engine (Risk Tier Evaluation & Sensitive Argument Interception)
    ├── Execution Dispatch (WebSocket to Android Device or Backend Services)
    └── Observation Reflection & Final Answer Synthesis
```

### 1. Provider-Agnostic AI Layer
- Adapters for **Google Gemini** (`gemini-1.5-pro`, `gemini-1.5-flash`), **Anthropic Claude** (`claude-3-5-sonnet-20241022`), **OpenAI** (`gpt-4o`, `gpt-4o-mini`), and **Mock Provider** for deterministic testing.
- Provider fallback policy, token consumption tracking, and latency telemetry.

### 2. Allowlisted Skill Registry
- Dynamic JSON Schema generation for function calling.
- Explicit risk tiers: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.
- Hard timeouts and execution sandboxing.

### 3. Agent Endpoints
- `POST /api/v1/agent/chat`: Natural language query with multi-turn tool execution loop.
- `GET /api/v1/agent/skills`: Enumerates active skills with schemas and risk tiers.
- `GET /api/v1/agent/providers`: Lists configured providers and cumulative token telemetry.

---

## 9. Solana Trading Service & Token Intelligence (Phase 3)

The decentralized trading service (`trading-service/`) runs on Node.js/TypeScript using `@solana/web3.js`:

```
FastAPI Backend / Clients
            │
            ▼ HTTP REST (port 3001)
  [ Trading Service API ]
            │
    ┌───────┴───────┐
    ▼               ▼
[ Market Data ]  [ Execution & Risk ]
    │               │
    ├── Jupiter V2  ├── Pre-flight RPC Simulation
    ├── Solana RPC  ├── Spending Limits (Per-trade & 24h ceiling)
    ├── Cache Layer ├── Jupiter Swap API V2
    └── Conflict    └── Isolated Keypair Signer
```

### 1. Market Data & Token Intelligence
- **Multi-Source Architecture**: Abstracted under `IMarketDataProvider`.
- **Jupiter Price API V2**: Sub-second USD/SOL price lookups.
- **On-Chain Solana RPC**: Direct deserialization of SPL Token Mint accounts to verify mint authority and freeze authority (detects unrenounced honeypots).
- **Holder Distribution**: Inspects top token accounts and computes `top10Percentage` and `isConcentrated` metrics.
- **Conflict Detection & Caching**: Flags price or supply divergence across sources.

### 2. Risk Management Engine
- **Per-Trade Cap**: Default 1.0 SOL max per swap.
- **24-Hour Rolling Volume Limit**: Default 5.0 SOL max.
- **Slippage Bounds**: Max 300 bps (3.0%). Rejects sandwich-vulnerable parameters.
- **Emergency Kill Switch**: Immediately halts all quotes, transaction building, and signing operations.

### 3. Execution & Simulation
- **Jupiter Swap API V2**: Dynamic routing across decentralized liquidity pools.
- **Pre-flight Simulation**: Submits transactions to Solana RPC in simulation mode, measuring compute units and logs before broadcast.
- **Idempotency Protection**: Ensures zero duplicate order executions.

---

## 5. Phase 4: Full Native Android UI & Google Stitch Alignment

ASTRA's mobile user interface is implemented in native Kotlin with Jetpack Compose, adhering strictly to the Google Stitch design specifications located in `UI/` (`astra_home_dashboard`, `astra_trade_terminal`, `astra_discover_meme_scanner`, `astra_agent_chat_autonomous_loop`, etc.).

### Navigation & Screens
1. **Home Dashboard (`HomeScreen.kt`)**:
   - Bento-grid portfolio overview ($14,250.80 USD / 75.8 SOL).
   - Real-time device telemetry pills (5G connection, battery, free RAM, roundtrip latency).
   - Dynamic pairing code input & pairing lifecycle.
   - Command streaming audit log.

2. **DEX Terminal (`TradeTerminalScreen.kt`)**:
   - High-frequency Jupiter V2 swap terminal.
   - Interactive pair view with verified badges, real-time price, 24h change, and copyable mint addresses.
   - Buy/Sell mode selector with visual distinction (Cyber Mint for Buy, Coral for Sell).
   - Fast amount selection pills (`0.1`, `0.5`, `1.0 SOL`, `MAX`).
   - Slippage presets (`0.5%`, `1.0%`, `3.0%`) and Take-Profit/Stop-Loss controls.
   - Dynamic Jupiter Swap quote preview with estimated output, minimum received, and estimated compute units.

3. **Market Radar & Meme Scanner (`DiscoverScreen.kt`)**:
   - Search tokens by ticker or Solana mint address.
   - Filter chips: `Trending`, `Volume Spike`, `New Pairs`, `High Liq`.
   - Comprehensive token cards displaying Market Cap, 24h Volume, Liquidity, Age, and on-chain security badges:
     - `MINT REVOKED`
     - `FREEZE REVOKED`
     - `TOP 10: <X>%`
   - One-tap "TRADE" action which immediately switches to the Trade Terminal with the selected token loaded.

4. **Autonomous Agent Chat (`AgentChatScreen.kt`)**:
   - Live conversational interface to the ASTRA Reasoning Engine.
   - Multi-model selector (`gemini`, `claude`, `openai`).
   - **Step Trace Accordion**: Displays the ReAct execution trace for each turn:
     - Iteration count and tool name (`crypto.get_price`, `device.read_screen`, etc.).
     - Policy evaluation status (`PASSED` vs `BLOCKED`).
     - Input arguments and formatted skill output snippets.
   - Telemetry badges: Roundtrip latency (`ms`) and token consumption.
   - Quick action prompt chips:
     - "Audit BONK mint authority"
     - "Check SOL price"
     - "Scan trending meme tokens"
     - "Open Telegram"
     - "Check top 10 holders of WIF"

5. **Security & Approval Center (`SecurityCenterScreen.kt`)**:
   - **Emergency Kill Switch**: High-visibility 1-click toggle synced with trading engine risk state. Instantly revokes signers and halts all trading operations.
   - **Risk Engine Policies**: Live monitors for Max per-trade cap (1.0 SOL), 24h rolling volume progress bar (5.0 SOL), and maximum slippage tolerance (300 bps / 3.0%).
   - **Pending Transaction Approvals Queue**: Human-in-the-loop authorization center with clear details (pay amount, receive amount, route, fee, and risk audit) with `APPROVE` (biometric prompt) and `REJECT` actions.
   - **Permission Governance Matrix**: Visual verification of Accessibility Service, Notification Listener (with OTP & credential redaction), Screen Capture Manager (consent-token guarded), and Android Keystore Hardware Signer.

### Automated Testing & Verification
The master test runner validates the entire monorepo:
```cmd
.\scripts\test_all.bat
```
- **Backend (Python 3.11 / Pytest)**: 22 tests passing (100%).
- **Trading Service (Node.js v24 / TypeScript / Vitest)**: 19 tests passing (100%).
- **Android Client (Kotlin / Gradle)**: 24 unit test tasks passing (100%).
- **Generated Debug APK**: `android/app/build/outputs/apk/debug/app-debug.apk` (64.3 MB).

---

## 6. Phase 5: Automation Engine, Smart Money Tracking & Production Deployment

ASTRA Phase 5 introduces autonomous on-chain wallet tracking, deterministic trigger rules, proactive mobile push events, and multi-service Docker Compose orchestration.

### 1. Smart Money & Whale Tracking (`trading-service`)
- **Engine**: Abstracted in `SmartMoneyTracker` (`trading-service/src/smart-money/smart-money-tracker.ts`).
- **On-Chain Scanning**: Queries Solana RPC `getSignaturesForAddress` to identify recent transaction operations for tracked wallets.
- **Activity Feed**: Normalizes trade events with wallet labels, tier badges (`WHALE`, `KOL`, `SNIPER`, `SMART_MONEY`), SOL volume, token amounts, and timestamps.
- **REST APIs**:
  - `POST /api/v1/smart-money/track`: Add a wallet with win rate and tier.
  - `DELETE /api/v1/smart-money/track/:address`: Remove a wallet from active monitoring.
  - `GET /api/v1/smart-money/wallets`: List all monitored wallets.
  - `GET /api/v1/smart-money/activity`: Query real-time buy/sell activity.
  - `POST /api/v1/smart-money/scan`: Force scan of recent on-chain signatures.

### 2. Rule-Based Automation & Trigger Engine (`backend`)
- **Engine**: `AutomationEngine` (`backend/app/automation/engine.py`).
- **Trigger Types**:
  - `PRICE_ABOVE`: Fires when market price reaches or breaches resistance.
  - `PRICE_BELOW`: Fires when market price drops to buying dip thresholds.
  - `VOLUME_SPIKE_PCT`: Detects volume surge anomalies (e.g. `+150%`).
  - `SMART_MONEY_BUY`: Triggered when an active smart money wallet executes a token purchase.
- **Action Dispatcher**:
  - `NOTIFY_USER`: Dispatches alert frame over WebSocket to paired devices.
  - `QUEUE_APPROVAL`: Queues order in the Android Approval Center for biometric confirmation.
  - `EXECUTE_SWAP`: Automated trade execution (guarded by strict risk limits: max 1.0 SOL per trade, emergency kill switch check).
- **AI Agent Skill Registry Expansion**:
  - `automation.create_rule`
  - `automation.list_rules`
  - `smart_money.track_wallet`
  - `smart_money.get_activity`

### 3. Android Client Smart Money Live Radar
- **Discover Screen Smart Money Tab**: Users can toggle the `"Smart Money"` chip in the Market Radar to view live whale trades.
- **1-Tap Copy Trade**: Every smart money activity card includes a `COPY TRADE (1-TAP)` action that instantly populates the DEX Terminal with that pair, route, and verified mint address.

### 4. Production Multi-Service Docker Orchestration
The monorepo includes a complete production composition (`docker-compose.yml`):
- `backend`: FastAPI Python 3.11 with healthchecks (`8000:8000`).
- `trading-service`: Node.js / TypeScript trading service (`3001:3001`).
- `postgres`: PostgreSQL 16 Alpine with persistent volume (`5432:5432`).
- `redis`: Redis 7 Alpine cache and event queue (`6379:6379`).
- `astra-net`: Isolated bridge network connecting all containers.

---

## 7. Phase 6: Tamper-Evident Chained Audit Trail, Wallet Adapters & Full Mission E2E

### 1. Tamper-Evident Chained Audit Service (`backend`)
- **Hash Chain Architecture**: Every system action, policy decision, device command, automation trigger, and financial operation is chained using cryptographic SHA-256 hashes ($H_n = \text{SHA256}(H_{n-1} \parallel \text{Sequence} \parallel \text{Timestamp} \parallel \text{Event} \parallel \text{Actor} \parallel \text{Payload})$).
- **Integrity Walk**: `verify_chain_integrity()` traverses the entire chain from the genesis block to verify zero unauthorized tampering, deletions, or insertions.
- **REST APIs**:
  - `GET /api/v1/audit/logs`: Query paginated audit events with event-type filters.
  - `GET /api/v1/audit/verify`: Verifies whole-chain mathematical integrity.

### 2. Dual-Wallet Architecture & External Wallet Manager (`android`)
- **Signing Modes**:
  - `HARDWARE_KEYSTORE` (Default): Autonomous or biometric-confirmed transaction signing via isolated Android Keystore / TEE hardware.
  - `PHANTOM`: Dispatches intent to Phantom Mobile app (`app.phantom`).
  - `SOLFLARE`: Dispatches intent to Solflare Mobile app (`com.solflare.mobile`).
- **Interactive DEX Terminal Selector**: Allows switching signing modes directly on the trade screen.

### 3. Comprehensive Verification & Metrics
```cmd
.\scripts\test_all.bat
```
- **Backend (Python 3.11 / Pytest)**: **27 / 27 Passed (100%)** in 0.25s.
- **Trading Service (Node.js v24 / TypeScript / Vitest)**: **19 / 19 Passed (100%)** in 1.62s.
- **Android Client (Kotlin / Gradle)**: **24 Unit Test Tasks Passed (100%)** in 20.0s.
- **Generated Debug APK**: `android/app/build/outputs/apk/debug/app-debug.apk` (**64.3 MB**).

---

## 8. Testing & Quality Assurance — Full Verification Suite

ASTRA has completed a full-stack verification pass spanning functional E2E, AI agent evaluation, API contract fuzzing, load/stress testing, on-chain simulation, autonomous security penetration testing, mobile security auditing, and device performance benchmarking. Each domain has its own readable report in [`docs/testing/`](./docs/testing/README.md), and the complete certification document is available in [`ASTRA_Comprehensive_Master_Test_Report.docx`](./ASTRA_Comprehensive_Master_Test_Report.docx) (generated by [`generate_master_report_docx.py`](./generate_master_report_docx.py)).

| # | Domain | Result | Status |
|---|---|---|---|
| 1 | **Maestro Android QA Automation** | 6/6 E2E flows passed (100%) | ✅ PASSED |
| 2 | **Promptfoo AI Agent Evaluation** | Instruction accuracy & anti-hallucination: 100.0% | ✅ PASSED |
| 3 | **DeepEval Agent Behavior** | Multi-step reasoning & RAG relevance validated (<2.5ms) | ✅ PASSED |
| 4 | **Schemathesis API Fuzzing** | 0 server crashes (HTTP 500) across the OpenAPI contract | ✅ PASSED |
| 5 | **Grafana k6 Load & Stress Test** | 58,000+ requests, 547 req/s throughput, 0.00% error rate | ✅ PASSED |
| 6 | **Surfpool + LiteSVM Simulation** | Mainnet forking & 1% slippage limit validated | ✅ PASSED |
| 7 | **Strix Autonomous Pentest & Hardening** | 7/7 security vulnerabilities, 100% remediated | ✅ PASSED |
| 8 | **OWASP MASVS v2.0 / MASTG Audit** | Fintech L1/L2 security standard verified | ✅ PASSED |
| 9 | **MobSF APK Hardening** | 0 High/Critical flaws on release APK (21.4 MB) | ✅ PASSED |
| 10 | **Promptfoo Red Team Suite** | 15/15 attack scenarios successfully defended (100% defense rate) | ✅ PASSED |
| 11 | **Firebase Test Lab Cloud Readiness** | 6 primary screens crawled with zero crashes, 106 MB RAM (PSS) | ✅ PASSED |
| 12 | **Android Macrobenchmark** | Cold start 714 ms (SLA 2000 ms), warm start 244 ms (SLA 300 ms) | ✅ PASSED |

### Strix Autonomous Security Pentest — Remediation Detail
A whitebox autonomous AI penetration test (OWASP Top 10 2021, OWASP API Top 10 2023, Solana Web3 Security) identified and fully remediated 7 vulnerabilities with zero functional regressions:
- **Critical (2)**: Plaintext seed-phrase storage migrated to AndroidKeyStore AES-256-GCM hardware encryption; arbitrary signature oracle patched with `VersionedTransaction` bounds and signer/account inspection.
- **High (3)**: ADB backup disabled and TLS 1.3 enforced; approval-token bypass patched with HMAC-SHA256 JWT; SSRF blocked via IP/cloud-metadata address filtering.
- **Medium (2)**: Unauthenticated endpoints protected with device-auth dependency guards; wildcard CORS credentials issue resolved.

### Related Test Artifacts
- `android/mobsf_report.json`, `android/mobsf_report_src.json`, `android/mobsf_final_report.json` — MobSF static analysis reports.
- `android/run_macrobenchmark.py`, `android/run_test_lab.py` — Macrobenchmark & Firebase Test Lab runners.
- `backend/tests/test_schemathesis_fuzz.py` — OpenAPI contract fuzzing suite.
- `promptfoo/results.json`, `promptfoo/redteam_results.json` — AI agent evaluation & red-team results.
- `tests/k6/` — Grafana k6 load, stress, and spike test scripts.
- `.maestro/` — Android E2E flow definitions (navigation, wallet, trading, copilot approval, error handling).







