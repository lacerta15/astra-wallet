import secrets
from datetime import datetime, timedelta, timezone
from typing import Any, Dict, Optional
import jwt
from fastapi import Depends, Header, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from app.core.config import settings

# HTTP Bearer scheme for Authorization headers
bearer_scheme = HTTPBearer(auto_error=False)


def generate_pairing_code() -> str:
    """Generate a cryptographically secure 6-digit numeric pairing code."""
    return f"{secrets.randbelow(1_000_000):06d}"


def generate_refresh_token() -> str:
    """Generate high-entropy opaque refresh token."""
    return f"rt_{secrets.token_urlsafe(32)}"


def create_device_access_token(
    device_id: str,
    extra_claims: Optional[Dict[str, Any]] = None,
    expires_delta: Optional[timedelta] = None,
) -> str:
    """Create a signed JWT access token bound to a specific device_id."""
    now = datetime.now(timezone.utc)
    if expires_delta:
        expire = now + expires_delta
    else:
        expire = now + timedelta(minutes=settings.ACCESS_TOKEN_EXPIRE_MINUTES)

    to_encode: Dict[str, Any] = {
        "sub": f"device:{device_id}",
        "device_id": device_id,
        "type": "device_access",
        "iat": int(now.timestamp()),
        "exp": int(expire.timestamp()),
    }
    if extra_claims:
        to_encode.update(extra_claims)

    encoded_jwt = jwt.encode(
        to_encode,
        settings.SECRET_KEY,
        algorithm=settings.ALGORITHM,
    )
    return encoded_jwt


def verify_device_token(token: str) -> Dict[str, Any]:
    """Verify and decode a device access token.
    Raises HTTPException(401) on invalid or expired token.
    """
    try:
        payload = jwt.decode(
            token,
            settings.SECRET_KEY,
            algorithms=[settings.ALGORITHM],
            options={"require": ["exp", "sub", "device_id"]},
        )
        if payload.get("type") != "device_access":
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Invalid token type",
            )
        return payload
    except jwt.ExpiredSignatureError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Device access token has expired",
        )
    except jwt.PyJWTError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Could not validate device access token",
        )


def create_approval_token(
    action: str,
    device_id: str = "system",
    ttl_seconds: int = 300,
) -> str:
    """Create a cryptographically signed one-time approval token for critical-risk skills."""
    now = datetime.now(timezone.utc)
    expire = now + timedelta(seconds=ttl_seconds)

    payload = {
        "sub": f"approval:{action}",
        "action": action,
        "device_id": device_id,
        "type": "skill_approval",
        "iat": int(now.timestamp()),
        "exp": int(expire.timestamp()),
    }

    return jwt.encode(payload, settings.SECRET_KEY, algorithm=settings.ALGORITHM)


def verify_approval_token(token: str, expected_action: str) -> bool:
    """Verify cryptographic authenticity and action scope of an approval token."""
    if not token or not isinstance(token, str):
        return False
    try:
        payload = jwt.decode(
            token,
            settings.SECRET_KEY,
            algorithms=[settings.ALGORITHM],
            options={"require": ["exp", "sub", "action"]},
        )
        if payload.get("type") != "skill_approval":
            return False
        return payload.get("action") == expected_action
    except Exception:
        return False


async def get_current_device(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
) -> Dict[str, Any]:
    """FastAPI dependency: requires valid Bearer device token."""
    if not credentials or not credentials.credentials:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authentication required: Missing Bearer token",
            headers={"WWW-Authenticate": "Bearer"},
        )
    return verify_device_token(credentials.credentials)


async def require_admin_or_device_auth(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
    x_api_key: Optional[str] = Header(None, alias="X-API-Key"),
) -> Dict[str, Any]:
    """FastAPI dependency: allows authenticated device token OR valid admin API key."""
    # 1. Check API Key
    if x_api_key:
        valid_keys = [k for k in (settings.ADMIN_API_KEY, settings.SERVICE_API_KEY) if k]
        if valid_keys and x_api_key in valid_keys:
            return {"role": "admin", "device_id": "admin_console"}

    # 2. Check Device Bearer Token
    if credentials and credentials.credentials:
        claims = verify_device_token(credentials.credentials)
        claims["role"] = "device"
        return claims

    # 3. Development bypass only if explicitly set and not in production
    if settings.ENVIRONMENT == "development" and not settings.ADMIN_API_KEY:
        return {"role": "dev_bypass", "device_id": "dev_client"}

    raise HTTPException(
        status_code=status.HTTP_401_UNAUTHORIZED,
        detail="Authentication required: Provide a valid Bearer token or X-API-Key",
        headers={"WWW-Authenticate": "Bearer"},
    )
