import pytest
from httpx import AsyncClient, ASGITransport
from app.main import app
from app.api.v1.nft import DEFAULT_MOCK_NFTS
from app.core.security import create_approval_token, create_device_access_token
from app.agents.orchestrator import agent_orchestrator


@pytest.mark.asyncio
async def test_get_wallet_nfts_api():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        resp = await client.get("/api/v1/nft/wallet/8bKvTks8Usfb32wXBoRgixCa6xjnB7YaB1pPB263")
        assert resp.status_code == 200
        data = resp.json()
        assert data["total_count"] == 4
        assert data["total_floor_sol"] > 100.0
        assert len(data["nfts"]) == 4
        assert data["nfts"][0]["name"] == "Mad Lads #4208"
        assert data["nfts"][0]["floor_price_sol"] == 68.5


@pytest.mark.asyncio
async def test_get_nft_detail_api():
    mint = DEFAULT_MOCK_NFTS[0].mint
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        resp = await client.get(f"/api/v1/nft/detail/{mint}")
        assert resp.status_code == 200
        data = resp.json()
        assert data["name"] == "Mad Lads #4208"
        assert len(data["attributes"]) > 0


@pytest.mark.asyncio
async def test_get_trending_nfts_api():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        resp = await client.get("/api/v1/nft/trending")
        assert resp.status_code == 200
        data = resp.json()
        assert len(data) >= 4
        assert data[0]["name"] == "Mad Lads"


@pytest.mark.asyncio
async def test_transfer_nft_security_guardrail():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        # 1. Transfer without token -> must be 401 or 403
        resp = await client.post(
            "/api/v1/nft/transfer",
            json={
                "mint": DEFAULT_MOCK_NFTS[0].mint,
                "to_address": "9xQeKgs2Usfb32wXBoRgixCa6xjnB7YaB1pPB88",
            },
        )
        assert resp.status_code in [401, 403]

        # 2. Transfer with valid cryptographic approval token
        valid_token = create_approval_token("nft.transfer", "dev-test-device", ttl_seconds=600)
        device_jwt = create_device_access_token("dev-test-device")
        resp2 = await client.post(
            "/api/v1/nft/transfer",
            headers={"Authorization": f"Bearer {device_jwt}", "X-Device-Id": "dev-test-device"},
            json={
                "mint": DEFAULT_MOCK_NFTS[0].mint,
                "to_address": "9xQeKgs2Usfb32wXBoRgixCa6xjnB7YaB1pPB88",
                "approval_token": valid_token,
            },
        )
        assert resp2.status_code == 200
        res_data = resp2.json()
        assert res_data["status"] == "CONFIRMED"
        assert "5NftTx" in res_data["tx_hash"]


@pytest.mark.asyncio
async def test_agent_nft_query():
    # Test AI copilot responding to NFT query
    result = await agent_orchestrator.run(
        query="Tampilkan koleksi NFT saya di dompet",
        provider_name="mock",
    )
    assert result.response_text is not None
    assert "NFT" in result.response_text or "Mad Lads" in result.response_text
    assert len(result.steps) > 0
