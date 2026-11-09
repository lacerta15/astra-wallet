from datetime import datetime, timezone
from fastapi import APIRouter

router = APIRouter(tags=["Health"])


@router.get("/health")
async def health_check():
    return {
        "status": "healthy",
        "service": "astra-backend",
        "version": "1.0.0-phase1a",
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }

