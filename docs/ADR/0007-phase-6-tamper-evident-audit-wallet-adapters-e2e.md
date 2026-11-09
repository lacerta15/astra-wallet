# ADR 0007: Phase 6 — Tamper-Evident Chained Audit Trail, Wallet Adapters & End-to-End Verification

## Status
Accepted

## Context
ASTRA's Master Engineering Specification requires:
1. **Auditable Financial Operations & Cryptographic Security**: Every tool execution, policy decision, approval, transaction preparation, and risk intervention must be immutably recorded in a tamper-evident audit trail (cryptographic hash chaining).
2. **Dual-Wallet Architecture**: Both external mobile wallets (Phantom, Solflare via deep-linking & Solana Mobile Wallet Adapter standards) and internal isolated Keystore signers must be supported with explicit signing boundaries.
3. **Comprehensive Verification**: End-to-end integration tests proving that all 3 monorepo pillars (Android device agent, FastAPI backend, and Solana trading service) function seamlessly under real-world trading workflows.

## Architecture

```
[ ASTRA Operations ]
  ├── Pairing & Auth
  ├── Policy Evaluations
  ├── ReAct Skill Invocations
  ├── Jupiter V2 Swaps
  └── Risk Interventions
         │
         ▼
[ Chained Audit Service ]
  ├── Genesis Block (H_0 = "ASTRA_GENESIS_CHAIN_0000000000000000")
  ├── H_n = SHA256(H_{n-1} + Sequence + Timestamp + Event + Actor + Payload)
  └── Cryptographic Chain Verifier (O(N) integrity walk)
         │
         ▼
[ Dual-Wallet Signer Boundary ]
  ├── Mode A: Internal Android Keystore Hardware Enclave
  └── Mode B: External Mobile Wallets (Phantom / Solflare via Intent & MWA)
```

## Decisions

1. **Tamper-Evident Chained Audit Log**:
   - Monotonically incrementing sequence numbers.
   - Each entry links to `prev_hash` and generates `curr_hash`.
   - `verify_chain_integrity()` recalculates every hash in sequence. Any mutation, truncation, or insertion breaks the chain immediately.
2. **External Wallet Intent & MWA Manager**:
   - `ExternalWalletManager` handles package detection and standard Solana Mobile Wallet Adapter URI schemes (`solana:`, `https://phantom.app/ul/v1/`).
   - Seamlessly integrates into `TradeTerminalScreen`.
3. **End-to-End Mission Verification**:
   - Automated integration test (`test_e2e_flow.py`) covering the complete multi-turn lifecycle: pairing -> connection -> automation trigger -> smart money event -> AI skill resolution -> kill switch toggle -> audit chain verification.

