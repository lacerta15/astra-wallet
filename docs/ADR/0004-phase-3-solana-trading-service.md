# ADR 0004: Phase 3 — Solana Trading Service & Token Intelligence Architecture

## Status
Accepted

## Context
ASTRA requires high-frequency decentralized token intelligence and swap execution on the Solana blockchain.
According to the Master Engineering Principles:
1. Provider Abstraction: Swap and market data capabilities must sit behind unified provider interfaces so external providers (e.g., Jupiter, Birdeye, Solana RPC) can be swapped or aggregated without modifying business logic.
2. Official & Modern Solana Tooling: Use modern Solana TypeScript tooling with typed RPC reads and robust transaction simulation.
3. Secure Signer Boundary: The LLM plans and analyzes; it never directly touches private keys. The trading service isolates key material behind strict spending caps and an instant revocation kill-switch.
4. Idempotent Execution & Real Audits: No fabricated transaction statuses. Every swap quote, simulation, and on-chain submission must produce an auditable trace with an idempotency key.

## Architecture

```
FastAPI Backend / External Clients
                │ HTTP REST
                ▼
      [ Trading Service API ]
                │
    ┌───────────┴───────────┐
    ▼                       ▼
[ Market Data Engine ]   [ Execution & Risk Engine ]
    │                       │
    ├── Jupiter Price V2    ├── Pre-flight RPC Simulation
    ├── Solana JSON RPC     ├── Spending Cap Guard (Daily / Per-Trade)
    ├── Cached Metadata     ├── Jupiter Swap API V2
    └── Conflict Detector   └── Isolated Keypair Signer Boundary
```

## Decisions

1. **Service Framework**:
   - TypeScript on Node.js using Express / Fastify with `zod` for request/response validation.
   - `@solana/web3.js` and modern Solana primitives for on-chain interaction.

2. **Market Data Provider Interface**:
   - `IMarketDataProvider` standardizes queries for token prices, metadata, liquidity, volume, pool information, and mint/freeze authority checks.
   - Multi-source conflict detection: If RPC token supply or liquidity reports differ materially from aggregators, data is flagged with `has_conflict = true`.

3. **Jupiter Swap API V2 Integration**:
   - Uses Jupiter Swap API V2 endpoints (`/quote`, `/swap`, `/swap-instructions`).
   - Idempotency key assigned to every quote-to-order pipeline.
   - Mandatory transaction simulation via Solana RPC before broadcast.

4. **Risk & Wallet Governance**:
   - Per-trade cap (e.g. 1.0 SOL default maximum).
   - Daily spending limit.
   - Emergency kill switch: Disables all outgoing transactions instantaneously.

