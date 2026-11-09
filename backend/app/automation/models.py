from enum import Enum
from typing import Any, Dict, Optional
from pydantic import BaseModel, Field
import time
import uuid


class TriggerType(str, Enum):
    PRICE_ABOVE = "PRICE_ABOVE"
    PRICE_BELOW = "PRICE_BELOW"
    VOLUME_SPIKE_PCT = "VOLUME_SPIKE_PCT"
    SMART_MONEY_BUY = "SMART_MONEY_BUY"


class ActionType(str, Enum):
    NOTIFY_USER = "NOTIFY_USER"
    QUEUE_APPROVAL = "QUEUE_APPROVAL"
    EXECUTE_SWAP = "EXECUTE_SWAP"


class RuleStatus(str, Enum):
    ACTIVE = "ACTIVE"
    PAUSED = "PAUSED"
    TRIGGERED = "TRIGGERED"
    DISABLED = "DISABLED"


class AutomationRule(BaseModel):
    rule_id: str = Field(default_factory=lambda: f"rule_{uuid.uuid4().hex[:8]}")
    name: str
    token_mint: str
    token_symbol: str
    trigger_type: TriggerType
    threshold_value: float = Field(..., description="Target price, percentage volume surge, or threshold")
    action_type: ActionType
    action_payload: Dict[str, Any] = Field(default_factory=dict)
    status: RuleStatus = RuleStatus.ACTIVE
    created_at_ms: int = Field(default_factory=lambda: int(time.time() * 1000))
    last_triggered_at_ms: Optional[int] = None
    trigger_count: int = 0


class TriggerEvaluationResult(BaseModel):
    rule_id: str
    triggered: bool
    reason: str
    action_type: ActionType
    action_result: Optional[Dict[str, Any]] = None
    evaluated_at_ms: int = Field(default_factory=lambda: int(time.time() * 1000))

