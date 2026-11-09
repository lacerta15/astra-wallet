from contextlib import asynccontextmanager
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.api.v1.api import api_router
from app.api.ws.device_ws import router as ws_router
from app.core.config import settings
from app.core.logging import logger, setup_logging


@asynccontextmanager
async def lifespan(app: FastAPI):
    setup_logging()
    logger.info("==================================================")
    logger.info(f"ASTRA Backend starting up [env={settings.ENVIRONMENT}]")
    logger.info("Phase 1A: Core Device Connectivity Initialized")
    logger.info("==================================================")
    yield
    logger.info("ASTRA Backend shutting down")


app = FastAPI(
    title="ASTRA Backend API",
    description="Core Connectivity, Device Pairing & Agent Orchestration Engine",
    version="1.0.0-phase1a",
    lifespan=lifespan,
)

# CORS Middleware
# Per W3C CORS & OWASP API Security: allow_credentials cannot be True when wildcard origin "*" is present
cors_allow_all = "*" in settings.BACKEND_CORS_ORIGINS
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.BACKEND_CORS_ORIGINS,
    allow_credentials=not cors_allow_all,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Mount Routes
@app.get("/", tags=["Root"])
async def root():
    return {
        "service": "ASTRA Backend API",
        "status": "online",
        "environment": settings.ENVIRONMENT,
        "version": "1.0.0-phase1a",
        "docs_url": "/docs",
        "health_url": "/api/v1/health",
        "message": "ASTRA Core Connectivity & AI Agent Orchestration Engine is running.",
    }


app.include_router(api_router, prefix="/api/v1")
app.include_router(ws_router)


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("app.main:app", host=settings.BACKEND_HOST, port=settings.BACKEND_PORT, reload=True)

