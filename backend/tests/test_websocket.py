import pytest
from starlette.testclient import TestClient
from starlette.websockets import WebSocketDisconnect
from app.core.security import create_device_access_token
from app.main import app
from app.models.device import DeviceStatus
from app.services.device_manager import device_manager
from app.schemas.pairing import PairDeviceRequest


def test_websocket_connection_unauthorized():
    client = TestClient(app)
    # Connecting without token must be rejected with 1008
    with pytest.raises(WebSocketDisconnect) as exc_info:
        with client.websocket_connect("/ws/device"):
            pass
    assert exc_info.value.code == 1008


def test_websocket_connection_and_heartbeat():
    client = TestClient(app)
    device_id = "poco_ws_test_01"

    # Register device record
    import asyncio
    asyncio.run(device_manager.register_or_update(
        PairDeviceRequest(
            pairing_code="123456",
            device_id=device_id,
            device_name="POCO X6 Pro 5G",
            model="2311DRK48G",
            os_version="Android 15",
            app_version="1.0.0"
        ),
        refresh_token="rt_test"
    ))

    token = create_device_access_token(device_id)

    with client.websocket_connect(f"/ws/device?token={token}") as ws:
        # 1. Verify connection ACK
        ack = ws.receive_json()
        assert ack["type"] == "CONNECTION_ACK"
        assert ack["device_id"] == device_id
        assert ack["heartbeat_interval_seconds"] == 15

        # Verify device is marked ONLINE
        dev = asyncio.run(device_manager.get_device(device_id))
        assert dev.status == DeviceStatus.ONLINE

        # 2. Send HEARTBEAT with telemetry
        ws.send_json({
            "type": "HEARTBEAT",
            "telemetry": {
                "battery_pct": 92,
                "memory_free_mb": 4200,
                "network_type": "5G",
                "latency_ms": 14.5,
                "timestamp": 1730641800000
            },
            "timestamp": 1730641800000
        })

        # Receive HEARTBEAT_ACK
        hb_ack = ws.receive_json()
        assert hb_ack["type"] == "HEARTBEAT_ACK"
        assert "server_time" in hb_ack

        # Verify telemetry was recorded
        dev = asyncio.run(device_manager.get_device(device_id))
        assert dev.battery_pct == 92
        assert dev.network_type == "5G"

    # After closing, device status should become OFFLINE
    dev = asyncio.run(device_manager.get_device(device_id))
    assert dev.status == DeviceStatus.OFFLINE

