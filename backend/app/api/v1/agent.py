import ipaddress
from typing import Any, Dict, List, Optional
from urllib.parse import urlparse
import httpx
from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel, Field
from app.agents.orchestrator import agent_orchestrator
from app.agents.provider_router import ai_router
from app.agents.providers.gemini_provider import GeminiProvider
from app.agents.providers.openai_provider import OpenAIProvider
from app.core.config import settings
from app.core.security import require_admin_or_device_auth
from app.schemas.agent import (
    AgentChatRequest,
    AgentChatResponse,
    AgentStepSchema,
    SkillSchema,
)
from app.skills.registry import skill_registry

router = APIRouter(prefix="/agent", tags=["AI Agent & Skills"])


class AIConfigSchema(BaseModel):
    provider: str
    openai_base_url: str
    openai_model: str
    has_openai_key: bool
    gemini_model: str
    has_gemini_key: bool


class AIConfigUpdateRequest(BaseModel):
    provider: str = Field(..., description="'openai', 'gemini', 'anthropic', 'mock'")
    openai_base_url: Optional[str] = None
    openai_api_key: Optional[str] = None
    openai_model: Optional[str] = None
    gemini_api_key: Optional[str] = None
    gemini_model: Optional[str] = None


class TestConnectionRequest(BaseModel):
    base_url: str
    api_key: Optional[str] = None


@router.post("/chat", response_model=AgentChatResponse)
async def chat_with_agent(request: AgentChatRequest):
    """
    Submit a prompt to the ASTRA Agent Orchestrator.
    The agent classifies intent, retrieves device context, selects skills,
    evaluates security policies, executes actions, and synthesizes a response.
    """
    try:
        result = await agent_orchestrator.run(
            query=request.query,
            device_id=request.device_id,
            session_id=request.session_id,
            provider_name=request.provider,
            model=request.model,
            context_override=request.context,
        )

        steps_schema = []
        for s in result.steps:
            steps_schema.append(
                AgentStepSchema(
                    iteration=s.iteration,
                    tool_name=s.tool_call.name if s.tool_call else None,
                    tool_arguments=s.tool_call.arguments if s.tool_call else None,
                    policy_allowed=s.policy_allowed,
                    policy_reason=s.policy_reason,
                    skill_result=s.skill_result,
                )
            )

        return AgentChatResponse(
            session_id=result.session_id,
            response=result.response_text,
            provider=result.provider,
            model=result.model,
            steps_count=len(result.steps),
            steps=steps_schema,
            tokens={
                "prompt": result.token_usage.prompt_tokens,
                "completion": result.token_usage.completion_tokens,
                "total": result.token_usage.total_tokens,
            },
            latency_ms=round(result.total_latency_ms, 2),
        )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Agent orchestration failed: {str(e)}",
        )


@router.get("/skills", response_model=List[SkillSchema])
async def list_registered_skills():
    """List all active skills registered in the allowlisted tool registry."""
    skills = skill_registry.list_skills()
    return [
        SkillSchema(
            skill_id=s.skill_id,
            name=s.name,
            version=s.version,
            category=s.category.value,
            risk_level=s.risk_level.value,
            description=s.description,
            parameters=s.parameters_schema,
        )
        for s in skills
    ]


@router.get("/providers")
async def list_ai_providers():
    """List available AI providers and token usage."""
    usage = ai_router.get_cumulative_token_usage()
    return {
        "default_provider": settings.DEFAULT_AI_PROVIDER,
        "available_providers": list(ai_router._providers.keys()),
        "cumulative_token_usage": {
            "prompt_tokens": usage.prompt_tokens,
            "completion_tokens": usage.completion_tokens,
            "total_tokens": usage.total_tokens,
        },
    }


@router.get("/config", response_model=AIConfigSchema)
async def get_ai_config():
    """Get active AI configuration status."""
    return AIConfigSchema(
        provider=settings.DEFAULT_AI_PROVIDER,
        openai_base_url=settings.OPENAI_BASE_URL,
        openai_model=settings.OPENAI_MODEL,
        has_openai_key=bool(settings.OPENAI_API_KEY),
        gemini_model=settings.GEMINI_MODEL,
        has_gemini_key=bool(settings.GEMINI_API_KEY),
    )


