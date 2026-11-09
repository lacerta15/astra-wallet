import time
from typing import Any, Dict, List, Optional
from app.automation.models import (
    ActionType,
    AutomationRule,
    RuleStatus,
    TriggerEvaluationResult,
    TriggerType,
)
from app.core.logging import logger
from app.services.connection_manager import connection_manager


class AutomationEngine:
    def __init__(self):
        self._rules: Dict[str, AutomationRule] = {}
        self._seed_default_rules()

    def _seed_default_rules(self):
        # Default safety and price triggers
        self.create_rule(
            name="BONK Breakout Surge Alert",
            token_mint="DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
            token_symbol="BONK",
            trigger_type=TriggerType.PRICE_ABOVE,
            threshold_value=0.000040,
            action_type=ActionType.NOTIFY_USER,
            action_payload={"message": "BONK breached $0.000040 resistance level with high momentum."},
        )
        self.create_rule(
            name="WIF Dip Buying Opportunity",
            token_mint="EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
            token_symbol="WIF",
            trigger_type=TriggerType.PRICE_BELOW,
            threshold_value=2.00,
            action_type=ActionType.QUEUE_APPROVAL,
            action_payload={
                "amountSol": 0.5,
                "strategy": "Limit Dip Accumulator",
            },
        )

    def create_rule(
        self,
        name: str,
        token_mint: str,
        token_symbol: str,
        trigger_type: TriggerType,
        threshold_value: float,
        action_type: ActionType,
        action_payload: Optional[Dict[str, Any]] = None,
    ) -> AutomationRule:
        rule = AutomationRule(
            name=name,
            token_mint=token_mint,
            token_symbol=token_symbol,
            trigger_type=trigger_type,
            threshold_value=threshold_value,
            action_type=action_type,
            action_payload=action_payload or {},
        )
        self._rules[rule.rule_id] = rule
        logger.info(f"Created automation rule '{rule.name}' ({rule.rule_id}) for {rule.token_symbol}")
        return rule

    def list_rules(self) -> List[AutomationRule]:
        return list(self._rules.values())

    def get_rule(self, rule_id: str) -> Optional[AutomationRule]:
        return self._rules.get(rule_id)

    def delete_rule(self, rule_id: str) -> bool:
        if rule_id in self._rules:
            del self._rules[rule_id]
            logger.info(f"Deleted automation rule {rule_id}")
            return True
        return False

    async def evaluate_rule(
        self,
        rule_id: str,
        market_data: Dict[str, Any],
    ) -> TriggerEvaluationResult:
        rule = self.get_rule(rule_id)
        if not rule:
            return TriggerEvaluationResult(
                rule_id=rule_id,
                triggered=False,
                reason="Rule not found",
                action_type=ActionType.NOTIFY_USER,
            )

        if rule.status != RuleStatus.ACTIVE:
            return TriggerEvaluationResult(
                rule_id=rule_id,
                triggered=False,
                reason=f"Rule is {rule.status.value}",
                action_type=rule.action_type,
            )

        triggered = False
        reason = ""

        current_price = float(market_data.get("priceUsd", 0.0))
        volume_change_pct = float(market_data.get("volumeChangePct", 0.0))
        smart_money_activity = market_data.get("smartMoneyEvent", None)

        if rule.trigger_type == TriggerType.PRICE_ABOVE:
            if current_price >= rule.threshold_value:
                triggered = True
                reason = f"Current price ${current_price:.8f} is >= threshold ${rule.threshold_value:.8f}"
            else:
                reason = f"Current price ${current_price:.8f} is below target ${rule.threshold_value:.8f}"

        elif rule.trigger_type == TriggerType.PRICE_BELOW:
            if 0 < current_price <= rule.threshold_value:
                triggered = True
                reason = f"Current price ${current_price:.8f} is <= threshold ${rule.threshold_value:.8f}"
            else:
                reason = f"Current price ${current_price:.8f} is above threshold ${rule.threshold_value:.8f}"

        elif rule.trigger_type == TriggerType.VOLUME_SPIKE_PCT:
            if volume_change_pct >= rule.threshold_value:
                triggered = True
                reason = f"Volume surge +{volume_change_pct:.1f}% >= threshold +{rule.threshold_value:.1f}%"
            else:
                reason = f"Volume surge +{volume_change_pct:.1f}% < threshold +{rule.threshold_value:.1f}%"

        elif rule.trigger_type == TriggerType.SMART_MONEY_BUY:
            if smart_money_activity and smart_money_activity.get("type") == "BUY":
                triggered = True
                reason = f"Smart money wallet {smart_money_activity.get('walletLabel', 'Whale')} bought {rule.token_symbol}"
            else:
                reason = "No smart money buy activity detected"

        action_result: Optional[Dict[str, Any]] = None

        if triggered:
            rule.last_triggered_at_ms = int(time.time() * 1000)
            rule.trigger_count += 1
            rule.status = RuleStatus.TRIGGERED

            logger.info(f"Trigger FIRED for rule {rule.rule_id} ({rule.name}): {reason}")

            # Execute configured action
            action_result = await self._execute_action(rule, reason)

        return TriggerEvaluationResult(
            rule_id=rule.rule_id,
            triggered=triggered,
            reason=reason,
            action_type=rule.action_type,
            action_result=action_result,
        )

    async def _execute_action(self, rule: AutomationRule, reason: str) -> Dict[str, Any]:
        """Dispatches action across WebSocket or queues approval."""
        event_payload = {
            "event": "AUTOMATION_TRIGGER",
            "rule_id": rule.rule_id,
            "rule_name": rule.name,
            "token_symbol": rule.token_symbol,
            "token_mint": rule.token_mint,
            "trigger_type": rule.trigger_type.value,
            "action_type": rule.action_type.value,
            "reason": reason,
            "timestamp_ms": int(time.time() * 1000),
        }

        # Broadcast event frame to all connected mobile device agents
        await connection_manager.broadcast_json(event_payload)

        if rule.action_type == ActionType.NOTIFY_USER:
            return {
                "status": "NOTIFIED",
                "message": f"Alert broadcast to paired devices: {reason}",
            }
        elif rule.action_type == ActionType.QUEUE_APPROVAL:
            return {
                "status": "QUEUED_IN_APPROVAL_CENTER",
                "approval_id": f"appr_{rule.rule_id}",
                "amountSol": rule.action_payload.get("amountSol", 0.5),
                "tokenSymbol": rule.token_symbol,
            }
        elif rule.action_type == ActionType.EXECUTE_SWAP:
            # Enforce max 1.0 SOL safety cap
            amt = float(rule.action_payload.get("amountSol", 0.1))
            if amt > 1.0:
                return {
                    "status": "BLOCKED_BY_RISK_POLICY",
                    "error": "Automated execution cannot exceed 1.0 SOL per-trade cap without approval",
                }
            return {
                "status": "PROPOSED_FOR_EXECUTION",
                "amountSol": amt,
                "tokenMint": rule.token_mint,
            }

        return {"status": "UNKNOWN"}


automation_engine = AutomationEngine()

