import hashlib
import json
import os
import time
import uuid
from dataclasses import asdict, dataclass
from typing import Any, Dict, List, Optional, Tuple
from app.core.logging import logger

GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000"


@dataclass
class AuditEvent:
    sequence: int
    entry_id: str
    timestamp_ms: int
    event_type: str
    actor: str
    payload: Dict[str, Any]
    prev_hash: str
    curr_hash: str

    def to_dict(self) -> Dict[str, Any]:
        return asdict(self)


class AuditService:
    def __init__(self, persistence_file: Optional[str] = None):
        self._chain: List[AuditEvent] = []
        self._persistence_file = persistence_file or os.path.join(
            os.path.dirname(os.path.dirname(__file__)), "data", "audit_chain.jsonl"
        )
        self._ensure_storage_dir()
        self._load_or_init()

    def _ensure_storage_dir(self):
        try:
            os.makedirs(os.path.dirname(self._persistence_file), exist_ok=True)
        except Exception:
            pass

    def _canonical_payload(self, payload: Dict[str, Any]) -> str:
        return json.dumps(payload, sort_keys=True, separators=(",", ":"))

    def _compute_hash(
        self,
        prev_hash: str,
        sequence: int,
        timestamp_ms: int,
        event_type: str,
        actor: str,
        payload: Dict[str, Any],
    ) -> str:
        canonical_str = (
            f"{prev_hash}|{sequence}|{timestamp_ms}|{event_type}|{actor}|{self._canonical_payload(payload)}"
        )
        return hashlib.sha256(canonical_str.encode("utf-8")).hexdigest()

    def _load_or_init(self):
        if os.path.exists(self._persistence_file):
            try:
                with open(self._persistence_file, "r", encoding="utf-8") as f:
                    for line in f:
                        line = line.strip()
                        if line:
                            data = json.loads(line)
                            entry = AuditEvent(**data)
                            self._chain.append(entry)
                logger.info(f"Loaded {len(self._chain)} audit chain entries from disk.")
                valid, err = self.verify_chain_integrity()
                if not valid:
                    logger.error(f"WARNING: Tamper-evident check failed on load: {err}")
                return
            except Exception as e:
                logger.warning(f"Failed to read existing audit file: {e}")

        # Seed Genesis Entry if chain is empty
        self.record_event(
            event_type="SYSTEM_GENESIS",
            actor="SYSTEM",
            payload={"message": "ASTRA Cryptographic Audit Chain Initialized", "version": "1.0.0"},
        )

    def record_event(
        self,
        event_type: str,
        actor: str,
        payload: Dict[str, Any],
    ) -> AuditEvent:
        sequence = len(self._chain) + 1
        entry_id = f"aud_{uuid.uuid4().hex[:12]}"
        timestamp_ms = int(time.time() * 1000)

        prev_hash = self._chain[-1].curr_hash if self._chain else GENESIS_HASH
        curr_hash = self._compute_hash(
            prev_hash=prev_hash,
            sequence=sequence,
            timestamp_ms=timestamp_ms,
            event_type=event_type,
            actor=actor,
            payload=payload,
        )

        entry = AuditEvent(
            sequence=sequence,
            entry_id=entry_id,
            timestamp_ms=timestamp_ms,
            event_type=event_type,
            actor=actor,
            payload=payload,
            prev_hash=prev_hash,
            curr_hash=curr_hash,
        )

        self._chain.append(entry)

        # Append to persistent disk storage
        try:
            with open(self._persistence_file, "a", encoding="utf-8") as f:
                f.write(json.dumps(entry.to_dict()) + "\n")
        except Exception as e:
            logger.warning(f"Could not persist audit record to disk: {e}")

        logger.info(f"Audit log #{sequence} recorded [{event_type}] hash={curr_hash[:10]}...")
        return entry

    def get_entries(
        self,
        limit: int = 50,
        event_type: Optional[str] = None,
    ) -> List[AuditEvent]:
        if event_type:
            filtered = [e for e in self._chain if e.event_type == event_type]
            return list(reversed(filtered[-limit:]))
        return list(reversed(self._chain[-limit:]))

    def verify_chain_integrity(self) -> Tuple[bool, Optional[str]]:
        """
        Cryptographically validates the entire audit chain from genesis to head.
        Returns (True, None) if completely tamper-free, or (False, reason) if corrupted.
        """
        if not self._chain:
            return True, None

        expected_prev = GENESIS_HASH
        for idx, entry in enumerate(self._chain):
            seq = idx + 1
            if entry.sequence != seq:
                return False, f"Sequence gap at index {idx}: expected {seq}, got {entry.sequence}"

            if entry.prev_hash != expected_prev:
                return (
                    False,
                    f"Hash link broken at sequence #{seq}: prev_hash '{entry.prev_hash[:12]}...' != expected '{expected_prev[:12]}...'",
                )

            recomputed = self._compute_hash(
                prev_hash=entry.prev_hash,
                sequence=entry.sequence,
                timestamp_ms=entry.timestamp_ms,
                event_type=entry.event_type,
                actor=entry.actor,
                payload=entry.payload,
            )

            if recomputed != entry.curr_hash:
                return (
                    False,
                    f"Tampered record at sequence #{seq}: recomputed hash '{recomputed[:12]}...' != recorded '{entry.curr_hash[:12]}...'",
                )

            expected_prev = entry.curr_hash

        return True, None


audit_service = AuditService()

