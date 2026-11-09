from typing import Any, Dict, Optional
import httpx
from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel, Field
from app.core.config import settings
from app.core.logging import logger
from app.core.security import require_admin_or_device_auth
from app.services.audit_service import audit_service

router = APIRouter(prefix="/trading", tags=["Trading & Risk"])

# Shared HTTP connection pool for high-throughput inter-service communication
_shared_client: Optional[httpx.AsyncClient] = None


def _get_trading_client() -> httpx.AsyncClient:
    global _shared_client
    if _shared_client is None or _shared_client.is_closed:
        _shared_client = httpx.AsyncClient(
            timeout=5.0,
            limits=httpx.Limits(max_keepalive_connections=50, max_connections=100),
        )
    return _shared_client


class KillSwitchRequest(BaseModel):
    active: bool = Field(..., description="True to engage kill switch, False to disengage")


def _get_service_headers() -> Dict[str, str]:
    headers = {}
    if settings.SERVICE_API_KEY:
        headers["x-api-key"] = settings.SERVICE_API_KEY
    return headers


@router.get("/status")
async def get_trading_status() -> Dict[str, Any]:
    """Retrieve current trading engine status, kill-switch state, and market data health."""
    url = f"{settings.TRADING_SERVICE_URL}/api/v1/health"
    try:
        client = _get_trading_client()
        resp = await client.get(url, headers=_get_service_headers())
        if resp.status_code == 200:
            return resp.json()
        return {
            "status": "DEGRADED",
            "service": "astra-trading-service",
            "killSwitchActive": False,
            "error": f"HTTP {resp.status_code}: {resp.text}",
        }
    except Exception as e:
        logger.warning(f"Failed to query trading service health: {e}")
        return {
            "status": "OFFLINE",
            "service": "astra-trading-service",
            "killSwitchActive": False,
            "error": str(e),
        }


@router.post(
    "/kill-switch",
    responses={
        503: {"description": "Trading service unreachable"},
    },
)
async def set_kill_switch(
    payload: KillSwitchRequest,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
) -> Dict[str, Any]:
    """Engage or disengage the trading engine emergency kill switch."""
    url = f"{settings.TRADING_SERVICE_URL}/api/v1/risk/kill-switch"
    actor_id = auth.get("device_id", auth.get("role", "UNKNOWN_ACTOR"))
    try:
        client = _get_trading_client()
        resp = await client.post(
            url,
            json={"active": payload.active},
            headers=_get_service_headers(),
        )
        if resp.status_code == 200:
            audit_service.record_event(
                event_type="KILL_SWITCH_TOGGLED",
                actor=f"ACTOR:{actor_id}",
                payload={"active": payload.active},
            )
            return resp.json()
        raise HTTPException(
            status_code=resp.status_code,
            detail=f"Trading service responded with error: {resp.text}",
        )
    except httpx.RequestError as e:
        logger.error(f"Network error toggling kill switch: {e}")
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail=f"Trading service unreachable: {str(e)}",
        )


