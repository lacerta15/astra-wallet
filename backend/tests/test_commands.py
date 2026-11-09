import asyncio
import pytest
from httpx import AsyncClient
from starlette.testclient import TestClient
from app.core.security import create_device_access_token
from app.main import app
from app.models.device import CommandStatus, DeviceStatus
from app.schemas.command import DeviceCommandAction
from app.schemas.pairing import PairDeviceRequest
from app.services.command_dispatcher import command_dispatcher
from app.services.device_manager import device_manager


@pytest.mark.asyncio
async def test_dispatch_command_offline_fails(client: AsyncClient):
    resp = await client.post("/api/v1/commands/dispatch", json={
        "device_id": "non_connected_device",
        "action": "ECHO",
        "payload": {"msg": "hello"}
    })
    assert resp.status_code == 503
    assert "not connected to WebSocket" in resp.json()["detail"]


def test_command_dispatch_and_correlated_response():
    client = TestClient(app)
    device_id = "poco_cmd_test_01"

    # Register device
    asyncio.run(device_manager.register_or_update(
        PairDeviceRequest(
            pairing_code="123456",
            device_id=device_id,
            device_name="POCO X6 Pro 5G",
            model="2311DRK48G",
            os_version="Android 15",
            app_version="1.0.0"
        ),
        refresh_token="rt_cmd_test"
    ))

    token = create_device_access_token(device_id)

    with client.websocket_connect(f"/ws/device?token={token}") as ws:
        # 1. Receive CONNECTION_ACK
        ack = ws.receive_json()
        assert ack["type"] == "CONNECTION_ACK"

        # 2. Dispatch command via service
        dispatch_coro = command_dispatcher.dispatch(
            device_id=device_id,
            action=DeviceCommandAction.ECHO,
            payload={"ping": "test_echo"},
            wait_for_result=False,
        )
        record = asyncio.run(dispatch_coro)
        assert record.status == CommandStatus.DELIVERED
        command_id = record.command_id

        # 3. Device receives COMMAND_REQUEST frame over WebSocket
        cmd_frame = ws.receive_json()
        assert cmd_frame["type"] == "COMMAND_REQUEST"
        assert cmd_frame["command_id"] == command_id
        assert cmd_frame["action"] == "ECHO"
        assert cmd_frame["payload"]["ping"] == "test_echo"

        # 4. Device responds with COMMAND_RESPONSE
        ws.send_json({
            "type": "COMMAND_RESPONSE",
            "correlation_id": command_id,
            "status": "SUCCESS",
            "result": {
                "echo": "test_echo",
                "execution_time_ms": 1.2
            },
            "timestamp": 1730641800050
        })

        # 5. Verify command record is updated to SUCCESS with result
        updated_record = asyncio.run(command_dispatcher.get_command(command_id))
        assert updated_record is not None
        assert updated_record.status == CommandStatus.SUCCESS
        assert updated_record.result["echo"] == "test_echo"


def test_device_agent_action_dispatch_and_blocked_permission():
    client = TestClient(app)
    device_id = "poco_agent_test_02"

    asyncio.run(device_manager.register_or_update(
        PairDeviceRequest(
            pairing_code="123456",
            device_id=device_id,
            device_name="POCO X6 Pro 5G",
            model="2311DRK48G",
            os_version="Android 15",
            app_version="1.0.0"
        ),
        refresh_token="rt_agent_test"
    ))

    token = create_device_access_token(device_id)

    with client.websocket_connect(f"/ws/device?token={token}") as ws:
        ack = ws.receive_json()
        assert ack["type"] == "CONNECTION_ACK"

        # Dispatch OPEN_APP
        dispatch_coro = command_dispatcher.dispatch(
            device_id=device_id,
            action=DeviceCommandAction.OPEN_APP,
            payload={"package_name": "org.telegram.messenger"},
            wait_for_result=False,
        )
        record = asyncio.run(dispatch_coro)
        command_id = record.command_id

        # Receive frame
        cmd_frame = ws.receive_json()
        assert cmd_frame["action"] == "OPEN_APP"
        assert cmd_frame["payload"]["package_name"] == "org.telegram.messenger"

        # Device returns BLOCKED / FAILED due to missing permission
        ws.send_json({
            "type": "COMMAND_RESPONSE",
            "correlation_id": command_id,
            "status": "FAILED",
            "error": "PERMISSION_REQUIRED: ACCESSIBILITY",
            "result": {
                "blocked": True,
                "reason": "Accessibility service must be enabled in Android Settings"
            },
            "timestamp": 1730641800100
        })

        updated = asyncio.run(command_dispatcher.get_command(command_id))
        assert updated is not None
        assert updated.status == CommandStatus.FAILED
        assert "PERMISSION_REQUIRED" in updated.error
        assert updated.result["blocked"] is True
