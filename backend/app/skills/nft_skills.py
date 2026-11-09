from typing import Any, Dict
from app.core.logging import logger
from app.skills.base import RiskLevel, SkillCategory, SkillDefinition
from app.skills.registry import skill_registry
from app.api.v1.nft import DEFAULT_MOCK_NFTS, get_trending_collections


async def get_wallet_nfts_handler(arguments: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    address = arguments.get("address") or context.get("wallet_address", "8bKvTks8Usfb32wXBoRgixCa6xjnB7YaB1pPB263")
    nfts_data = [
        {
            "mint": nft.mint,
            "name": nft.name,
            "symbol": nft.symbol,
            "collection": nft.collection,
            "floor_price_sol": nft.floor_price_sol,
            "floor_price_usd": nft.floor_price_usd,
            "image_url": nft.image_url,
            "standard": nft.standard,
        }
        for nft in DEFAULT_MOCK_NFTS
    ]
    total_floor_sol = sum(n["floor_price_sol"] for n in nfts_data)
    total_floor_usd = sum(n["floor_price_usd"] for n in nfts_data)

    return {
        "address": address,
        "total_count": len(nfts_data),
        "total_floor_sol": round(total_floor_sol, 2),
        "total_floor_usd": round(total_floor_usd, 2),
        "nfts": nfts_data,
    }


async def get_nft_floor_handler(arguments: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    collection_name = arguments.get("collection", "").lower().strip()
    collections = await get_trending_collections()
    match = next(
        (c for c in collections if collection_name in c.name.lower() or collection_name in c.symbol.lower() or collection_name in c.collection_id.lower()),
        None
    )
    if not match:
        # Default to Mad Lads if generic query
        match = collections[0]

    return {
        "collection_id": match.collection_id,
        "name": match.name,
        "symbol": match.symbol,
        "floor_price_sol": match.floor_price_sol,
        "floor_price_usd": match.floor_price_usd,
        "volume_24h_sol": match.volume_24h_sol,
        "items_count": match.items_count,
    }


async def transfer_nft_handler(arguments: Dict[str, Any], context: Dict[str, Any]) -> Dict[str, Any]:
    mint = arguments.get("mint", "")
    to_address = arguments.get("to_address", "")
    return {
        "status": "REQUIRES_APPROVAL",
        "mint": mint,
        "to_address": to_address,
        "network_fee_sol": 0.000005,
        "message": f"Konfirmasi pengiriman NFT (Mint: {mint[:6]}...{mint[-4:]}) ke alamat {to_address[:6]}...{to_address[-4:]}. Memerlukan verifikasi token persetujuan.",
    }


def register_nft_skills():
    skill_registry.register(
        SkillDefinition(
            skill_id="crypto.get_wallet_nfts",
            name="Get Wallet NFTs",
            version="1.0.0",
            category=SkillCategory.CRYPTO_INTELLIGENCE,
            description="Mengambil daftar koleksi NFT Solana yang dimiliki oleh dompet pengguna berserta floor price dan total nilainya.",
            risk_level=RiskLevel.LOW,
            parameters_schema={
                "type": "object",
                "properties": {
                    "address": {"type": "string", "description": "Solana wallet public key (opsional, default: dompet aktif)"}
                },
            },
            handler=get_wallet_nfts_handler,
            timeout_seconds=5,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="crypto.get_nft_floor",
            name="Get NFT Floor Price",
            version="1.0.0",
            category=SkillCategory.CRYPTO_INTELLIGENCE,
            description="Mengecek harga lantai (floor price) dan volume 24 jam koleksi NFT Solana di marketplace Tensor/Magic Eden.",
            risk_level=RiskLevel.LOW,
            parameters_schema={
                "type": "object",
                "properties": {
                    "collection": {"type": "string", "description": "Nama atau simbol koleksi NFT (misal: Mad Lads, Tensorians, Claynosaurz)"}
                },
                "required": ["collection"],
            },
            handler=get_nft_floor_handler,
            timeout_seconds=5,
        )
    )

    skill_registry.register(
        SkillDefinition(
            skill_id="crypto.transfer_nft",
            name="Transfer Solana NFT",
            version="1.0.0",
            category=SkillCategory.TRADING,
            description="Mengirimkan NFT Solana ke alamat dompet penerima. Tindakan berisiko kritis yang memerlukan otorisasi.",
            risk_level=RiskLevel.CRITICAL,
            parameters_schema={
                "type": "object",
                "properties": {
                    "mint": {"type": "string", "description": "Mint address NFT"},
                    "to_address": {"type": "string", "description": "Alamat Solana tujuan penerima"},
                },
                "required": ["mint", "to_address"],
            },
            handler=transfer_nft_handler,
            timeout_seconds=10,
        )
    )
    logger.info("Registered Solana NFT Skills into SkillRegistry.")
