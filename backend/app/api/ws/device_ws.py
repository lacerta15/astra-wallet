import json
from datetime import datetime, timezone
from typing import Optional
from fastapi import APIRouter, Query, WebSocket, WebSocketDisconnect, status
from app.core.config import settings
from app.core.logging import logger
from app.core.security import verify_device_token
from app.schemas.command import CommandResponseFrame
from app.schemas.telemetry import DeviceTelemetryPayload
from app.services.command_dispatcher import command_dispatcher
from app.services.connection_manager import connection_manager
from app.services.device_manager import device_manager

router = APIRouter(tags=["WebSocket Gateway"])


@router.websocket("/ws/device")
async def websocket_device_endpoint(
    websocket: WebSocket,
    token: Optional[str] = Query(None),
):
    # 1. Authenticate token
    if not token:
        # Check subprotocols or headers
        auth_header = websocket.headers.get("authorization")
        if auth_header and auth_header.lower().startswith("bearer "):
            token = auth_header[7:].strip()

    if not token:
        logger.warning("Rejected WebSocket connection: missing token")
        await websocket.close(code=status.WS_1008_POLICY_VIOLATION, reason="Missing authentication token")
        return

    try:
        claims = verify_device_token(token)
        device_id = claims["device_id"]
    except Exception as e:
        logger.warning(f"Rejected WebSocket connection: token verification failed: {e}")
        await websocket.close(code=status.WS_1008_POLICY_VIOLATION, reason="Invalid or expired token")
        return

    # 2. Establish connection
    await connection_manager.connect(device_id, websocket)

    # 3. Send CONNECTION_ACK frame
    try:
        now_ms = int(datetime.now(timezone.utc).timestamp() * 1000)
        await websocket.send_json({
            "type": "CONNECTION_ACK",
            "device_id": device_id,
            "heartbeat_interval_seconds": settings.WS_HEARTBEAT_INTERVAL_SECONDS,
            "server_time": now_ms,
        })

        # 4. Message receive loop
        while True:
            text_data = await websocket.receive_text()
            try:
                data = json.loads(text_data)
            except Exception:
                logger.error(f"Malformed JSON from device {device_id}")
                continue

            msg_type = data.get("type", "").upper()

            if msg_type == "HEARTBEAT":
                telemetry_data = data.get("telemetry")
                if telemetry_data:
                    try:
                        telemetry = DeviceTelemetryPayload(**telemetry_data)
                        await device_manager.update_telemetry(device_id, telemetry)
                    except Exception as e:
                        logger.warning(f"Telemetry parse error from {device_id}: {e}")

                server_ms = int(datetime.now(timezone.utc).timestamp() * 1000)
                await websocket.send_json({
                    "type": "HEARTBEAT_ACK",
                    "server_time": server_ms,
                })

            elif msg_type == "COMMAND_RESPONSE":
                try:
                    frame = CommandResponseFrame(**data)
                    await command_dispatcher.handle_response(frame)
                except Exception as e:
                    logger.error(f"Invalid COMMAND_RESPONSE frame from {device_id}: {e}")

            elif msg_type == "TELEMETRY_REPORT":
                try:
                    telemetry = DeviceTelemetryPayload(**data.get("telemetry", {}))
                    await device_manager.update_telemetry(device_id, telemetry)
                except Exception as e:
                    logger.warning(f"Telemetry report error from {device_id}: {e}")

            else:
                logger.debug(f"Unhandled frame type '{msg_type}' from {device_id}")

    except WebSocketDisconnect:
        await connection_manager.disconnect(device_id, websocket)
    except Exception as e:
        logger.error(f"WebSocket error for device {device_id}: {e}")
        await connection_manager.disconnect(device_id, websocket)

