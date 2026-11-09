from datetime import datetime
from typing import Optional
from pydantic import BaseModel, Field


class DeviceTelemetryPayload(BaseModel):
    battery_pct: Optional[int] = Field(None, ge=0, le=100)
    memory_free_mb: Optional[int] = Field(None, ge=0)
    network_type: Optional[str] = Field(None, description="e.g. 5G, Wi-Fi, LTE")
    latency_ms: Optional[float] = Field(None, ge=0.0)
    timestamp: Optional[int] = Field(None, description="Device unix epoch ms")


class HeartbeatMessage(BaseModel):
    type: str = "HEARTBEAT"
    telemetry: Optional[DeviceTelemetryPayload] = None
    timestamp: int


class HeartbeatAckMessage(BaseModel):
    type: str = "HEARTBEAT_ACK"
    server_time: int
    interval_seconds: int = 15

