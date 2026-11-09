import time
from typing import Dict, List, Optional
from app.agents.providers.base import (
    AICompletionResult,
    BaseAIProvider,
    ChatMessage,
    TokenUsage,
    ToolDefinition,
)
from app.agents.providers.claude_provider import AnthropicProvider
from app.agents.providers.gemini_provider import GeminiProvider
from app.agents.providers.mock_provider import MockAIProvider
from app.agents.providers.openai_provider import OpenAIProvider
from app.core.config import settings
from app.core.logging import logger


class AIProviderRouter:
    def __init__(self):
        self._providers: Dict[str, BaseAIProvider] = {}
        self._circuit_open_until: Dict[str, float] = {}
        self._total_usage = TokenUsage()
        self._setup_providers()

    def _setup_providers(self):
        # Register Mock provider (always available)
        self.register_provider(MockAIProvider())

        # Register Gemini if configured
        if settings.GEMINI_API_KEY:
            self.register_provider(GeminiProvider(settings.GEMINI_API_KEY, settings.GEMINI_MODEL))

        # Register OpenAI if configured
        if settings.OPENAI_API_KEY:
            self.register_provider(
                OpenAIProvider(
                    api_key=settings.OPENAI_API_KEY,
                    default_model=settings.OPENAI_MODEL,
                    base_url=settings.OPENAI_BASE_URL,
                )
            )

        # Register Anthropic if configured
        if settings.ANTHROPIC_API_KEY:
            self.register_provider(AnthropicProvider(settings.ANTHROPIC_API_KEY, settings.ANTHROPIC_MODEL))

    def register_provider(self, provider: BaseAIProvider):
        self._providers[provider.provider_name.lower()] = provider
        logger.info(f"Registered AI Provider: {provider.provider_name}")

    def get_provider(self, name: Optional[str] = None) -> BaseAIProvider:
        target = (name or settings.DEFAULT_AI_PROVIDER).lower()
        if target in self._providers:
            return self._providers[target]

        # Dynamic on-demand provider instantiation
        if target == "9router":
            return OpenAIProvider(
                api_key=settings.OPENAI_API_KEY or "none",
                default_model=settings.OPENAI_MODEL,
                base_url=settings.OPENAI_BASE_URL or "http://localhost:11434/v1"
            )
        if target == "openrouter":
            return OpenAIProvider(
                api_key=getattr(settings, "OPENROUTER_API_KEY", "") or "none",
                default_model="anthropic/claude-3.5-sonnet",
                base_url="https://openrouter.ai/api/v1"
            )
        if target in ("anthropic", "claude"):
            return AnthropicProvider(
                api_key=settings.ANTHROPIC_API_KEY or "none",
                default_model=settings.ANTHROPIC_MODEL
            )

        # Fallback to mock provider
        if "mock" in self._providers:
            logger.warning(f"Requested provider '{target}' not available, falling back to 'mock'")
            return self._providers["mock"]

        raise ValueError(f"No AI provider available matching '{target}'")

    async def route_completion(
        self,
        messages: List[ChatMessage],
        tools: Optional[List[ToolDefinition]] = None,
        provider_name: Optional[str] = None,
        model: Optional[str] = None,
        temperature: float = 0.2,
        max_tokens: int = 2048,
    ) -> AICompletionResult:
        target_name = (provider_name or settings.DEFAULT_AI_PROVIDER).lower()
        now = time.time()

        # Check circuit breaker
        if target_name in self._circuit_open_until and now < self._circuit_open_until[target_name]:
            if "mock" in self._providers:
                logger.info(f"Circuit open for '{target_name}', routing directly to MockAIProvider")
                fallback = self._providers["mock"]
                return await fallback.complete(
                    messages=messages,
                    tools=tools,
                    temperature=temperature,
                    max_tokens=max_tokens,
                )

        provider = self.get_provider(target_name)

        try:
            result = await provider.complete(
                messages=messages,
                tools=tools,
                temperature=temperature,
                max_tokens=max_tokens,
                model=model,
            )
        except Exception as e:
            logger.error(f"Error from provider {provider.provider_name}: {e}")
            # Trip circuit breaker for 45s
            self._circuit_open_until[target_name] = now + 45.0
            
            # If primary provider failed and it wasn't mock, attempt fallback to mock
            if provider.provider_name != "mock" and "mock" in self._providers:
                logger.warning("Failing over to MockAIProvider due to upstream provider error")
                fallback = self._providers["mock"]
                result = await fallback.complete(
                    messages=messages,
                    tools=tools,
                    temperature=temperature,
                    max_tokens=max_tokens,
                )
            else:
                raise

        # Accumulate telemetry
        self._total_usage.prompt_tokens += result.token_usage.prompt_tokens
        self._total_usage.completion_tokens += result.token_usage.completion_tokens
        self._total_usage.total_tokens += result.token_usage.total_tokens

        return result

    def get_cumulative_token_usage(self) -> TokenUsage:
        return self._total_usage


ai_router = AIProviderRouter()

