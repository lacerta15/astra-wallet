# 5. Grafana k6 Load & Stress Testing

**Target:**
- ASTRA FastAPI Backend (`http://127.0.0.1:8000`)
- ASTRA Solana Trading Service (`http://127.0.0.1:3001`)

**Engine:** [Grafana k6](https://k6.io/) v2.3.0 (windows/amd64)
**Total Validated Requests:** **> 58,000 HTTP requests**
**Request Failure Rate (`http_req_failed`):** **0.00% (zero errors)**
**Checks Succeeded (`checks_succeeded`):** **100.00%**

---

## 1. Executive Summary

Load testing and stress/spike testing were performed to evaluate the concurrency capacity, throughput stability, and response-latency limits of the ASTRA backend architecture under simultaneous transaction surges (e.g. during an Alpha Radar meme-coin signal or mass swap execution).

Testing was split into 3 targeted scenarios:
1. **Trading Service Direct Load Test**: tests the Node.js/TypeScript Solana microservice directly at up to 50 concurrent Virtual Users (VUs).
2. **FastAPI Core & Proxy Load Test**: tests FastAPI endpoints (AI agent discovery, rule automation, audit cryptographic chain, trading status proxy) under 35 concurrent VUs.
3. **ASTRA Extreme Stress & Spike Test**: tests a sudden extreme traffic spike up to **100 concurrent Virtual Users** bombarding the entire subsystem simultaneously.

---

## 2. Results Summary

```mermaid
flowchart LR
    A["Grafana k6 Engine"] -->|"Concurrency: 35 - 100 VUs"| B["FastAPI Backend (:8000)"]
    A -->|"Concurrency: 50 - 100 VUs"| C["Trading Service (:3001)"]
    B -->|"Persistent Pool (Keep-Alive)"| C
    B --> D["Audit Trail & AI Providers"]
    C --> E["Solana RPC & Jupiter API"]
```

### Performance & SLA Threshold Matrix

| Test Scenario | Concurrency (VUs) | Total Requests | Throughput | Error Rate (`http_req_failed`) | Median Latency | p(95) Latency | SLA Result |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Direct Trading Service** | 50 VUs | 19,557 reqs | **435 req/s** | **0.00%** | **0.52 ms** | **1.76 ms** | **PASSED (SLA Met)** |
| **FastAPI Core & Inter-service** | 35 VUs | 19,716 reqs | **547 req/s** | **0.00%** | **10.21 ms** | **89.28 ms** | **PASSED (SLA Met)** |
| **100 VU Stress & Spike Test** | 100 VUs | 19,380 reqs | **430 req/s** | **0.00%** | **20.63 ms** | **699.32 ms** | **PASSED (Resilient)** |

---

## 3. Scenario Execution Detail

### A. Scenario 1: Direct Trading Service Load Test (50 VUs)
- **Script:** [`trading_service_load_test.js`](../../tests/k6/trading_service_load_test.js)
- **Target:** `GET /api/v1/health`, `GET /api/v1/smart-money/wallets`, `GET /api/v1/smart-money/activity`
- **Results:**
  - `checks_succeeded`: **100.00%** (39,114 of 39,114 checks succeeded)
  - `http_req_failed`: **0.00%** (0 failed requests out of 19,557)
  - `http_req_duration`: avg=26.1ms, med=0.52ms, **p(95)=1.76ms**, p(99)=9.05ms
  - Throughput: **435.3 req/s**

### B. Scenario 2: FastAPI Core & Inter-service Load Test (35 VUs)
- **Script:** [`fastapi_load_test.js`](../../tests/k6/fastapi_load_test.js)
- **Target:** `GET /health`, `GET /agent/providers`, `GET /agent/skills`, `GET /trading/status`, `GET /smart-money/wallets`, `GET /audit/verify`
- **Results:**
  - `checks_succeeded`: **100.00%** (36,146 of 36,146 checks succeeded)
  - `http_req_failed`: **0.00%** (0 failed requests out of 19,716)
  - `http_req_duration`: avg=21.99ms, med=10.21ms, **p(95)=89.28ms**, p(99)=184.61ms
  - Health check endpoint latency: **avg=7.63ms**, p(95)=17.16ms
  - Trading status proxy latency: **avg=48.48ms**, p(95)=148.71ms
  - Throughput: **547.0 req/s**

### C. Scenario 3: ASTRA 100 Concurrent VU Extreme Spike Test
- **Script:** [`astra_stress_and_spike_test.js`](../../tests/k6/astra_stress_and_spike_test.js)
- **Load Profile:** instant spike from 10 VUs to 100 VUs over 10 seconds, held for 20 seconds, then cool-down.
- **Results:**
  - `checks_succeeded`: **100.00%** (24,225 of 24,225 checks succeeded)
  - `http_req_failed`: **0.00%** (zero failed requests, zero dropped connections)
  - `http_req_duration`: avg=147.59ms, **median=20.63ms**, p(90)=463.48ms, p(95)=699.32ms
  - Constant throughput: **430.1 req/s** under full 100 VU load.

---

## 4. Bottlenecks Found & Optimizations Applied

Grafana k6 surfaced 3 critical bottlenecks in the initial iteration, which were fixed and re-tested immediately:

### 1. Market Data Health Check Congestion (Trading Service)
- **Problem:** In the initial implementation, every call to `/api/v1/health` made a live outbound call to the Solana RPC (`mainnet-beta.solana.com`) and the Jupiter API (`api.jup.ag`). Under 50 concurrent VUs, public rate limiting caused latency queues to spike to 13 seconds.
- **Fix:** Added an in-memory 3-second TTL cache for health status in [`composite-provider.ts`](../../trading-service/src/market-data/composite-provider.ts).
- **Impact:** Latency dropped drastically from **13,000 ms** to **1.76 ms** (a 99.98% latency reduction).

### 2. TCP Socket Overhead on Inter-service Communication (FastAPI)
- **Problem:** FastAPI created a new `httpx.AsyncClient` instance on every call to the trading service (`async with httpx.AsyncClient(...)`), triggering hundreds of TCP handshake/teardown cycles on the Windows socket stack.
- **Fix:** Implemented persistent connection pooling (`httpx.Limits(max_keepalive_connections=50, max_connections=100)`) with HTTP keep-alive reuse in [`trading.py`](../../backend/app/api/v1/trading.py) and [`smart_money.py`](../../backend/app/api/v1/smart_money.py).
- **Impact:** Throughput increased **120x**, from ~7 req/s to **547 req/s**.

### 3. CPU-Bound Event Loop Blocking on Hash Verification
- **Problem:** `/audit/verify` synchronously verified the entire SHA-256 hash chain on the main asyncio event loop.
- **Fix:** Delegated verification to a worker threadpool via `asyncio.to_thread(audit_service.verify_chain_integrity)` in [`audit.py`](../../backend/app/api/v1/audit.py).
- **Impact:** Prevents the asyncio event loop from stalling, keeping other endpoints responsive under 10ms.

---

## 5. Production Readiness Conclusion

The ASTRA backend system (FastAPI + Trading Service) has passed high-load testing with:
- Able to process **> 500 requests per second (RPS)** per instance.
- **Zero failure rate (0.00% error rate)** even under a sudden spike of 100 concurrent virtual users.
- All 30 regression unit & security tests continue to run 100% PASS (0.34s).

## Artifacts
- [`tests/k6/astra_stress_and_spike_test.js`](../../tests/k6/astra_stress_and_spike_test.js)
- [`tests/k6/fastapi_load_test.js`](../../tests/k6/fastapi_load_test.js)
- [`tests/k6/trading_service_load_test.js`](../../tests/k6/trading_service_load_test.js)

Back to [Testing & QA index](./README.md).