@router.post("/config")
async def update_ai_config(
    payload: AIConfigUpdateRequest,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Dynamically update AI configuration with required authorization."""
    settings.DEFAULT_AI_PROVIDER = payload.provider.lower()

    if payload.openai_base_url:
        settings.OPENAI_BASE_URL = payload.openai_base_url.rstrip("/")
    if payload.openai_api_key:
        settings.OPENAI_API_KEY = payload.openai_api_key
    if payload.openai_model:
        settings.OPENAI_MODEL = payload.openai_model

    if payload.gemini_api_key:
        settings.GEMINI_API_KEY = payload.gemini_api_key
    if payload.gemini_model:
        settings.GEMINI_MODEL = payload.gemini_model

    # Re-register OpenAI provider with updated parameters
    if settings.OPENAI_API_KEY or settings.OPENAI_BASE_URL:
        ai_router.register_provider(
            OpenAIProvider(
                api_key=settings.OPENAI_API_KEY or "none",
                default_model=settings.OPENAI_MODEL,
                base_url=settings.OPENAI_BASE_URL,
            )
        )

    # Re-register Gemini provider if configured
    if settings.GEMINI_API_KEY:
        ai_router.register_provider(
            GeminiProvider(settings.GEMINI_API_KEY, settings.GEMINI_MODEL)
        )

    return {
        "success": True,
        "message": f"AI provider updated to '{settings.DEFAULT_AI_PROVIDER}'",
        "active_base_url": settings.OPENAI_BASE_URL,
        "active_model": settings.OPENAI_MODEL,
    }


def _is_safe_ai_url(url_str: str, allow_local: Optional[bool] = None) -> bool:
    """Validate target URL to prevent SSRF vulnerabilities."""
    try:
        parsed = urlparse(url_str)
        if parsed.scheme not in ("http", "https"):
            return False
        host = parsed.hostname
        if not host:
            return False

        # Block cloud metadata endpoints unconditionally
        if host.lower() in ("169.254.169.254", "metadata.google.internal", "instance-data"):
            return False

        # Determine if local loopback/private ranges are allowed
        if allow_local is None:
            allow_local = settings.ENVIRONMENT.lower() == "development"

        try:
            ip = ipaddress.ip_address(host)
            if ip.is_link_local or str(ip) == "169.254.169.254":
                return False
            if not allow_local:
                if ip.is_private or ip.is_loopback or ip.is_reserved or ip.is_multicast:
                    return False
        except ValueError:
            if not allow_local:
                if host.lower() in ("localhost", "127.0.0.1", "::1"):
                    return False
        return True
    except Exception:
        return False


@router.post("/test-connection")
async def test_ai_connection(
    payload: TestConnectionRequest,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Test connectivity to 9Router or OpenAI-compatible endpoint with SSRF protections."""
    target_url = payload.base_url.rstrip("/")

    # SSRF Guardrail validation
    if not _is_safe_ai_url(target_url):
        return {
            "reachable": False,
            "status_code": 400,
            "message": "Permintaan koneksi ditolak: Target URL tidak diizinkan (Proteksi SSRF).",
        }

    models_url = f"{target_url}/models" if not target_url.endswith("/models") else target_url

    headers = {"User-Agent": "ASTRA-Agent/2.4"}
    if payload.api_key:
        headers["Authorization"] = f"Bearer {payload.api_key}"

    try:
        timeout = httpx.Timeout(4.0, connect=3.0)
        async with httpx.AsyncClient(timeout=timeout) as client:
            resp = await client.get(models_url, headers=headers)
            return {
                "reachable": True,
                "status_code": resp.status_code,
                "message": f"Server 9Router terhubung! Status HTTP: {resp.status_code}",
            }
    except Exception as e:
        return {
            "reachable": False,
            "status_code": 0,
            "message": f"Gagal terhubung ke {target_url} ({str(e)})",
        }

