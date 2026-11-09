import asyncio
from typing import Dict, Optional
from fastapi import WebSocket
from app.core.logging import logger
from app.models.device import DeviceStatus
from app.services.device_manager import device_manager


class ConnectionManager:
    def __init__(self):
        self._active_connections: Dict[str, WebSocket] = {}
        self._lock = asyncio.Lock()

    async def connect(self, device_id: str, websocket: WebSocket):
        await websocket.accept()
        async with self._lock:
            # If an older connection exists, close it cleanly
            old_ws = self._active_connections.get(device_id)
            if old_ws:
                try:
                    await old_ws.close(code=1000, reason="New connection opened")
                except Exception:
                    pass
            self._active_connections[device_id] = websocket

        await device_manager.update_status(device_id, DeviceStatus.ONLINE)
        logger.info(f"Device {device_id} connected via WebSocket")

    async def disconnect(self, device_id: str, websocket: Optional[WebSocket] = None):
        async with self._lock:
            current = self._active_connections.get(device_id)
            if current and (websocket is None or current == websocket):
                del self._active_connections[device_id]
                await device_manager.update_status(device_id, DeviceStatus.OFFLINE)
                logger.info(f"Device {device_id} disconnected from WebSocket")

    async def send_json(self, device_id: str, message: dict) -> bool:
        async with self._lock:
            ws = self._active_connections.get(device_id)
        if not ws:
            return False
        try:
            await ws.send_json(message)
            return True
        except Exception as e:
            logger.error(f"Failed to send JSON to device {device_id}: {e}")
            await self.disconnect(device_id, ws)
            return False

    def is_connected(self, device_id: str) -> bool:
        return device_id in self._active_connections

    def get_connected_device_ids(self) -> list[str]:
        return list(self._active_connections.keys())

    async def broadcast_json(self, message: dict) -> int:
        count = 0
        device_ids = self.get_connected_device_ids()
        for device_id in device_ids:
            if await self.send_json(device_id, message):
                count += 1
        return count


connection_manager = ConnectionManager()

