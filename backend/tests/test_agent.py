import asyncio
import pytest
from httpx import AsyncClient
from starlette.testclient import TestClient
from app.agents.orchestrator import agent_orchestrator
from app.agents.provider_router import ai_router
from app.agents.providers.base import ToolCall
from app.agents.providers.mock_provider import MockAIProvider
from app.core.security import create_device_access_token
from app.main import app
from app.policies.policy_engine import policy_engine
from app.schemas.pairing import PairDeviceRequest
from app.services.device_manager import device_manager
from app.skills.base import RiskLevel, SkillCategory, SkillDefinition
from app.skills.registry import skill_registry


@pytest.mark.asyncio
async def test_list_skills_endpoint(client: AsyncClient):
    resp = await client.get("/api/v1/agent/skills")
    assert resp.status_code == 200
    skills = resp.json()
    assert len(skills) >= 12

    skill_ids = [s["skill_id"] for s in skills]
    # Device Skills
    assert "device.open_app" in skill_ids
    assert "device.read_screen" in skill_ids
    assert "device.tap_element" in skill_ids
    assert "device.type_text" in skill_ids
    assert "device.read_notifications" in skill_ids
    assert "device.capture_screen" in skill_ids
    # Crypto Intelligence & Trading Skills
    assert "crypto.get_price" in skill_ids
    assert "crypto.get_token_info" in skill_ids
    assert "crypto.get_holders" in skill_ids
    assert "trading.get_swap_quote" in skill_ids
    assert "trading.emergency_kill_switch" in skill_ids
    # Automation & Smart Money Skills
    assert "automation.create_rule" in skill_ids
    assert "automation.list_rules" in skill_ids
    assert "smart_money.track_wallet" in skill_ids
    assert "smart_money.get_activity" in skill_ids


@pytest.mark.asyncio
async def test_policy_engine_blocks_seed_phrase():
    dummy_skill = SkillDefinition(
        skill_id="test.dummy",
        name="Dummy Skill",
        version="1.0.0",
        category=SkillCategory.DEVICE,
        description="Test skill",
        parameters_schema={},
        risk_level=RiskLevel.LOW,
    )

    bad_args = {"text": "here is my seed phrase: apple banana orange dog"}
    result = policy_engine.evaluate(dummy_skill, bad_args)

    assert result.allowed is False
    assert "POLICY_VIOLATION" in result.reason


@pytest.mark.asyncio
async def test_ai_provider_router_and_mock():
    mock_provider = ai_router.get_provider("mock")
    assert isinstance(mock_provider, MockAIProvider)

    resp = await ai_router.route_completion(
        messages=[],
        provider_name="mock",
    )
    assert resp.provider == "mock"
    assert resp.finish_reason == "stop"
    assert resp.token_usage.total_tokens > 0


@pytest.mark.asyncio
async def test_agent_chat_plain_query_endpoint(client: AsyncClient):
    resp = await client.post("/api/v1/agent/chat", json={
        "query": "Who are you?",
        "provider": "mock",
    })
    assert resp.status_code == 200
    data = resp.json()
    assert "ASTRA" in data["response"]
    assert data["provider"] == "mock"
    assert data["steps_count"] == 0


@pytest.mark.asyncio
async def test_agent_orchestrator_multi_turn_device_execution(monkeypatch):
    device_id = "poco_agent_orchestration_test"

    # 1. Register test device
    await device_manager.register_or_update(
        PairDeviceRequest(
            pairing_code="654321",
            device_id=device_id,
            device_name="POCO X6 Pro 5G",
            model="2311DRK48G",
            os_version="Android 15",
            app_version="1.0.0"
        ),
        refresh_token="rt_agent_test"
    )

    # 2. Setup MockAIProvider multi-turn behavior
    mock_provider = ai_router.get_provider("mock")
    assert isinstance(mock_provider, MockAIProvider)

    # Enqueue Turn 1: LLM decides to call device.open_app
    mock_provider.enqueue_response(
        content="I will open Telegram for you.",
        tool_calls=[
            ToolCall(
                id="call_open_app_1",
                name="device.open_app",
                arguments={"app": "telegram"},
            )
        ],
        finish_reason="tool_calls",
    )

    # Enqueue Turn 2: LLM observes success and provides final response
    mock_provider.enqueue_response(
        content="Telegram has been launched successfully on your POCO X6 Pro.",
        tool_calls=[],
        finish_reason="stop",
    )

    # 3. Mock dispatcher to return real on-device result without external network socket
    from app.models.device import CommandRecord, CommandStatus
    from app.services.command_dispatcher import command_dispatcher

    dispatched_actions = []

    async def mock_dispatch(device_id, action, payload, wait_for_result=False, timeout_seconds=10.0):
        dispatched_actions.append((device_id, action, payload))
        return CommandRecord(
            command_id="cmd_mock_dispatch_01",
            device_id=device_id,
            action=action.value if hasattr(action, "value") else str(action),
            payload=payload,
            status=CommandStatus.SUCCESS,
            result={
                "package_name": "org.telegram.messenger",
                "message": "Application 'org.telegram.messenger' launched successfully",
                "success": True,
            },
        )

    monkeypatch.setattr(command_dispatcher, "dispatch", mock_dispatch)

    # 4. Run orchestrator
    result = await agent_orchestrator.run(
        query="Open Telegram on my phone",
        device_id=device_id,
        provider_name="mock",
    )

    # 5. Assert orchestrator results
    assert "Telegram has been launched successfully" in result.response_text
    assert len(result.steps) == 1
    assert result.steps[0].tool_call.name == "device.open_app"
    assert result.steps[0].policy_allowed is True
    assert result.steps[0].skill_result["success"] is True

    # Verify command dispatcher was invoked with correct parameters
    assert len(dispatched_actions) == 1
    target_dev, target_act, target_payload = dispatched_actions[0]
    assert target_dev == device_id
    assert target_act.value == "OPEN_APP"
    assert target_payload["package_name"] == "telegram"
