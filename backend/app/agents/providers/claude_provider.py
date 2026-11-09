import json
import time
from typing import Any, Dict, List, Optional
import httpx
from app.agents.providers.base import (
    AICompletionResult,
    BaseAIProvider,
    ChatMessage,
    MessageRole,
    TokenUsage,
    ToolCall,
    ToolDefinition,
)
from app.core.logging import logger


class AnthropicProvider(BaseAIProvider):
    def __init__(self, api_key: str, default_model: str = "claude-3-5-sonnet-20241022"):
        self.api_key = api_key
        self.default_model = default_model

    @property
    def provider_name(self) -> str:
        return "anthropic"

    async def complete(
        self,
        messages: List[ChatMessage],
        tools: Optional[List[ToolDefinition]] = None,
        temperature: float = 0.2,
        max_tokens: int = 2048,
        model: Optional[str] = None,
    ) -> AICompletionResult:
        selected_model = model or self.default_model
        url = "https://api.anthropic.com/v1/messages"

        system_prompt = None
        formatted_messages = []

        for msg in messages:
            if msg.role == MessageRole.SYSTEM:
                system_prompt = msg.content
            elif msg.role in [MessageRole.USER, MessageRole.ASSISTANT]:
                role_str = "user" if msg.role == MessageRole.USER else "assistant"
                content_blocks = []
                if msg.content:
                    content_blocks.append({"type": "text", "text": msg.content})
                if msg.tool_calls:
                    for tc in msg.tool_calls:
                        content_blocks.append({
                            "type": "tool_use",
                            "id": tc.id,
                            "name": tc.name,
                            "input": tc.arguments,
                        })
                formatted_messages.append({"role": role_str, "content": content_blocks})
            elif msg.role == MessageRole.TOOL:
                formatted_messages.append({
                    "role": "user",
                    "content": [{
                        "type": "tool_result",
                        "tool_use_id": msg.tool_call_id or "call_unknown",
                        "content": msg.content or "",
                    }]
                })

        body: Dict[str, Any] = {
            "model": selected_model,
            "messages": formatted_messages,
            "max_tokens": max_tokens,
            "temperature": temperature,
        }
        if system_prompt:
            body["system"] = system_prompt

        if tools:
            body["tools"] = [
                {
                    "name": t.name,
                    "description": t.description,
                    "input_schema": t.parameters,
                }
                for t in tools
            ]

        headers = {
            "x-api-key": self.api_key,
            "anthropic-version": "2023-06-01",
            "content-type": "application/json",
        }

        start_time = time.time()
        async with httpx.AsyncClient(timeout=30.0) as client:
            resp = await client.post(url, json=body, headers=headers)
            latency_ms = (time.time() - start_time) * 1000

            if resp.status_code != 200:
                logger.error(f"Anthropic API error {resp.status_code}: {resp.text}")
                raise RuntimeError(f"Anthropic API error ({resp.status_code}): {resp.text}")

            data = resp.json()

        text_content = ""
        tool_calls: List[ToolCall] = []

        for block in data.get("content", []):
            if block.get("type") == "text":
                text_content += block.get("text", "")
            elif block.get("type") == "tool_use":
                tool_calls.append(
                    ToolCall(
                        id=block.get("id", f"call_{int(time.time() * 1000)}"),
                        name=block.get("name", ""),
                        arguments=block.get("input", {}),
                    )
                )

        usage = data.get("usage", {})
        prompt_tokens = usage.get("input_tokens", 0)
        completion_tokens = usage.get("output_tokens", 0)

        return AICompletionResult(
            content=text_content if text_content else None,
            tool_calls=tool_calls,
            token_usage=TokenUsage(
                prompt_tokens=prompt_tokens,
                completion_tokens=completion_tokens,
                total_tokens=prompt_tokens + completion_tokens,
            ),
            finish_reason=data.get("stop_reason", "stop"),
            provider="anthropic",
            model=selected_model,
            latency_ms=latency_ms,
        )

