"""
ASTRA Schemathesis API Property & Fuzz Testing Suite
====================================================
Tests all ASTRA FastAPI OpenAPI endpoints using Schemathesis and Hypothesis.
Generates automated request payloads with normal, extreme boundary, empty,
weird unicode, and invalid schema inputs to verify:
1. No unhandled 500 Internal Server Error crashes
2. Pydantic validation rejects malformed data with 422/400 (never leaking internal exceptions)
3. Handled 503 Service Unavailable with structured JSON envelopes when downstream is offline
4. Response schema and content-type conformance
"""

import pytest
import schemathesis
from hypothesis import HealthCheck, settings as hyp_settings
from app.main import app

# Load OpenAPI schema directly from FastAPI ASGI application
schema = schemathesis.openapi.from_asgi("/openapi.json", app)


@schemathesis.check
def no_unhandled_500_server_crash(ctx, response, case):
    """
    ASTRA Core Invariant:
    The server must NEVER crash with an unhandled 500 Internal Server Error,
    regardless of whether the input is empty, null, extreme boundary, malformed, or malicious.
    """
    assert response.status_code != 500, (
        f"CRITICAL: Unhandled HTTP 500 server crash on {case.method} {case.path}!\n"
        f"Response Text: {response.text}\n"
        f"Generated Body: {case.body}\n"
        f"Generated Query: {case.query}\n"
        f"Generated Headers: {case.headers}"
    )


@schemathesis.check
def structured_error_envelope(ctx, response, case):
    """
    ASTRA Error Invariant:
    Any application-level error response (4xx or 503) should return a structured JSON response
    with standard error fields ('detail', 'status', or 'error') instead of raw unhandled stack traces.
    """
    # 405 (Method Not Allowed) from Starlette routing is standard text, check others
    if response.status_code >= 400 and response.status_code != 405:
        try:
            data = response.json()
            assert isinstance(data, (dict, list)), "Error response body must be a JSON object or list"
            if isinstance(data, dict):
                has_error_key = any(k in data for k in ("detail", "status", "error", "message"))
                assert has_error_key, f"Missing error detail key in response: {data}"
        except Exception as e:
            pytest.fail(f"Non-JSON error response on {case.method} {case.path} (status {response.status_code}): {e}")


@schemathesis.check
def content_type_json_conformance(ctx, response, case):
    """
    ASTRA Protocol Invariant:
    All standard API responses (excluding raw 405 routing rejections) must return application/json.
    """
    if response.content and response.status_code != 405:
        content_type = response.headers.get("content-type", "")
        assert "application/json" in content_type, (
            f"Expected application/json on {case.method} {case.path}, got: {content_type}"
        )


@schema.parametrize()
@hyp_settings(
    max_examples=10,
    suppress_health_check=[HealthCheck.too_slow, HealthCheck.filter_too_much],
    deadline=None,
)
def test_schemathesis_api_property_fuzz(case):
    """
    Property-based fuzzing test across all 26 ASTRA OpenAPI endpoints.
    Fuzzes headers, query parameters, path parameters, and request bodies.
    """
    response = case.call()

    # Validate against ASTRA invariants
    case.validate_response(
        response,
        checks=[
            no_unhandled_500_server_crash,
            structured_error_envelope,
            content_type_json_conformance,
        ],
    )

    # Invariant: Server must never return unhandled 500 crash or unexpected 5xx
    assert response.status_code < 500 or response.status_code == 503, (
        f"Server returned unexpected 5xx error {response.status_code} on {case.method} {case.path}"
    )
