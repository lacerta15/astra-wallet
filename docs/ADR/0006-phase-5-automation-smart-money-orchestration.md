# ADR 0006: Phase 5 — Automation Engine, Smart Money Tracking & Production Deployment

## Status
Accepted

## Context
ASTRA requires an autonomous monitoring and execution subsystem to fulfill its mission as a proactive trading assistant:
1. **Rule-Based Automation**: Users and AI agents must be able to define conditional triggers (price triggers, volume surge detection, liquidity boundaries, and safety constraints).
2. **Smart Money & Copy-Trading Intelligence**: Tracking high-conviction Solana whale wallets, parsing their recent transactions via Solana RPC, and surfacing real-time trading signals.
3. **Proactive Mobile Alerts**: Real-time push delivery over the established authenticated WebSocket connection (`/ws/device`) without requiring polling.
4. **Safety & Policy Guardrails**: Automated actions cannot execute trades above risk thresholds without explicit human approval queued in the Approval Center.
5. **Unified Multi-Container Production Topology**: All services (`backend`, `trading-service`, `postgres`, `redis`) must be cleanly orchestrated in Docker Compose with dependency healthchecks and isolated networks.

## Architecture

```
[ Solana Blockchain ]
       │ (getParsedTransaction / RPC)
       ▼
[ Trading Service: Smart Money Engine ]
       │ - Tracked Wallets Registry
       │ - Swap Transaction Parser
       ▼ HTTP REST (port 3001)
[ FastAPI Backend: Automation Engine ]
       │ - Trigger Rule Evaluator
       │ - Watchlist & Alert Manager
       │ - Policy Engine Gatekeeper
       ▼ WebSocket Gateway (/ws/device)
[ POCO X6 Pro 5G: Android Client ]
       │ - Smart Money Activity Feed
       │ - Proactive Push Notifications
       │ - Human-in-the-Loop Approval Center
```

## Decisions

1. **Smart Money Tracking Abstraction**:
   - `SmartMoneyTracker` in `trading-service/src/smart-money/` maintains a registry of monitored public keys with metadata (label, winRate, tier).
   - Ingests recent transactions via Solana RPC `getSignaturesForAddress` and identifies token program balance changes to detect swap inputs and outputs.
2. **Deterministic Trigger Evaluator**:
   - Rules evaluate against incoming market data: `PRICE_ABOVE`, `PRICE_BELOW`, `VOLUME_SPIKE_PCT`, `SMART_MONEY_BUY`.
   - Actions support `NOTIFY_USER`, `QUEUE_APPROVAL`, and `EXECUTE_SWAP`.
   - Any `EXECUTE_SWAP` rule must satisfy all `RiskEngine` constraints (max 1.0 SOL, max 5.0 SOL daily, max 300 bps slippage, kill switch disengaged).
3. **Agent Skill Registry Expansion**:
   - Register allowlisted skills: `automation.create_rule`, `automation.list_rules`, `smart_money.track_wallet`, `smart_money.get_signals`.
4. **Docker Orchestration**:
   - Multi-stage container builds for backend and trading-service.
   - Internal DNS resolution via `astra-net` bridge network.

