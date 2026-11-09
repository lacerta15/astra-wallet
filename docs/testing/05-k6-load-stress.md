# 5. Grafana k6 Load & Stress Testing

| Field | Value |
|---|---|
| **Target Scope** | Solana Engine & FastAPI |
| **Test Metric / Volume** | 58,000+ HTTP requests @ 100 Virtual Users |
| **Result** | 0.00% error rate, 547 req/s throughput |
| **Status** | ✅ PASSED |

## Summary
Conducted high-concurrency benchmarks across 58,000+ requests at up to 100 Virtual Users (VUs). Yielded 547 req/s throughput on the FastAPI core and a 0.52 ms median latency on the Solana trading engine, with 0.00% connection drops. In-memory caching and connection-pooling optimizations cut latency from 13 seconds down to 1.76 ms on hot paths.

## Artifacts
- [`tests/k6/astra_stress_and_spike_test.js`](../../tests/k6/astra_stress_and_spike_test.js)
- [`tests/k6/fastapi_load_test.js`](../../tests/k6/fastapi_load_test.js)
- [`tests/k6/trading_service_load_test.js`](../../tests/k6/trading_service_load_test.js)

Back to [Testing & QA index](./README.md).
