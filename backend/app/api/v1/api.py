from fastapi import APIRouter
from app.api.v1.agent import router as agent_router
from app.api.v1.audit import router as audit_router
from app.api.v1.auth import router as auth_router
from app.api.v1.automation import router as automation_router
from app.api.v1.commands import router as commands_router
from app.api.v1.devices import router as devices_router
from app.api.v1.health import router as health_router
from app.api.v1.smart_money import router as smart_money_router
from app.api.v1.trading import router as trading_router
from app.api.v1.nft import router as nft_router

api_router = APIRouter()
api_router.include_router(health_router)
api_router.include_router(auth_router)
api_router.include_router(devices_router)
api_router.include_router(commands_router)
api_router.include_router(agent_router)
api_router.include_router(trading_router)
api_router.include_router(automation_router)
api_router.include_router(smart_money_router)
api_router.include_router(audit_router)
api_router.include_router(nft_router)


