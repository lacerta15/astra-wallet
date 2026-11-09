import pytest
from httpx import AsyncClient


@pytest.mark.asyncio
async def test_health_check(client: AsyncClient):
    resp = await client.get("/api/v1/health")
    assert resp.status_code == 200
    data = resp.json()
    assert data["status"] == "healthy"
    assert data["service"] == "astra-backend"


@pytest.mark.asyncio
async def test_create_pairing_code_and_pair_device(client: AsyncClient):
    # 1. Request pairing code
    resp = await client.post("/api/v1/devices/pairing-codes", json={
        "label": "POCO X6 Pro 5G Test",
        "ttl_seconds": 300
    })
    assert resp.status_code == 201
    code_data = resp.json()
    assert len(code_data["code"]) == 6
    assert code_data["code"].isdigit()
    pairing_code = code_data["code"]

    # 2. Pair device using code
    pair_payload = {
        "pairing_code": pairing_code,
        "device_id": "poco_x6pro_test_01",
        "device_name": "POCO X6 Pro 5G",
        "model": "2311DRK48G",
        "os_version": "Android 15",
        "app_version": "1.0.0-phase1a"
    }
    pair_resp = await client.post("/api/v1/devices/pair", json=pair_payload)
    assert pair_resp.status_code == 200
    paired_data = pair_resp.json()
    assert paired_data["device_id"] == "poco_x6pro_test_01"
    assert paired_data["status"] == "PAIRED"
    assert "access_token" in paired_data
    assert "refresh_token" in paired_data
    assert paired_data["token_type"] == "bearer"

    # 3. Attempting to pair again with the same code must fail (single-use)
    second_pair_resp = await client.post("/api/v1/devices/pair", json=pair_payload)
    assert second_pair_resp.status_code == 400

    # 4. Check device list contains paired device
    list_resp = await client.get("/api/v1/devices")
    assert list_resp.status_code == 200
    devices = list_resp.json()
    assert len(devices) == 1
    assert devices[0]["device_id"] == "poco_x6pro_test_01"


@pytest.mark.asyncio
async def test_pair_device_with_invalid_code(client: AsyncClient):
    pair_payload = {
        "pairing_code": "000000",
        "device_id": "fake_device",
        "device_name": "Unknown",
        "model": "Fake",
        "os_version": "Android 13",
        "app_version": "1.0.0"
    }
    resp = await client.post("/api/v1/devices/pair", json=pair_payload)
    assert resp.status_code == 400
    assert "Invalid, expired, or already used" in resp.json()["detail"]


@pytest.mark.asyncio
async def test_refresh_token_flow(client: AsyncClient):
    # Create code and pair
    code_resp = await client.post("/api/v1/devices/pairing-codes", json={"label": "Device", "ttl_seconds": 300})
    code = code_resp.json()["code"]
    pair_resp = await client.post("/api/v1/devices/pair", json={
        "pairing_code": code,
        "device_id": "poco_x6pro_refresh_test",
        "device_name": "POCO X6 Pro 5G",
        "model": "2311DRK48G",
        "os_version": "Android 15",
        "app_version": "1.0.0"
    })
    data = pair_resp.json()
    refresh_token = data["refresh_token"]

    # Refresh token
    refresh_resp = await client.post("/api/v1/auth/refresh", json={
        "device_id": "poco_x6pro_refresh_test",
        "refresh_token": refresh_token
    })
    assert refresh_resp.status_code == 200
    assert "access_token" in refresh_resp.json()

    # Invalid refresh token fails
    bad_refresh = await client.post("/api/v1/auth/refresh", json={
        "device_id": "poco_x6pro_refresh_test",
        "refresh_token": "rt_bad_token_123456"
    })
    assert bad_refresh.status_code == 401

