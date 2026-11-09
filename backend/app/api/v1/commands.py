from typing import Any, Dict
from fastapi import APIRouter, Depends, HTTPException, Query, status
from app.core.security import require_admin_or_device_auth
from app.models.device import CommandStatus
from app.schemas.command import (
    CommandResultResponse,
    DispatchCommandRequest,
    DispatchCommandResponse,
)
from app.services.command_dispatcher import command_dispatcher
from app.services.connection_manager import connection_manager

router = APIRouter(prefix="/commands", tags=["Commands"])


@router.post(
    "/dispatch",
    response_model=DispatchCommandResponse,
    responses={
        403: {"description": "Forbidden: Cannot dispatch commands to another device"},
        503: {"description": "Device is not connected to WebSocket"},
    },
)
async def dispatch_command(
    request: DispatchCommandRequest,
    sync: bool = Query(default=False, description="Wait for device result before returning"),
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    # Enforce device-level authorization (prevent IDOR/BOLA)
    if auth.get("role") == "device" and auth.get("device_id") != request.device_id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Forbidden: Cannot dispatch commands to another device",
        )

    if not connection_manager.is_connected(request.device_id):
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail=f"Device '{request.device_id}' is not connected to WebSocket",
        )

    record = await command_dispatcher.dispatch(
        device_id=request.device_id,
        action=request.action,
        payload=request.payload,
        wait_for_result=sync,
        timeout_seconds=request.timeout_seconds,
    )

    return DispatchCommandResponse(
        command_id=record.command_id,
        device_id=record.device_id,
        action=record.action,
        status=record.status.value,
        dispatched_at=record.dispatched_at,
    )


@router.get("/{command_id}", response_model=CommandResultResponse)
async def get_command_result(
    command_id: str,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    record = await command_dispatcher.get_command(command_id)
    if not record:
        raise HTTPException(status_code=404, detail="Command not found")

    # BOLA protection: verify device ownership
    if auth.get("role") == "device" and auth.get("device_id") != record.device_id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Forbidden: Cannot access command results belonging to another device",
        )

    return CommandResultResponse(
        command_id=record.command_id,
        device_id=record.device_id,
        action=record.action,
        status=record.status.value,
        dispatched_at=record.dispatched_at,
        completed_at=record.completed_at,
        result=record.result,
        error=record.error,
    )

