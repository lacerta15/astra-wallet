from datetime import datetime
from typing import Optional
from pydantic import BaseModel, Field


class CreatePairingCodeRequest(BaseModel):
    label: str = Field(default="POCO X6 Pro 5G", description="Human-readable label for device pairing")
    ttl_seconds: int = Field(default=300, ge=60, le=3600, description="Validity period in seconds")


class PairingCodeResponse(BaseModel):
    code: str
    label: str
    expires_at: datetime
    ttl_seconds: int


class PairDeviceRequest(BaseModel):
    pairing_code: str = Field(..., min_length=6, max_length=6, description="6-digit pairing code")
    device_id: str = Field(..., min_length=3, max_length=64, description="Unique client-generated hardware/app ID")
    device_name: str = Field(..., description="Device commercial name")
    model: str = Field(..., description="Device hardware model")
    os_version: str = Field(..., description="Android OS version string")
    app_version: str = Field(default="1.0.0-phase1a", description="Client build version")


class PairDeviceResponse(BaseModel):
    device_id: str
    status: str
    access_token: str
    refresh_token: str
    token_type: str = "bearer"
    expires_in_seconds: int
    ws_endpoint: str = "/ws/device"


class RefreshTokenRequest(BaseModel):
    device_id: str
    refresh_token: str


class RefreshTokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    expires_in_seconds: int

