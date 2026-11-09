from datetime import timedelta
import pytest
from fastapi import HTTPException
from app.core.security import (
    create_device_access_token,
    generate_pairing_code,
    generate_refresh_token,
    verify_device_token,
)


def test_pairing_code_format_and_entropy():
    codes = set()
    for _ in range(100):
        code = generate_pairing_code()
        assert len(code) == 6
        assert code.isdigit()
        codes.add(code)
    # Entropy check: 100 random 6-digit numbers should have high uniqueness
    assert len(codes) >= 95


def test_token_creation_and_verification():
    device_id = "device_test_sec_01"
    token = create_device_access_token(device_id)
    payload = verify_device_token(token)
    assert payload["device_id"] == device_id
    assert payload["sub"] == f"device:{device_id}"
    assert payload["type"] == "device_access"


def test_expired_token_rejection():
    device_id = "device_test_sec_02"
    # Create token expired 1 minute ago
    token = create_device_access_token(device_id, expires_delta=timedelta(minutes=-1))
    with pytest.raises(HTTPException) as exc:
        verify_device_token(token)
    assert exc.value.status_code == 401
    assert "expired" in exc.value.detail.lower()


def test_tampered_token_rejection():
    token = create_device_access_token("device_test_sec_03")
    tampered = token[:-4] + "abcd"
    with pytest.raises(HTTPException) as exc:
        verify_device_token(tampered)
    assert exc.value.status_code == 401


def test_approval_token_lifecycle():
    from app.core.security import create_approval_token, verify_approval_token

    action = "solana.transfer"
    token = create_approval_token(action=action, device_id="device_sec_04", ttl_seconds=60)
    assert verify_approval_token(token, action) is True
    # Action mismatch must fail
    assert verify_approval_token(token, "solana.drain") is False
    # Empty or malformed token must fail
    assert verify_approval_token("", action) is False
    assert verify_approval_token("malformed.jwt.token", action) is False


def test_ssrf_ai_url_validation():
    from app.api.v1.agent import _is_safe_ai_url

    # Safe public domains
    assert _is_safe_ai_url("https://api.openai.com/v1") is True
    assert _is_safe_ai_url("https://generativelanguage.googleapis.com") is True

    # Cloud metadata endpoints must be blocked
    assert _is_safe_ai_url("http://169.254.169.254/latest/meta-data") is False
    assert _is_safe_ai_url("http://metadata.google.internal/computeMetadata/v1") is False

    # Local loopbacks and link-local blocked when allow_local=False
    assert _is_safe_ai_url("http://127.0.0.1:8000/private", allow_local=False) is False
    assert _is_safe_ai_url("http://localhost:3000", allow_local=False) is False

    # Non-http/https schemes blocked
    assert _is_safe_ai_url("file:///etc/passwd") is False
    assert _is_safe_ai_url("ftp://192.168.1.1") is False


def test_production_secret_key_validation():
    from app.core.config import Settings
    from pydantic import ValidationError

    # Weak or default secret in production should raise ValidationError
    with pytest.raises(ValidationError):
        Settings(
            ENVIRONMENT="production",
            SECRET_KEY="astra_dev_secret_key_change_in_production_32bytes_min!",
        )

    with pytest.raises(ValidationError):
        Settings(
            ENVIRONMENT="production",
            SECRET_KEY="too_short",
        )

    # Valid 32+ byte custom secret in production is allowed
    prod_settings = Settings(
        ENVIRONMENT="production",
        SECRET_KEY="prod_super_secret_custom_production_key_2026_!",
    )
    assert prod_settings.ENVIRONMENT == "production"


