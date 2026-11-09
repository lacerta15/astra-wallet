import asyncio
from datetime import datetime, timedelta, timezone
from typing import Dict, Optional
from app.core.config import settings
from app.core.security import generate_pairing_code
from app.models.device import PairingCodeRecord


class PairingService:
    def __init__(self):
        self._codes: Dict[str, PairingCodeRecord] = {}
        self._lock = asyncio.Lock()

    async def create_code(self, label: str = "Android Device", ttl_seconds: Optional[int] = None) -> PairingCodeRecord:
        ttl = ttl_seconds or settings.PAIRING_CODE_TTL_SECONDS
        now = datetime.now(timezone.utc)
        expires_at = now + timedelta(seconds=ttl)

        async with self._lock:
            # Generate unique code not currently active
            for _ in range(10):
                code = generate_pairing_code()
                if code not in self._codes or self._codes[code].is_expired():
                    break

            record = PairingCodeRecord(
                code=code,
                label=label,
                created_at=now,
                expires_at=expires_at,
            )
            self._codes[code] = record
            return record

    async def verify_and_consume_code(self, code: str, device_id: str) -> Optional[PairingCodeRecord]:
        async with self._lock:
            record = self._codes.get(code)
            if not record:
                return None
            if record.is_expired():
                del self._codes[code]
                return None
            if record.is_used:
                return None

            record.is_used = True
            record.used_by_device_id = device_id
            return record

    async def get_active_code(self, code: str) -> Optional[PairingCodeRecord]:
        async with self._lock:
            record = self._codes.get(code)
            if record and not record.is_expired() and not record.is_used:
                return record
            return None


pairing_service = PairingService()

