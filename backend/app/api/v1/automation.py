from typing import Any, Dict, List
from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel, Field
from app.automation.engine import automation_engine
from app.automation.models import (
    ActionType,
    AutomationRule,
    TriggerEvaluationResult,
    TriggerType,
)
from app.core.security import require_admin_or_device_auth

router = APIRouter(prefix="/automation", tags=["Trading Automation & Rules"])


class CreateRuleRequest(BaseModel):
    name: str = Field(..., min_length=1)
    token_mint: str = Field(..., min_length=32)
    token_symbol: str = Field(..., min_length=1)
    trigger_type: TriggerType
    threshold_value: float
    action_type: ActionType
    action_payload: Dict[str, Any] = Field(default_factory=dict)


class EvaluateRuleRequest(BaseModel):
    priceUsd: float = 0.0
    volumeChangePct: float = 0.0
    smartMoneyEvent: Dict[str, Any] = Field(default_factory=dict)


@router.post("/rules", response_model=AutomationRule)
async def create_rule(
    request: CreateRuleRequest,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Create a new deterministic automation trigger rule."""
    rule = automation_engine.create_rule(
        name=request.name,
        token_mint=request.token_mint,
        token_symbol=request.token_symbol,
        trigger_type=request.trigger_type,
        threshold_value=request.threshold_value,
        action_type=request.action_type,
        action_payload=request.action_payload,
    )
    return rule


@router.get("/rules", response_model=List[AutomationRule])
async def list_rules(
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """List all registered automation rules."""
    return automation_engine.list_rules()


@router.get("/rules/{rule_id}", response_model=AutomationRule)
async def get_rule(
    rule_id: str,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Retrieve rule details by ID."""
    rule = automation_engine.get_rule(rule_id)
    if not rule:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Rule not found")
    return rule


@router.delete("/rules/{rule_id}")
async def delete_rule(
    rule_id: str,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Delete an automation rule."""
    deleted = automation_engine.delete_rule(rule_id)
    if not deleted:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Rule not found")
    return {"success": True, "rule_id": rule_id}


@router.post("/rules/{rule_id}/evaluate", response_model=TriggerEvaluationResult)
async def evaluate_rule(
    rule_id: str,
    payload: EvaluateRuleRequest,
    auth: Dict[str, Any] = Depends(require_admin_or_device_auth),
):
    """Evaluate market conditions against a specific rule."""
    result = await automation_engine.evaluate_rule(
        rule_id=rule_id,
        market_data=payload.model_dump(),
    )
    return result

