import pytest
import pytest_asyncio
from httpx import AsyncClient, ASGITransport
from app.main import app
from app.services.device_manager import device_manager
from app.services.pairing_service import pairing_service
from app.services.command_dispatcher import command_dispatcher
from app.services.connection_manager import connection_manager


@pytest_asyncio.fixture(autouse=True)
async def reset_services():
    """Clear in-memory state before each test."""
    pairing_service._codes.clear()
    device_manager._devices.clear()
    command_dispatcher._commands.clear()
    command_dispatcher._pending_futures.clear()
    connection_manager._active_connections.clear()
    yield


@pytest_asyncio.fixture
async def client():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as c:
        yield c

