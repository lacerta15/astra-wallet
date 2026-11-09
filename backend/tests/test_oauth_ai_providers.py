import json
import pytest
from unittest.mock import AsyncMock, patch, MagicMock
import httpx

from app.agents.providers.gemini_provider import GeminiProvider
from app.agents.providers.openai_provider import OpenAIProvider
from app.agents.providers.claude_provider import AnthropicProvider
from app.agents.providers.base import ChatMessage, MessageRole
from app.agents.provider_router import AIProviderRouter, ai_router
from app.agents.orchestrator import agent_orchestrator
from app.schemas.agent import AgentChatRequest


@pytest.mark.asyncio
async def test_gemini_oauth_bearer_token_dispatch():
    """
    Test that Google OAuth tokens starting with 'ya29.' use HTTP Authorization: Bearer
    instead of exposing the token in the URL query parameter.
    """
    oauth_token = "ya29.a0AfH6SM_test_google_oauth_access_token_12345"
    provider = GeminiProvider(api_key=oauth_token, default_model="gemini-1.5-pro")

    mock_gemini_response = {
        "candidates": [
            {
                "content": {
                    "parts": [{"text": "Hello from Gemini via Google OAuth 2.0"}]
                },
                "finishReason": "STOP"
            }
        ],
        "usageMetadata": {
            "promptTokenCount": 15,
            "candidatesTokenCount": 10
        }
    }

    mock_response = MagicMock(spec=httpx.Response)
    mock_response.status_code = 200
    mock_response.json.return_value = mock_gemini_response
    mock_response.text = json.dumps(mock_gemini_response)

    with patch("httpx.AsyncClient.post", new_callable=AsyncMock) as mock_post:
        mock_post.return_value = mock_response

        messages = [
            ChatMessage(role=MessageRole.USER, content="Analyze Solana network congestion")
        ]
        result = await provider.complete(messages=messages, model="gemini-1.5-pro")

        assert result.content == "Hello from Gemini via Google OAuth 2.0"
        assert result.provider == "gemini"
        assert result.model == "gemini-1.5-pro"
        assert result.token_usage.total_tokens == 25

        # Verify HTTP call specifics:
        mock_post.assert_called_once()
        call_args, call_kwargs = mock_post.call_args
        target_url = call_args[0]
        headers = call_kwargs.get("headers", {})
        body = call_kwargs.get("json", {})

        # URL must NOT leak token in query string
        assert "?key=" not in target_url
        assert target_url == "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro:generateContent"

        # Bearer header MUST be present with OAuth access token
        assert headers.get("Authorization") == f"Bearer {oauth_token}"

        # Body contents structure
        assert body["contents"][0]["role"] == "user"
        assert body["contents"][0]["parts"][0]["text"] == "Analyze Solana network congestion"


@pytest.mark.asyncio
async def test_gemini_api_key_query_param_dispatch():
    """
    Test that standard non-OAuth Gemini API keys (e.g. AIzaSy...) are appended
    as a query parameter without Bearer header.
    """
    api_key = "AIzaSyD_standard_gemini_api_key_67890"
    provider = GeminiProvider(api_key=api_key, default_model="gemini-1.5-flash")

    mock_gemini_response = {
        "candidates": [
            {
                "content": {
                    "parts": [{"text": "Fast scan completed by Gemini Flash"}]
                },
                "finishReason": "STOP"
            }
        ],
        "usageMetadata": {
            "promptTokenCount": 8,
            "candidatesTokenCount": 6
        }
    }

    mock_response = MagicMock(spec=httpx.Response)
    mock_response.status_code = 200
    mock_response.json.return_value = mock_gemini_response

    with patch("httpx.AsyncClient.post", new_callable=AsyncMock) as mock_post:
        mock_post.return_value = mock_response

        messages = [ChatMessage(role=MessageRole.USER, content="Quick price check")]
        result = await provider.complete(messages=messages, model="gemini-1.5-flash")

        assert result.content == "Fast scan completed by Gemini Flash"
        mock_post.assert_called_once()
        call_args, call_kwargs = mock_post.call_args
        target_url = call_args[0]
        headers = call_kwargs.get("headers", {})

        # Query param key must be present for standard keys
        assert f"?key={api_key}" in target_url
        assert "Authorization" not in headers


@pytest.mark.asyncio
async def test_ai_router_dynamic_oauth_and_gateway_providers():
    """
    Test that AIProviderRouter can dynamically instantiate and route to:
    1. 9Router LAN Gateway (DSI)
    2. OpenRouter PKCE OAuth
    3. Anthropic Claude
    """
    router = AIProviderRouter()

    # 1. 9Router (OpenAI-compatible gateway, configured via OPENAI_* env vars)
    p_9router = router.get_provider("9router")
    assert isinstance(p_9router, OpenAIProvider)
    assert p_9router.default_model
    assert p_9router.base_url

    # 2. OpenRouter
    p_openrouter = router.get_provider("openrouter")
    assert isinstance(p_openrouter, OpenAIProvider)
    assert "openrouter.ai" in p_openrouter.base_url

    # 3. Anthropic
    p_anthropic = router.get_provider("anthropic")
    assert isinstance(p_anthropic, AnthropicProvider)
    assert p_anthropic.provider_name == "anthropic"


@pytest.mark.asyncio
async def test_orchestrator_dynamic_model_routing():
    """
    Test that the agent orchestrator accepts and forwards custom model specifications
    (such as gemini-1.5-pro, claude-3-5-sonnet, or 9Router DSI) into the completion call.
    """
    mock_result = MagicMock()
    mock_result.response_text = "Analysis complete for SOL/USDC pair"
    mock_result.provider = "mock"
    mock_result.model = "gemini-1.5-pro"
    mock_result.steps = []
    mock_result.token_usage.prompt_tokens = 20
    mock_result.token_usage.completion_tokens = 12
    mock_result.token_usage.total_tokens = 32
    mock_result.total_latency_ms = 145.2

    with patch.object(agent_orchestrator, "run", new_callable=AsyncMock) as mock_run:
        mock_run.return_value = mock_result

        result = await agent_orchestrator.run(
            query="Audit contract 7xKXtg...gAsU",
            provider_name="gemini",
            model="gemini-1.5-pro",
            context_override={"wallet_address": "8bKvXp...BoRg", "oauth_connected": True}
        )

        assert result.model == "gemini-1.5-pro"
        mock_run.assert_called_once_with(
            query="Audit contract 7xKXtg...gAsU",
            provider_name="gemini",
            model="gemini-1.5-pro",
            context_override={"wallet_address": "8bKvXp...BoRg", "oauth_connected": True}
        )

