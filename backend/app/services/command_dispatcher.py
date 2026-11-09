import asyncio
import uuid
from datetime import datetime, timezone
from typing import Any, Dict, Optional
from app.core.logging import logger
from app.models.device import CommandRecord, CommandStatus
from app.schemas.command import CommandRequestFrame, CommandResponseFrame, DeviceCommandAction
from app.services.connection_manager import connection_manager


class CommandDispatcher:
    def __init__(self):
        self._commands: Dict[str, CommandRecord] = {}
        self._pending_futures: Dict[str, asyncio.Future] = {}
        self._lock = asyncio.Lock()

    async def dispatch(
        self,
        device_id: str,
        action: DeviceCommandAction,
        payload: Dict[str, Any],
        wait_for_result: bool = False,
        timeout_seconds: float = 10.0,
    ) -> CommandRecord:
        command_id = f"cmd_{uuid.uuid4()}"
        now = datetime.now(timezone.utc)

        record = CommandRecord(
            command_id=command_id,
            device_id=device_id,
            action=action.value,
            payload=payload,
            status=CommandStatus.PENDING,
            dispatched_at=now,
        )

        async with self._lock:
            self._commands[command_id] = record
            loop = asyncio.get_running_loop()
            future = loop.create_future()
            self._pending_futures[command_id] = future

        frame = CommandRequestFrame(
            command_id=command_id,
            action=action.value,
            payload=payload,
            timestamp=int(now.timestamp() * 1000),
        )

        delivered = await connection_manager.send_json(device_id, frame.model_dump())
        if not delivered:
            record.status = CommandStatus.FAILED
            record.error = "Device is offline or unreachable via WebSocket"
            async with self._lock:
                self._pending_futures.pop(command_id, None)
            return record

        record.status = CommandStatus.DELIVERED

        if wait_for_result:
            try:
                await asyncio.wait_for(future, timeout=timeout_seconds)
            except asyncio.TimeoutError:
                record.status = CommandStatus.TIMEOUT
                record.error = f"Command timed out after {timeout_seconds}s"
            finally:
                async with self._lock:
                    self._pending_futures.pop(command_id, None)

        return record

    async def handle_response(self, frame: CommandResponseFrame):
        command_id = frame.correlation_id
        async with self._lock:
            record = self._commands.get(command_id)
            future = self._pending_futures.pop(command_id, None)

        if not record:
            logger.warning(f"Received response for unknown or expired command: {command_id}")
            return

        record.completed_at = datetime.now(timezone.utc)
        if frame.status.upper() == "SUCCESS":
            record.status = CommandStatus.SUCCESS
            record.result = frame.result
            record.error = None
        else:
            record.status = CommandStatus.FAILED
            record.error = frame.error or "Command execution failed on device"
            record.result = frame.result

        if future and not future.done():
            try:
                fut_loop = future.get_loop()
                curr_loop = asyncio.get_running_loop()
                if fut_loop != curr_loop and fut_loop.is_running():
                    fut_loop.call_soon_threadsafe(future.set_result, record)
                else:
                    future.set_result(record)
            except Exception:
                try:
                    future.set_result(record)
                except Exception:
                    pass

        logger.info(f"Command {command_id} completed with status {record.status.value}")

    async def get_command(self, command_id: str) -> Optional[CommandRecord]:
        async with self._lock:
            return self._commands.get(command_id)


command_dispatcher = CommandDispatcher()

