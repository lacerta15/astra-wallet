import asyncio
from typing import Any, Dict, List, Optional
from fastapi import APIRouter, Depends, Query
from app.core.security import require_admin_or_device_auth
from app.services.audit_service import audit_service

router = APIRouter(prefix="/audit", tags=["Cryptographic Audit Trail"])


@router.get("/logs")
async def get_audit_logs(
    limit: int = Query(50, ge=1, le=200),
    event_type: Optional[str] = Query(None),
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
) -> List[Dict[str, Any]]:
    """Retrieve audit log entries in reverse chronological order."""
    entries = audit_service.get_entries(limit=limit, event_type=event_type)
    return [e.to_dict() for e in entries]


@router.get("/verify")
async def verify_audit_trail_integrity(
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
) -> Dict[str, Any]:
    """Cryptographically verify the hash chain integrity of the entire audit log."""
    is_valid, error = await asyncio.to_thread(audit_service.verify_chain_integrity)
    return {
        "valid": is_valid,
        "total_entries": len(audit_service._chain),
        "error": error,
        "head_hash": audit_service._chain[-1].curr_hash if audit_service._chain else None,
        "genesis_hash": audit_service._chain[0].curr_hash if audit_service._chain else None,
    }


