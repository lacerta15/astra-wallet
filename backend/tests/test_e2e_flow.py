import pytest
from httpx import AsyncClient, ASGITransport
from starlette.testclient import TestClient
from app.main import app
from app.automation.engine import automation_engine
from app.automation.models import ActionType, TriggerType
from app.core.security import create_device_access_token
from app.services.audit_service import audit_service
from app.services.pairing_service import pairing_service


@pytest.mark.asyncio
async def test_e2e_mission_lifecycle_and_audit_chain():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        # 1. Device Pairing
        code_record = await pairing_service.create_code(label="E2E POCO Test")
        p_code = code_record.code
        assert len(p_code) == 6

        pair_resp = await client.post(
            "/api/v1/devices/pair",
            json={
                "pairing_code": p_code,
                "device_id": "e2e_poco_device_01",
                "device_name": "POCO X6 Pro 5G E2E",
                "model": "2311DRK48G",
                "os_version": "Android 15",
                "app_version": "1.0.0-e2e",
            },
        )
        assert pair_resp.status_code == 200
        pair_data = pair_resp.json()
        assert pair_data["device_id"] == "e2e_poco_device_01"
        assert pair_data["access_token"] is not None

        # 2. Rule-Based Automation Trigger
        rule = automation_engine.create_rule(
            name="E2E BONK Breakout",
            token_mint="DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
            token_symbol="BONK",
            trigger_type=TriggerType.PRICE_ABOVE,
            threshold_value=0.000040,
            action_type=ActionType.QUEUE_APPROVAL,
            action_payload={"amountSol": 0.5},
        )

        eval_res = await automation_engine.evaluate_rule(
            rule_id=rule.rule_id,
            market_data={"priceUsd": 0.000042},
        )
        assert eval_res.triggered is True
        assert eval_res.action_result["status"] == "QUEUED_IN_APPROVAL_CENTER"

        # 3. Agent Reasoning Core
        chat_resp = await client.post(
            "/api/v1/agent/chat",
            json={
                "query": "Who are you and what are your capabilities?",
                "device_id": "e2e_poco_device_01",
                "provider": "mock",
            },
        )
        assert chat_resp.status_code == 200
        chat_data = chat_resp.json()
        assert "ASTRA" in chat_data["response"]

        # 4. Security Action & Audit Record
        audit_service.record_event(
            event_type="KILL_SWITCH_TOGGLED",
            actor="SECURITY_CENTER",
            payload={"active": True, "reason": "E2E Emergency Drill"},
        )

        # 5. Cryptographic Audit Chain Integrity Verification
        verify_resp = await client.get("/api/v1/audit/verify")
        assert verify_resp.status_code == 200
        verify_data = verify_resp.json()
        assert verify_data["valid"] is True
        assert verify_data["error"] is None
        assert verify_data["total_entries"] >= 2
        assert verify_data["head_hash"] is not None


def test_e2e_device_websocket_streaming():
    client = TestClient(app)
    device_id = "poco_e2e_ws_device"
    token = create_device_access_token(device_id)

    with client.websocket_connect(f"/ws/device?token={token}") as ws:
        # Connection ACK
        ack = ws.receive_json()
        assert ack["type"] == "CONNECTION_ACK"
        assert ack["device_id"] == device_id

        # Send Telemetry
        ws.send_json({
            "type": "HEARTBEAT",
            "telemetry": {
                "battery_pct": 95,
                "memory_free_mb": 4096,
                "network_type": "5G",
                "latency_ms": 11.2,
                "timestamp": 1730641800000,
            },
            "timestamp": 1730641800000,
        })
        resp = ws.receive_json()
        assert resp["type"] == "HEARTBEAT_ACK"
