from typing import Any, Dict, List
from fastapi import APIRouter, Depends, HTTPException, status
from app.core.config import settings
from app.core.security import (
    create_device_access_token,
    generate_refresh_token,
    require_admin_or_device_auth,
)
from app.schemas.pairing import (
    CreatePairingCodeRequest,
    PairDeviceRequest,
    PairDeviceResponse,
    PairingCodeResponse,
)
from app.services.device_manager import device_manager
from app.services.pairing_service import pairing_service

router = APIRouter(prefix="/devices", tags=["Devices"])


@router.post("/pairing-codes", response_model=PairingCodeResponse, status_code=status.HTTP_201_CREATED)
async def create_pairing_code(request: CreatePairingCodeRequest):
    record = await pairing_service.create_code(
        label=request.label,
        ttl_seconds=request.ttl_seconds,
    )
    return PairingCodeResponse(
        code=record.code,
        label=record.label,
        expires_at=record.expires_at,
        ttl_seconds=request.ttl_seconds,
    )


@router.post("/pair", response_model=PairDeviceResponse)
async def pair_device(request: PairDeviceRequest):
    consumed = await pairing_service.verify_and_consume_code(
        code=request.pairing_code,
        device_id=request.device_id,
    )
    if not consumed:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Invalid, expired, or already used pairing code",
        )

    refresh_token = generate_refresh_token()
    device_record = await device_manager.register_or_update(request, refresh_token=refresh_token)
    access_token = create_device_access_token(device_record.device_id)

    return PairDeviceResponse(
        device_id=device_record.device_id,
        status=device_record.status.value,
        access_token=access_token,
        refresh_token=refresh_token,
        token_type="bearer",
        expires_in_seconds=settings.ACCESS_TOKEN_EXPIRE_MINUTES * 60,
        ws_endpoint="/ws/device",
    )


@router.get("", response_model=List[dict])
async def list_devices(
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    devices = await device_manager.list_devices()
    # If authenticated as a device, filter to only return own device info (BOLA prevention)
    if auth.get("role") == "device":
        caller_dev_id = auth.get("device_id")
        devices = [d for d in devices if d.device_id == caller_dev_id]

    return [
        {
            "device_id": d.device_id,
            "device_name": d.device_name,
            "model": d.model,
            "os_version": d.os_version,
            "app_version": d.app_version,
            "status": d.status.value,
            "paired_at": d.paired_at.isoformat(),
            "last_seen": d.last_seen.isoformat() if d.last_seen else None,
            "battery_pct": d.battery_pct,
            "memory_free_mb": d.memory_free_mb,
            "network_type": d.network_type,
            "latency_ms": d.latency_ms,
        }
        for d in devices
    ]


@router.get("/{device_id}")
async def get_device(
    device_id: str,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    # Enforce device-level authorization (prevent IDOR)
    if auth.get("role") == "device" and auth.get("device_id") != device_id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Forbidden: Cannot view device record of another device",
        )

    d = await device_manager.get_device(device_id)
    if not d:
        raise HTTPException(status_code=404, detail="Device not found")
    return {
        "device_id": d.device_id,
        "device_name": d.device_name,
        "model": d.model,
        "os_version": d.os_version,
        "app_version": d.app_version,
        "status": d.status.value,
        "paired_at": d.paired_at.isoformat(),
        "last_seen": d.last_seen.isoformat() if d.last_seen else None,
        "battery_pct": d.battery_pct,
        "memory_free_mb": d.memory_free_mb,
        "network_type": d.network_type,
        "latency_ms": d.latency_ms,
    }

