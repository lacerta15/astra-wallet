package com.astra.agent.data

data class NftAttributeItem(
    val traitType: String,
    val value: String,
    val rarityPercent: Double? = null,
)

data class NftItem(
    val mint: String,
    val name: String,
    val symbol: String,
    val collection: String,
    val collectionId: String,
    val imageUrl: String,
    val description: String,
    val floorPriceSol: Double,
    val floorPriceUsd: Double,
    val attributes: List<NftAttributeItem> = emptyList(),
    val owner: String,
    val verified: Boolean = true,
    val standard: String = "Metaplex Core",
)

data class NftPortfolioSummary(
    val totalCount: Int,
    val totalFloorSol: Double,
    val totalFloorUsd: Double,
    val nfts: List<NftItem>,
)

data class NftCollectionSummary(
    val collectionId: String,
    val name: String,
    val symbol: String,
    val floorPriceSol: Double,
    val floorPriceUsd: Double,
    val volume24hSol: Double,
    val itemsCount: Int,
    val imageUrl: String,
)

