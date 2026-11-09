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


class GeminiProvider(BaseAIProvider):
    def __init__(self, api_key: str, default_model: str = "gemini-1.5-pro"):
        self.api_key = api_key
        self.default_model = default_model

    @property
    def provider_name(self) -> str:
        return "gemini"

    async def complete(
        self,
        messages: List[ChatMessage],
        tools: Optional[List[ToolDefinition]] = None,
        temperature: float = 0.2,
        max_tokens: int = 2048,
        model: Optional[str] = None,
    ) -> AICompletionResult:
        selected_model = model or self.default_model
        is_oauth = self.api_key.startswith("ya29.") or "oauth" in self.api_key.lower()
        if is_oauth:
            url = f"https://generativelanguage.googleapis.com/v1beta/models/{selected_model}:generateContent"
            headers = {"Authorization": f"Bearer {self.api_key}"}
        else:
            url = f"https://generativelanguage.googleapis.com/v1beta/models/{selected_model}:generateContent?key={self.api_key}"
            headers = {}

        # 1. Format Gemini contents
        contents = []
        system_instruction = None

        for msg in messages:
            if msg.role == MessageRole.SYSTEM:
                system_instruction = {"parts": [{"text": msg.content or ""}]}
            elif msg.role == MessageRole.USER:
                contents.append({"role": "user", "parts": [{"text": msg.content or ""}]})
            elif msg.role == MessageRole.ASSISTANT:
                parts = []
                if msg.content:
                    parts.append({"text": msg.content})
                if msg.tool_calls:
                    for tc in msg.tool_calls:
                        parts.append({
                            "functionCall": {
                                "name": tc.name,
                                "args": tc.arguments,
                            }
                        })
                contents.append({"role": "model", "parts": parts})
            elif msg.role == MessageRole.TOOL:
                contents.append({
                    "role": "function",
                    "parts": [{
                        "functionResponse": {
                            "name": msg.name or "tool_result",
                            "response": {"output": msg.content or ""},
                        }
                    }]
                })

        body: Dict[str, Any] = {
            "contents": contents,
            "generationConfig": {
                "temperature": temperature,
                "maxOutputTokens": max_tokens,
            }
        }
        if system_instruction:
            body["systemInstruction"] = system_instruction

        if tools:
            func_decls = []
            for t in tools:
                func_decls.append({
                    "name": t.name,
                    "description": t.description,
                    "parameters": t.parameters,
                })
            body["tools"] = [{"functionDeclarations": func_decls}]

        start_time = time.time()
        async with httpx.AsyncClient(timeout=30.0) as client:
            resp = await client.post(url, json=body, headers=headers)
            latency_ms = (time.time() - start_time) * 1000

            if resp.status_code != 200:
                logger.error(f"Gemini API returned error {resp.status_code}: {resp.text}")
                raise RuntimeError(f"Gemini API error ({resp.status_code}): {resp.text}")

            data = resp.json()

        # Parse response
        candidates = data.get("candidates", [])
        if not candidates:
            return AICompletionResult(
                content="",
                provider="gemini",
                model=selected_model,
                latency_ms=latency_ms,
            )

        first = candidates[0]
        content_parts = first.get("content", {}).get("parts", [])
        finish_reason = first.get("finishReason", "stop").lower()

        text_content = ""
        tool_calls: List[ToolCall] = []

        for part in content_parts:
            if "text" in part:
                text_content += part["text"]
            if "functionCall" in part:
                fc = part["functionCall"]
                tool_calls.append(
                    ToolCall(
                        id=f"call_{int(time.time() * 1000)}_{fc.get('name')}",
                        name=fc.get("name", ""),
                        arguments=fc.get("args", {}),
                    )
                )

        usage_meta = data.get("usageMetadata", {})
        prompt_tokens = usage_meta.get("promptTokenCount", 0)
        completion_tokens = usage_meta.get("candidatesTokenCount", 0)

        return AICompletionResult(
            content=text_content if text_content else None,
            tool_calls=tool_calls,
            token_usage=TokenUsage(
                prompt_tokens=prompt_tokens,
                completion_tokens=completion_tokens,
                total_tokens=prompt_tokens + completion_tokens,
            ),
            finish_reason=finish_reason,
            provider="gemini",
            model=selected_model,
            latency_ms=latency_ms,
        )

