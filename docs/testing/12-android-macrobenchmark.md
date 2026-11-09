# 12. Android Macrobenchmark Performance Evaluation

| Field | Value |
|---|---|
| **Target Scope** | Android OS Frame & Startup |
| **Test Metric / Volume** | Cold/warm startup & graphics timing |
| **Result** | Cold start 714 ms (SLA 2000 ms), warm start 244 ms (SLA 300 ms) |
| **Status** | ✅ PASSED |

## Summary
Benchmarked native OS startup and rendering metrics using Google's official Macrobenchmark standard. Cold startup measured 714 ms (64.3% faster than the 2000 ms SLA), warm startup 244 ms (within the 300 ms SLA). Jetpack Compose `LazyColumn` item recycling with `contentType` ensures stutter-free 60fps scrolling during fast navigation.

## Metrics
| Metric | Result | SLA | Margin |
|---|---|---|---|
| Cold Start | 714 ms | 2000 ms | 64.3% faster |
| Warm Start | 244 ms | 300 ms | 18.7% faster |

## Artifacts
- [`android/run_macrobenchmark.py`](../../android/run_macrobenchmark.py)

Back to [Testing & QA index](./README.md).
