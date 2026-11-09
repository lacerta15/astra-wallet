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


class OpenAIProvider(BaseAIProvider):
    def __init__(self, api_key: str, default_model: str = "gpt-4o", base_url: Optional[str] = None):
        self.api_key = api_key
        self.default_model = default_model
        self.base_url = (base_url or "").rstrip("/")

    @property
    def provider_name(self) -> str:
        return "openai"

    async def complete(
        self,
        messages: List[ChatMessage],
        tools: Optional[List[ToolDefinition]] = None,
        temperature: float = 0.2,
        max_tokens: int = 2048,
        model: Optional[str] = None,
    ) -> AICompletionResult:
        selected_model = model or self.default_model
        url = f"{self.base_url}/chat/completions" if self.base_url else "https://api.openai.com/v1/chat/completions"

        formatted_messages = []
        for msg in messages:
            msg_dict: Dict[str, Any] = {"role": msg.role.value}
            if msg.content is not None:
                msg_dict["content"] = msg.content
            if msg.tool_calls:
                msg_dict["tool_calls"] = [
                    {
                        "id": tc.id,
                        "type": "function",
                        "function": {
                            "name": tc.name,
                            "arguments": json.dumps(tc.arguments),
                        },
                    }
                    for tc in msg.tool_calls
                ]
            if msg.tool_call_id:
                msg_dict["tool_call_id"] = msg.tool_call_id
            if msg.name:
                msg_dict["name"] = msg.name
            formatted_messages.append(msg_dict)

        body: Dict[str, Any] = {
            "model": selected_model,
            "messages": formatted_messages,
            "temperature": temperature,
            "max_tokens": max_tokens,
        }

        if tools:
            body["tools"] = [
                {
                    "type": "function",
                    "function": {
                        "name": t.name,
                        "description": t.description,
                        "parameters": t.parameters,
                    },
                }
                for t in tools
            ]

        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json",
        }

        start_time = time.time()
        timeout = httpx.Timeout(10.0, connect=3.0)
        async with httpx.AsyncClient(timeout=timeout) as client:
            resp = await client.post(url, json=body, headers=headers)
            latency_ms = (time.time() - start_time) * 1000

            if resp.status_code != 200:
                logger.error(f"OpenAI API error {resp.status_code}: {resp.text}")
                raise RuntimeError(f"OpenAI API error ({resp.status_code}): {resp.text}")

            data = resp.json()

        choice = data.get("choices", [{}])[0]
        message_data = choice.get("message", {})
        finish_reason = choice.get("finish_reason", "stop")

        tool_calls: List[ToolCall] = []
        for tc in message_data.get("tool_calls", []):
            func = tc.get("function", {})
            try:
                args = json.loads(func.get("arguments", "{}"))
            except Exception:
                args = {}
            tool_calls.append(
                ToolCall(
                    id=tc.get("id", f"call_{int(time.time() * 1000)}"),
                    name=func.get("name", ""),
                    arguments=args,
                )
            )

        usage = data.get("usage", {})
        prompt_tokens = usage.get("prompt_tokens", 0)
        completion_tokens = usage.get("completion_tokens", 0)

        return AICompletionResult(
            content=message_data.get("content"),
            tool_calls=tool_calls,
            token_usage=TokenUsage(
                prompt_tokens=prompt_tokens,
                completion_tokens=completion_tokens,
                total_tokens=prompt_tokens + completion_tokens,
            ),
            finish_reason=finish_reason,
            provider="openai",
            model=selected_model,
            latency_ms=latency_ms,
        )

