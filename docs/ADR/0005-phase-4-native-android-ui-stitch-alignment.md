# ADR 0005: Phase 4 — Native Android UI & Google Stitch Design Alignment

## Status
Accepted

## Context
ASTRA requires a cohesive native Android user interface on Android 13-15 (POCO X6 Pro 5G) strictly aligned with the supplied Google Stitch design system.
According to the Master Specification:
1. "The UI must follow the supplied Google Stitch design references. Do not invent a different design system during implementation."
2. Key features: Home Dashboard, Trade Terminal, Discover (Meme Scanner), Agent Chat, Security Center, and Approval Center.
3. Strict Material 3 customization with ASTRA Glass OS palette:
   - Surface: `#11131a`
   - Surface Container: `#1d1f27`
   - Primary: `#cdbdff`
   - Primary Container: `#9a7bff`
   - Tertiary (Cyber Mint): `#51ddad`
   - Error: `#ffb4ab`
   - Outline Variant: `#494553`

## Architecture

```
                       [ MainActivity ]
                              │
                    [ AstraBottomNavigation ]
                              │
     ┌─────────────┬──────────┴──────────┬─────────────┐
     ▼             ▼                     ▼             ▼
[ Home ]       [ Trade ]            [ Discover ]   [ Agent Chat ]   [ Security ]
Portfolio      Dex Terminal         Meme Scanner   Autonomous Loop  Kill Switch
Bento Card     Jupiter V2 Quote     Trending Pairs Step Inspector   Daily Caps
Telemetry      Buy/Sell TP/SL       Audit Badges   Action Pills     Approvals
```

## Decisions

1. **Jetpack Compose Navigation**:
   - Bottom navigation bar with 5 primary destinations: `HOME`, `TRADE`, `DISCOVER`, `AGENT`, `SECURITY`.
   - Top Header with hardware telemetry (5G signal, latency in ms, battery, ASTRA OS 2.4 emblem).

2. **Trade Terminal**:
   - Interactive pair view (e.g. BONK/SOL, DezX...34Bv).
   - Real-time price display in USD & SOL.
   - Buy / Sell mode selector (Cyber Mint for Buy, Coral for Sell).
   - Quick amount selectors (`0.1 SOL`, `0.5 SOL`, `1.0 SOL`, `MAX`).
   - Slippage settings (`0.5%`, `1.0%`, `3.0%`).
   - TP / SL presets (+25% TP, -15% SL).

3. **Discover (Meme Scanner)**:
   - Live token cards with market cap, 24h volume, liquidity, and on-chain security badges (e.g., Mint Authority Revoked, Freeze Authority Revoked).
   - Category filters (New Pairs, Trending, Volume Spike, High Liq).

4. **Agent Chat**:
   - Conversation stream with real-time intent execution.
   - Visual step inspection showing allowlisted skill invocations, policy evaluations, and device action results.

5. **Security Center**:
   - Emergency Kill Switch 1-click trigger.
   - Spending cap dials (per-trade cap and 24h ceiling).
   - Hardware permission audit (Accessibility, Notification Listener, Screen Capture).

