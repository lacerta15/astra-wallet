from dataclasses import dataclass, field
from datetime import datetime, timezone
from enum import Enum
from typing import Any, Dict, Optional


class DeviceStatus(str, Enum):
    UNPAIRED = "UNPAIRED"
    PAIRED = "PAIRED"
    ONLINE = "ONLINE"
    OFFLINE = "OFFLINE"
    REVOKED = "REVOKED"


class CommandStatus(str, Enum):
    PENDING = "PENDING"
    DELIVERED = "DELIVERED"
    SUCCESS = "SUCCESS"
    FAILED = "FAILED"
    TIMEOUT = "TIMEOUT"


@dataclass
class DeviceRecord:
    device_id: str
    device_name: str
    model: str
    os_version: str
    app_version: str
    status: DeviceStatus = DeviceStatus.PAIRED
    paired_at: datetime = field(default_factory=lambda: datetime.now(timezone.utc))
    last_seen: Optional[datetime] = None
    battery_pct: Optional[int] = None
    memory_free_mb: Optional[int] = None
    network_type: Optional[str] = None
    latency_ms: Optional[float] = None
    refresh_token: Optional[str] = None


@dataclass
class PairingCodeRecord:
    code: str
    label: str
    created_at: datetime
    expires_at: datetime
    is_used: bool = False
    used_by_device_id: Optional[str] = None

    def is_expired(self) -> bool:
        return datetime.now(timezone.utc) > self.expires_at


@dataclass
class CommandRecord:
    command_id: str
    device_id: str
    action: str
    payload: Dict[str, Any]
    status: CommandStatus = CommandStatus.PENDING
    dispatched_at: datetime = field(default_factory=lambda: datetime.now(timezone.utc))
    completed_at: Optional[datetime] = None
    result: Optional[Dict[str, Any]] = None
    error: Optional[str] = None

