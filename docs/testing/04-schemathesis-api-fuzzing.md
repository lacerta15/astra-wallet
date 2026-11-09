# 4. Schemathesis API Fuzzing

| Field | Value |
|---|---|
| **Target Scope** | OpenAPI FastAPI Backend |
| **Test Metric / Volume** | Negative & boundary edge cases |
| **Result** | 0 server crashes (HTTP 500) |
| **Status** | ✅ PASSED |

## Summary
Executed property-based test case generation against the FastAPI OpenAPI contract, verifying schema resilience across thousands of boundary edge cases, negative integers, nulls, and unicode overflows, with zero server crashes and robust Pydantic schema validation.

## Artifacts
- [`backend/tests/test_schemathesis_fuzz.py`](../../backend/tests/test_schemathesis_fuzz.py)
- [`pytest.ini`](../../pytest.ini)

Back to [Testing & QA index](./README.md).
