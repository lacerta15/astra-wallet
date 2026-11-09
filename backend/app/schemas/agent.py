from typing import Any, Dict, List, Optional
from pydantic import BaseModel, Field


class AgentChatRequest(BaseModel):
    query: str = Field(..., min_length=1, description="Natural language prompt for ASTRA agent")
    device_id: Optional[str] = Field(None, description="Optional target device ID")
    session_id: Optional[str] = Field(None, description="Optional conversation session ID")
    provider: Optional[str] = Field(None, description="Optional override for AI provider ('gemini', 'openai', 'anthropic', '9router', 'openrouter', 'mock')")
    model: Optional[str] = Field(None, description="Optional specific model override (e.g. 'DSI', 'gpt-4o', 'gemini-1.5-flash', 'claude-3-5-sonnet')")
    context: Optional[Dict[str, Any]] = Field(default_factory=dict, description="Additional context parameters")


class AgentStepSchema(BaseModel):
    iteration: int
    tool_name: Optional[str] = None
    tool_arguments: Optional[Dict[str, Any]] = None
    policy_allowed: bool
    policy_reason: Optional[str] = None
    skill_result: Optional[Dict[str, Any]] = None


class AgentChatResponse(BaseModel):
    session_id: str
    response: str
    provider: str
    model: str
    steps_count: int
    steps: List[AgentStepSchema] = []
    tokens: Dict[str, int]
    latency_ms: float


class SkillSchema(BaseModel):
    skill_id: str
    name: str
    version: str
    category: str
    risk_level: str
    description: str
    parameters: Dict[str, Any]

