from typing import Any, Dict, List
import httpx
from fastapi import APIRouter, Depends, HTTPException, Query, status
from pydantic import BaseModel, Field
from app.api.v1.trading import _get_trading_client
from app.core.config import settings
from app.core.logging import logger
from app.core.security import require_admin_or_device_auth

router = APIRouter(prefix="/smart-money", tags=["Smart Money & Whale Tracking"])


class TrackWalletRequest(BaseModel):
    address: str = Field(..., min_length=32)
    label: str = Field(..., min_length=1)
    tier: str = Field("SMART_MONEY")
    winRate: float = Field(50.0)
    totalPnlSol: float = Field(0.0)
    active: bool = Field(True)


def _get_service_headers() -> Dict[str, str]:
    headers = {}
    if settings.SERVICE_API_KEY:
        headers["x-api-key"] = settings.SERVICE_API_KEY
    return headers


@router.get("/wallets")
async def list_tracked_wallets():
    """Fetch tracked smart money wallets from trading service."""
    url = f"{settings.TRADING_SERVICE_URL}/api/v1/smart-money/wallets"
    try:
        client = _get_trading_client()
        resp = await client.get(url, headers=_get_service_headers())
        if resp.status_code == 200:
            return resp.json()
        return []
    except Exception as e:
        logger.warning(f"Failed to query smart money wallets: {e}")
        return []


@router.post(
    "/track",
    responses={
        503: {"description": "Trading service unreachable"},
    },
)
async def track_wallet(
    payload: TrackWalletRequest,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Add a new wallet to the smart money monitoring list."""
    url = f"{settings.TRADING_SERVICE_URL}/api/v1/smart-money/track"
    try:
        client = _get_trading_client()
        resp = await client.post(
            url,
            json=payload.model_dump(),
            headers=_get_service_headers(),
        )
        if resp.status_code == 200:
            return resp.json()
        raise HTTPException(status_code=resp.status_code, detail=resp.text)
    except httpx.RequestError as e:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail=f"Trading service unreachable: {str(e)}",
        )


@router.get("/activity")
async def get_activity(
    address: str = Query(None, description="Optional wallet address filter"),
    limit: int = Query(20, ge=1, le=100),
):
    """Fetch recent smart money trades & copy trade signals."""
    url = f"{settings.TRADING_SERVICE_URL}/api/v1/smart-money/activity"
    params: Dict[str, Any] = {"limit": limit}
    if address:
        params["address"] = address

    try:
        client = _get_trading_client()
        resp = await client.get(url, params=params, headers=_get_service_headers())
        if resp.status_code == 200:
            return resp.json()
        return []
    except Exception as e:
        logger.warning(f"Failed to query smart money activity: {e}")
        return []


