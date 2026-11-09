from typing import Any, Dict
import httpx
from app.automation.engine import automation_engine
from app.automation.models import ActionType, TriggerType
from app.core.config import settings
from app.core.logging import logger
from app.skills.base import RiskLevel, SkillCategory, SkillDefinition
from app.skills.registry import skill_registry


async def handle_create_rule(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    name = args.get("name", "").strip()
    token_mint = args.get("token_mint", "").strip()
    token_symbol = args.get("token_symbol", "").strip().upper()
    trigger_type_str = args.get("trigger_type", "PRICE_ABOVE").upper()
    threshold_value = float(args.get("threshold_value", 0.0))
    action_type_str = args.get("action_type", "NOTIFY_USER").upper()
    action_payload = args.get("action_payload", {})

    if not name or not token_mint or not token_symbol:
        return {"error": "INVALID_ARGUMENT: 'name', 'token_mint', and 'token_symbol' are required"}

    try:
        trigger_type = TriggerType(trigger_type_str)
        action_type = ActionType(action_type_str)
    except ValueError as e:
        return {"error": f"INVALID_ARGUMENT: Invalid trigger or action type: {e}"}

    rule = automation_engine.create_rule(
        name=name,
        token_mint=token_mint,
        token_symbol=token_symbol,
        trigger_type=trigger_type,
        threshold_value=threshold_value,
        action_type=action_type,
        action_payload=action_payload,
    )

    return {
        "status": "CREATED",
        "rule_id": rule.rule_id,
        "name": rule.name,
        "trigger": f"{rule.trigger_type.value} @ {rule.threshold_value}",
        "action": rule.action_type.value,
    }


async def handle_list_rules(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    rules = automation_engine.list_rules()
    return {
        "count": len(rules),
        "rules": [
            {
                "rule_id": r.rule_id,
                "name": r.name,
                "symbol": r.token_symbol,
                "trigger": f"{r.trigger_type.value} @ {r.threshold_value}",
                "action": r.action_type.value,
                "status": r.status.value,
                "trigger_count": r.trigger_count,
            }
            for r in rules
        ],
    }


async def handle_track_wallet(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    address = args.get("address", "").strip()
    label = args.get("label", "").strip()
    tier = args.get("tier", "SMART_MONEY").upper()

    if not address or not label:
        return {"error": "INVALID_ARGUMENT: 'address' and 'label' are required"}

    url = f"{settings.TRADING_SERVICE_URL}/api/v1/smart-money/track"
    try:
        async with httpx.AsyncClient(timeout=10.0) as client:
            resp = await client.post(
                url,
                json={"address": address, "label": label, "tier": tier},
            )
            if resp.status_code == 200:
                return resp.json()
            return {"error": f"Trading service error ({resp.status_code}): {resp.text}"}
    except Exception as e:
        logger.error(f"Failed to track smart money wallet: {e}")
        return {"error": f"Failed to contact trading service: {str(e)}"}


async def handle_get_smart_money_activity(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    address = args.get("address", "").strip()
    limit = int(args.get("limit", 10))

    url = f"{settings.TRADING_SERVICE_URL}/api/v1/smart-money/activity?limit={limit}"
    if address:
        url += f"&address={address}"

    try:
        async with httpx.AsyncClient(timeout=10.0) as client:
            resp = await client.get(url)
            if resp.status_code == 200:
                return {"activity": resp.json()}
            return {"error": f"Trading service error ({resp.status_code}): {resp.text}"}
    except Exception as e:
        logger.error(f"Failed to fetch smart money activity: {e}")
        return {"error": f"Failed to contact trading service: {str(e)}"}


def register_automation_skills() -> None:
    skill_registry.register(
        SkillDefinition(
            skill_id="automation.create_rule",
            name="Create Automation Rule",
            version="1.0.0",
            category=SkillCategory.AUTOMATION,
            description="Create an autonomous price, volume spike, or smart money tracking trigger rule.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "name": {"type": "string", "description": "Descriptive name for rule"},
                    "token_mint": {"type": "string", "description": "Target Solana token mint"},
                    "token_symbol": {"type": "string", "description": "Token ticker symbol (e.g. BONK)"},
                    "trigger_type": {"type": "string", "enum": ["PRICE_ABOVE", "PRICE_BELOW", "VOLUME_SPIKE_PCT", "SMART_MONEY_BUY"]},
                    "threshold_value": {"type": "number", "description": "Threshold target"},
                    "action_type": {"type": "string", "enum": ["NOTIFY_USER", "QUEUE_APPROVAL", "EXECUTE_SWAP"]},
                    "action_payload": {"type": "object", "description": "Additional parameters for action"},
                },
                "required": ["name", "token_mint", "token_symbol", "trigger_type", "threshold_value"],
            },
            risk_level=RiskLevel.LOW,
            handler=handle_create_rule,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="automation.list_rules",
            name="List Automation Rules",
            version="1.0.0",
            category=SkillCategory.AUTOMATION,
            description="List active autonomous trading rules, triggers, and execution statuses.",
            parameters_schema={"type": "object", "properties": {}},
            risk_level=RiskLevel.LOW,
            handler=handle_list_rules,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="smart_money.track_wallet",
            name="Track Smart Money Wallet",
            version="1.0.0",
            category=SkillCategory.CRYPTO_INTELLIGENCE,
            description="Register a high-conviction Solana whale or KOL wallet to monitor for real-time copy trade signals.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "address": {"type": "string", "description": "Solana wallet public key"},
                    "label": {"type": "string", "description": "Human-readable label"},
                    "tier": {"type": "string", "enum": ["WHALE", "KOL", "SNIPER", "SMART_MONEY"]},
                },
                "required": ["address", "label"],
            },
            risk_level=RiskLevel.LOW,
            handler=handle_track_wallet,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="smart_money.get_activity",
            name="Get Smart Money Activity",
            version="1.0.0",
            category=SkillCategory.CRYPTO_INTELLIGENCE,
            description="Retrieve recent on-chain buy and sell trade events executed by tracked smart money wallets.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "address": {"type": "string", "description": "Optional wallet filter"},
                    "limit": {"type": "integer", "description": "Max events to return (default 10)"},
                },
            },
            risk_level=RiskLevel.LOW,
            handler=handle_get_smart_money_activity,
        )
    )

