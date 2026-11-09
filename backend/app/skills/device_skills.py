from typing import Any, Dict, Optional
from app.models.device import CommandStatus
from app.schemas.command import DeviceCommandAction
from app.services.command_dispatcher import command_dispatcher
from app.services.connection_manager import connection_manager
from app.skills.base import RiskLevel, SkillCategory, SkillDefinition
from app.skills.registry import skill_registry


async def _resolve_device_id(context: Dict[str, Any]) -> Optional[str]:
    # 1. Check if device_id passed in context
    if "device_id" in context and context["device_id"]:
        return context["device_id"]

    # 2. Look for an active connected device
    connected = connection_manager.get_connected_device_ids()
    if connected:
        return connected[0]

    return None


async def handle_open_app(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    app_target = args.get("app") or args.get("package_name") or args.get("target") or ""
    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.OPEN_APP,
        payload={"package_name": app_target},
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "result": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_read_screen(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.READ_SCREEN,
        payload={"filter": args.get("filter", "")},
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "screen": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_tap_element(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.TAP_ELEMENT,
        payload=args,
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "result": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_type_text(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.TYPE_TEXT,
        payload=args,
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "result": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_swipe(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.SWIPE,
        payload=args,
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "result": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_read_notifications(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.READ_NOTIFICATIONS,
        payload=args,
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "notifications": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_capture_screen(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.CAPTURE_SCREEN,
        payload=args,
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "result": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_send_whatsapp(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    payload = {
        "phone": args.get("phone") or args.get("contact") or "",
        "message": args.get("message") or args.get("text") or "",
    }

    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.SEND_WHATSAPP,
        payload=payload,
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "result": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


async def handle_read_chat_messages(args: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    device_id = await _resolve_device_id(context)
    if not device_id:
        return {"error": "NO_ACTIVE_DEVICE: No paired Android device is currently connected via WebSocket."}

    app_filter = args.get("app", "com.whatsapp")
    if app_filter.lower() in ("whatsapp", "wa"):
        app_filter = "com.whatsapp"
    elif app_filter.lower() in ("telegram", "tg"):
        app_filter = "org.telegram.messenger"

    limit = args.get("limit", 10)
    record = await command_dispatcher.dispatch(
        device_id=device_id,
        action=DeviceCommandAction.READ_NOTIFICATIONS,
        payload={"package": app_filter, "limit": limit},
        wait_for_result=True,
        timeout_seconds=10.0,
    )

    if record.status == CommandStatus.SUCCESS:
        return {"success": True, "chat_notifications": record.result}
    else:
        return {"success": False, "status": record.status.value, "error": record.error, "result": record.result}


def register_device_skills():
    """Register all on-device skills into the allowlisted SkillRegistry."""

    skill_registry.register(
        SkillDefinition(
            skill_id="device.open_app",
            name="Open Android Application",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Launch an application on the user's Android phone using an app alias (e.g. 'telegram', 'settings', 'chrome', 'phantom', 'solflare', 'x') or an exact Android package name.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "app": {
                        "type": "string",
                        "description": "App alias ('telegram', 'settings', 'phantom', 'chrome', 'x') or package name.",
                    }
                },
                "required": ["app"],
            },
            risk_level=RiskLevel.LOW,
            handler=handle_open_app,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.read_screen",
            name="Read Screen Hierarchy",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Inspect the current UI elements and hierarchy visible on the device screen. Returns view IDs, bounds, and accessible text.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "filter": {
                        "type": "string",
                        "description": "Optional substring to filter nodes by text or content description.",
                    }
                },
            },
            risk_level=RiskLevel.LOW,
            handler=handle_read_screen,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.tap_element",
            name="Tap Screen Element",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Tap an element on the Android device screen by visible text, view ID, or (x, y) coordinates.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "text": {"type": "string", "description": "Exact or partial text on the button or element"},
                    "view_id": {"type": "string", "description": "Android resource view ID"},
                    "x": {"type": "number", "description": "X coordinate in screen pixels"},
                    "y": {"type": "number", "description": "Y coordinate in screen pixels"},
                },
            },
            risk_level=RiskLevel.MEDIUM,
            handler=handle_tap_element,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.type_text",
            name="Type Text into Input",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Type text into a focused text field on the Android screen. Password fields are automatically blocked.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "text": {"type": "string", "description": "Text to type"},
                    "view_id": {"type": "string", "description": "Optional view ID of the target edit text"},
                },
                "required": ["text"],
            },
            risk_level=RiskLevel.MEDIUM,
            handler=handle_type_text,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.swipe",
            name="Perform Swipe Gesture",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Perform a swipe gesture on the device screen from start coordinates to end coordinates.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "start_x": {"type": "number", "description": "Starting X coordinate"},
                    "start_y": {"type": "number", "description": "Starting Y coordinate"},
                    "end_x": {"type": "number", "description": "Ending X coordinate"},
                    "end_y": {"type": "number", "description": "Ending Y coordinate"},
                    "duration_ms": {"type": "integer", "description": "Gesture duration in ms (default 300)"},
                },
                "required": ["start_x", "start_y", "end_x", "end_y"],
            },
            risk_level=RiskLevel.LOW,
            handler=handle_swipe,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.read_notifications",
            name="Read Sanitized Notifications",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Read recent notification alerts from permitted applications. Private keys and OTP codes are redacted.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "package": {"type": "string", "description": "Optional package name filter"},
                    "limit": {"type": "integer", "description": "Number of recent alerts to return (max 30)"},
                },
            },
            risk_level=RiskLevel.MEDIUM,
            handler=handle_read_notifications,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.capture_screen",
            name="Capture Screen State",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Query and verify screen capture readiness on device.",
            parameters_schema={"type": "object", "properties": {}},
            risk_level=RiskLevel.MEDIUM,
            handler=handle_capture_screen,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.send_whatsapp_message",
            name="Send or Open WhatsApp Message",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Open WhatsApp directly or dispatch a chat message to a specific phone number or contact. Use when the user requests to send WA, open WA, or reply on WhatsApp.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "phone": {
                        "type": "string",
                        "description": "Optional phone number with country code (e.g. +628123456789 or 0812...)",
                    },
                    "message": {
                        "type": "string",
                        "description": "Message text to send or prefill in the WhatsApp conversation.",
                    },
                },
            },
            risk_level=RiskLevel.LOW,
            handler=handle_send_whatsapp,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="device.read_chat_messages",
            name="Read Incoming Chat Notifications",
            version="1.0.0",
            category=SkillCategory.DEVICE,
            description="Retrieve latest incoming messages from WhatsApp or Telegram to check what contacts have sent or to prepare a reply.",
            parameters_schema={
                "type": "object",
                "properties": {
                    "app": {
                        "type": "string",
                        "description": "Messaging app to inspect ('whatsapp' or 'telegram'). Default is 'whatsapp'.",
                    },
                    "limit": {
                        "type": "integer",
                        "description": "Number of recent messages to inspect (default 5).",
                    },
                },
            },
            risk_level=RiskLevel.LOW,
            handler=handle_read_chat_messages,
        )
    )


