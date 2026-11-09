from datetime import datetime
from enum import Enum
from typing import Any, Dict, Optional
from pydantic import BaseModel, Field


class DeviceCommandAction(str, Enum):
    ECHO = "ECHO"
    STATUS_REFRESH = "STATUS_REFRESH"
    LATENCY_PROBE = "LATENCY_PROBE"
    # Phase 1B: Device Agent Actions
    OPEN_APP = "OPEN_APP"
    READ_SCREEN = "READ_SCREEN"
    TAP_ELEMENT = "TAP_ELEMENT"
    TYPE_TEXT = "TYPE_TEXT"
    SWIPE = "SWIPE"
    READ_NOTIFICATIONS = "READ_NOTIFICATIONS"
    CAPTURE_SCREEN = "CAPTURE_SCREEN"
    SEND_WHATSAPP = "SEND_WHATSAPP"


class DispatchCommandRequest(BaseModel):
    device_id: str = Field(..., description="Target device ID")
    action: DeviceCommandAction = Field(default=DeviceCommandAction.ECHO)
    payload: Dict[str, Any] = Field(default_factory=dict, description="Command input payload")
    timeout_seconds: int = Field(default=10, ge=1, le=60)


class DispatchCommandResponse(BaseModel):
    command_id: str
    device_id: str
    action: str
    status: str
    dispatched_at: datetime


class CommandResultResponse(BaseModel):
    command_id: str
    device_id: str
    action: str
    status: str
    dispatched_at: datetime
    completed_at: Optional[datetime] = None
    result: Optional[Dict[str, Any]] = None
    error: Optional[str] = None


class CommandRequestFrame(BaseModel):
    type: str = "COMMAND_REQUEST"
    command_id: str
    action: str
    payload: Dict[str, Any]
    timestamp: int


class CommandResponseFrame(BaseModel):
    type: str = "COMMAND_RESPONSE"
    correlation_id: str
    status: str
    result: Optional[Dict[str, Any]] = None
    error: Optional[str] = None
    timestamp: int
