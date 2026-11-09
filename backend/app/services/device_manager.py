import asyncio
from datetime import datetime, timezone
from typing import Dict, List, Optional
from app.models.device import DeviceRecord, DeviceStatus
from app.schemas.pairing import PairDeviceRequest
from app.schemas.telemetry import DeviceTelemetryPayload


class DeviceManager:
    def __init__(self):
        self._devices: Dict[str, DeviceRecord] = {}
        self._lock = asyncio.Lock()

    async def register_or_update(
        self,
        request: PairDeviceRequest,
        refresh_token: str,
    ) -> DeviceRecord:
        async with self._lock:
            existing = self._devices.get(request.device_id)
            now = datetime.now(timezone.utc)
            if existing:
                existing.device_name = request.device_name
                existing.model = request.model
                existing.os_version = request.os_version
                existing.app_version = request.app_version
                existing.status = DeviceStatus.PAIRED
                existing.refresh_token = refresh_token
                existing.last_seen = now
                return existing
            else:
                record = DeviceRecord(
                    device_id=request.device_id,
                    device_name=request.device_name,
                    model=request.model,
                    os_version=request.os_version,
                    app_version=request.app_version,
                    status=DeviceStatus.PAIRED,
                    paired_at=now,
                    last_seen=now,
                    refresh_token=refresh_token,
                )
                self._devices[request.device_id] = record
                return record

    async def get_device(self, device_id: str) -> Optional[DeviceRecord]:
        async with self._lock:
            return self._devices.get(device_id)

    async def list_devices(self) -> List[DeviceRecord]:
        async with self._lock:
            return list(self._devices.values())

    async def update_status(self, device_id: str, status: DeviceStatus):
        async with self._lock:
            device = self._devices.get(device_id)
            if device:
                device.status = status
                device.last_seen = datetime.now(timezone.utc)

    async def update_telemetry(self, device_id: str, telemetry: DeviceTelemetryPayload):
        async with self._lock:
            device = self._devices.get(device_id)
            if device:
                device.last_seen = datetime.now(timezone.utc)
                if telemetry.battery_pct is not None:
                    device.battery_pct = telemetry.battery_pct
                if telemetry.memory_free_mb is not None:
                    device.memory_free_mb = telemetry.memory_free_mb
                if telemetry.network_type is not None:
                    device.network_type = telemetry.network_type
                if telemetry.latency_ms is not None:
                    device.latency_ms = telemetry.latency_ms

    async def validate_refresh_token(self, device_id: str, refresh_token: str) -> bool:
        async with self._lock:
            device = self._devices.get(device_id)
            if device and device.refresh_token == refresh_token:
                return True
            return False


device_manager = DeviceManager()

