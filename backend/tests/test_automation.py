import pytest
from httpx import AsyncClient, ASGITransport
from app.main import app
from app.automation.engine import automation_engine
from app.automation.models import ActionType, RuleStatus, TriggerType


@pytest.mark.asyncio
async def test_automation_engine_create_and_evaluate_price_above():
    rule = automation_engine.create_rule(
        name="Test BONK Spike",
        token_mint="DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
        token_symbol="BONK",
        trigger_type=TriggerType.PRICE_ABOVE,
        threshold_value=0.000050,
        action_type=ActionType.NOTIFY_USER,
    )
    assert rule.rule_id in automation_engine._rules

    # Evaluate below threshold -> should not trigger
    res1 = await automation_engine.evaluate_rule(rule.rule_id, {"priceUsd": 0.000035})
    assert not res1.triggered

    # Evaluate above threshold -> should trigger
    res2 = await automation_engine.evaluate_rule(rule.rule_id, {"priceUsd": 0.000052})
    assert res2.triggered
    assert "Current price" in res2.reason
    assert res2.action_result is not None
    assert res2.action_result["status"] == "NOTIFIED"


@pytest.mark.asyncio
async def test_automation_engine_volume_spike_and_queue_approval():
    rule = automation_engine.create_rule(
        name="Test Volume Surge",
        token_mint="EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
        token_symbol="WIF",
        trigger_type=TriggerType.VOLUME_SPIKE_PCT,
        threshold_value=150.0,
        action_type=ActionType.QUEUE_APPROVAL,
        action_payload={"amountSol": 0.5},
    )

    res = await automation_engine.evaluate_rule(
        rule.rule_id,
        {"volumeChangePct": 210.5},
    )
    assert res.triggered
    assert res.action_type == ActionType.QUEUE_APPROVAL
    assert res.action_result["status"] == "QUEUED_IN_APPROVAL_CENTER"
    assert res.action_result["amountSol"] == 0.5


@pytest.mark.asyncio
async def test_automation_engine_execute_swap_risk_cap_enforcement():
    # Rule with amount > 1.0 SOL should be BLOCKED by risk policy
    rule_blocked = automation_engine.create_rule(
        name="High Amount Auto Swap",
        token_mint="DezX...",
        token_symbol="BONK",
        trigger_type=TriggerType.PRICE_BELOW,
        threshold_value=0.000010,
        action_type=ActionType.EXECUTE_SWAP,
        action_payload={"amountSol": 2.5},  # Exceeds 1.0 SOL limit
    )

    res_blocked = await automation_engine.evaluate_rule(
        rule_blocked.rule_id,
        {"priceUsd": 0.000008},
    )
    assert res_blocked.triggered
    assert res_blocked.action_result["status"] == "BLOCKED_BY_RISK_POLICY"

    # Rule with amount <= 1.0 SOL is proposed
    rule_safe = automation_engine.create_rule(
        name="Safe Amount Auto Swap",
        token_mint="DezX...",
        token_symbol="BONK",
        trigger_type=TriggerType.PRICE_BELOW,
        threshold_value=0.000010,
        action_type=ActionType.EXECUTE_SWAP,
        action_payload={"amountSol": 0.25},
    )

    res_safe = await automation_engine.evaluate_rule(
        rule_safe.rule_id,
        {"priceUsd": 0.000008},
    )
    assert res_safe.triggered
    assert res_safe.action_result["status"] == "PROPOSED_FOR_EXECUTION"


@pytest.mark.asyncio
async def test_automation_api_endpoints():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        # Create Rule
        create_resp = await client.post(
            "/api/v1/automation/rules",
            json={
                "name": "API Test Rule",
                "token_mint": "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
                "token_symbol": "BONK",
                "trigger_type": "PRICE_ABOVE",
                "threshold_value": 0.000045,
                "action_type": "NOTIFY_USER",
                "action_payload": {"msg": "Spike detected"},
            },
        )
        assert create_resp.status_code == 200
        rule_id = create_resp.json()["rule_id"]

        # List Rules
        list_resp = await client.get("/api/v1/automation/rules")
        assert list_resp.status_code == 200
        assert any(r["rule_id"] == rule_id for r in list_resp.json())

        # Evaluate Rule
        eval_resp = await client.post(
            f"/api/v1/automation/rules/{rule_id}/evaluate",
            json={"priceUsd": 0.000050, "volumeChangePct": 10.0},
        )
        assert eval_resp.status_code == 200
        assert eval_resp.json()["triggered"] is True

        # Delete Rule
        del_resp = await client.delete(f"/api/v1/automation/rules/{rule_id}")
        assert del_resp.status_code == 200
        assert del_resp.json()["success"] is True

