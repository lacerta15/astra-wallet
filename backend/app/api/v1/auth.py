from fastapi import APIRouter, HTTPException, status
from app.core.config import settings
from app.core.security import create_device_access_token
from app.schemas.pairing import RefreshTokenRequest, RefreshTokenResponse
from app.services.device_manager import device_manager

router = APIRouter(prefix="/auth", tags=["Authentication"])


@router.post("/refresh", response_model=RefreshTokenResponse)
async def refresh_device_token(request: RefreshTokenRequest):
    valid = await device_manager.validate_refresh_token(request.device_id, request.refresh_token)
    if not valid:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired refresh token",
        )

    new_access_token = create_device_access_token(request.device_id)
    return RefreshTokenResponse(
        access_token=new_access_token,
        token_type="bearer",
        expires_in_seconds=settings.ACCESS_TOKEN_EXPIRE_MINUTES * 60,
    )

