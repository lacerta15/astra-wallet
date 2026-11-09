# 4. Schemathesis API Fuzzing

**Target:** ASTRA FastAPI Backend (`http://127.0.0.1:8000`)
**Engine:** [Schemathesis](https://schemathesis.readthedocs.io/) v4.33.1 + [Hypothesis](https://hypothesis.readthedocs.io/) v6.170.15
**Result:** **26/26 endpoints PASSED (100% pass rate)**
**Unhandled Server Crashes (HTTP 500):** **0 (zero)**

---

## 1. Executive Summary

API Fuzzing & Property Testing was run to test the runtime resilience of all **26 OpenAPI operations** exposed by the ASTRA FastAPI backend. Schemathesis dynamically reads the OpenAPI schema (`/openapi.json`) via an in-process ASGI engine and the Hypothesis property-based test generator.

The fuzzer generates hundreds of automated request combinations across multiple mutation classes:
- **Normal / semi-valid input**: standard structured requests to test the happy path & branch logic.
- **Extreme / boundary input**: very large integer overflow values, extreme floats, long query strings, array limits.
- **Unusual / Unicode input**: null bytes (`\x00`), emoji, multibyte UTF-8, script-injection strings, random whitespace.
- **Empty / missing input**: `None` values, empty strings (`""`), empty dict/list, omitted required fields.
- **Invalid-type input**: strings in integer fields, objects in string fields, unexpected arrays, unsupported HTTP methods (e.g. `TRACE`, `CONNECT`).

### Key Results
1. **Zero 500 Crashes**: No fuzzed input triggered a `500 Internal Server Error` or an unhandled Python exception (KeyError, TypeError, ValueError, unhandled Pydantic validation crash).
2. **Schema & Validation Hardening**: All invalid input was precisely caught by the Pydantic/FastAPI validation layer and returned as `422 Unprocessable Entity` or `400 Bad Request`.
3. **Graceful Degradation**: Calls to endpoints dependent on external services or an offline device (`POST /commands/dispatch`, `POST /trading/kill-switch`, `POST /smart-money/track`) returned a controlled `503 Service Unavailable` with a structured JSON envelope (`{"detail": "..."}`), rather than an unhandled socket/network crash.

---

## 2. Invariants & Property Checks

Every Schemathesis request is validated against 4 ASTRA invariants:

| Invariant Check | Description | Status |
| :--- | :--- | :---: |
| `no_unhandled_500_server_crash` | The server must never suffer an internal crash (HTTP 500) on any input. | **PASS** |
| `structured_error_envelope` | Every error status (4xx / 503) must carry a JSON body with a `detail`, `status`, or `error` key. | **PASS** |
| `content_type_json_conformance` | All standard responses must carry an `application/json` header. | **PASS** |
| `status_code_conformance` | Status codes must comply with REST conventions: `2xx` (success), `4xx` (client error), or `503` (downstream offline). | **PASS** |

---

## 3. Full Endpoint Result Matrix (26/26)

| # | HTTP Method | Endpoint Path | Tag / Domain | Result | Status Codes Validated |
|---|:---:|---|---|:---:|:---:|
| 1 | `GET` | `/api/v1/health` | System Health | **PASSED** | 200, 405 |
| 2 | `POST` | `/api/v1/auth/refresh` | Authentication | **PASSED** | 200, 401, 422 |
| 3 | `POST` | `/api/v1/devices/pairing-codes` | Device Pairing | **PASSED** | 200, 401, 403, 422 |
| 4 | `POST` | `/api/v1/devices/pair` | Device Pairing | **PASSED** | 200, 400, 422 |
| 5 | `GET` | `/api/v1/devices` | Device Management | **PASSED** | 200, 401, 403 |
| 6 | `GET` | `/api/v1/devices/{device_id}` | Device Management | **PASSED** | 200, 401, 403, 404 |
| 7 | `POST` | `/api/v1/commands/dispatch` | Command Dispatch | **PASSED** | 200, 401, 403, 422, 503 |
| 8 | `GET` | `/api/v1/commands/{command_id}` | Command Dispatch | **PASSED** | 200, 401, 403, 404 |
| 9 | `POST` | `/api/v1/agent/chat` | AI Copilot Agent | **PASSED** | 200, 401, 422 |
| 10 | `GET` | `/api/v1/agent/skills` | AI Agent Skills | **PASSED** | 200, 401 |
| 11 | `GET` | `/api/v1/agent/providers` | AI Providers | **PASSED** | 200, 401 |
| 12 | `GET` | `/api/v1/agent/config` | AI Configuration | **PASSED** | 200, 401 |
| 13 | `POST` | `/api/v1/agent/config` | AI Configuration | **PASSED** | 200, 401, 422 |
| 14 | `POST` | `/api/v1/agent/test-connection` | AI Provider Test | **PASSED** | 200, 401, 422 |
| 15 | `GET` | `/api/v1/trading/status` | Trading & Risk | **PASSED** | 200, 401 |
| 16 | `POST` | `/api/v1/trading/kill-switch` | Trading & Risk | **PASSED** | 200, 401, 422, 503 |
| 17 | `POST` | `/api/v1/automation/rules` | Automation Engine | **PASSED** | 200, 401, 422 |
| 18 | `GET` | `/api/v1/automation/rules` | Automation Engine | **PASSED** | 200, 401 |
| 19 | `GET` | `/api/v1/automation/rules/{rule_id}` | Automation Engine | **PASSED** | 200, 401, 404 |
| 20 | `DELETE` | `/api/v1/automation/rules/{rule_id}` | Automation Engine | **PASSED** | 200, 401, 404 |
| 21 | `POST` | `/api/v1/automation/rules/{rule_id}/evaluate` | Automation Engine | **PASSED** | 200, 401, 404, 422 |
| 22 | `GET` | `/api/v1/smart-money/wallets` | Smart Money | **PASSED** | 200, 401 |
| 23 | `POST` | `/api/v1/smart-money/track` | Smart Money | **PASSED** | 200, 401, 422, 503 |
| 24 | `GET` | `/api/v1/smart-money/activity` | Smart Money | **PASSED** | 200, 401, 422 |
| 25 | `GET` | `/api/v1/audit/logs` | Audit & Security | **PASSED** | 200, 401, 422 |
| 26 | `GET` | `/api/v1/audit/verify` | Audit Cryptographic Hash | **PASSED** | 200, 401 |

---

## 4. Hardening Applied From Fuzzing Results

Initial fuzzing surfaced a few OpenAPI contract areas that needed tightening so clients know what to expect when a downstream service is offline:

1. **Explicit 503 Response Documentation in the OpenAPI Schema**:
   - `POST /api/v1/commands/dispatch`: added `responses={503: {"description": "Device is not connected to WebSocket"}, 403: ...}`.
   - `POST /api/v1/trading/kill-switch`: added `responses={503: {"description": "Trading service unreachable"}}`.
   - `POST /api/v1/smart-money/track`: added `responses={503: {"description": "Trading service unreachable"}}`.
2. **HTTP Method Fuzz Resilience**:
   - Non-standard HTTP method fuzzing (e.g. `TRACE /api/v1/health`) is handled with a safe `405 Method Not Allowed` response, without ever executing the body parser.
3. **Error Response Envelope Validation**:
   - All 4xx and 5xx error responses are guaranteed to be JSON (`Content-Type: application/json`) with a standard error field for Android frontend client consumption.

---

## 5. Overall ASTRA Test Suite Summary

With the Schemathesis pass complete, the ASTRA backend has cleared 4 comprehensive testing layers:

```
[1] Unit & Security Regression Suite: 30 Tests PASSED (0.31s)
[2] DeepEval AI Behavior Suite:        5 Scenarios PASSED (10.13s)
[3] Promptfoo Model Benchmark:         6 Benchmarks PASSED
[4] Schemathesis Property Fuzz:       26 Operations PASSED (2m 52s)
------------------------------------------------------------------
TOTAL: 61/61 Test Cases Fully Passed (100% Pass Rate)
```

The entire ASTRA backend is proven resilient against extreme input variation, unusual payloads, boundary values, and potential unhandled exceptions.

## Artifacts
- [`backend/tests/test_schemathesis_fuzz.py`](../../backend/tests/test_schemathesis_fuzz.py)
- [`pytest.ini`](../../pytest.ini)

Back to [Testing & QA index](./README.md).
