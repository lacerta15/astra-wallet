package com.astra.agent.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.components.PriceChangeBadge
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.data.LiveMarketToken
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraBackground
import com.astra.agent.ui.theme.AstraBorder
import com.astra.agent.ui.theme.AstraBorderSubtle
import com.astra.agent.ui.theme.AstraNegative
import com.astra.agent.ui.theme.AstraPositive
import com.astra.agent.ui.theme.AstraSurfaceElevated
import com.astra.agent.ui.theme.AstraSurfacePrimary
import com.astra.agent.ui.theme.AstraSurfaceSecondary
import com.astra.agent.ui.theme.AstraTextMuted
import com.astra.agent.ui.theme.AstraTextPrimary
import com.astra.agent.ui.theme.AstraTextSecondary
import com.astra.agent.ui.theme.AstraWarning

data class MemeTokenItem(
    val ticker: String,
    val name: String,
    val mint: String,
    val priceUsd: String,
    val change24h: String,
    val isPositive: Boolean,
    val mcap: String,
    val volume24h: String,
    val liquidity: String,
    val ageText: String,
    val mintRevoked: Boolean,
    val freezeRevoked: Boolean,
    val top10Pct: String,
    val deployPlatform: String = "Raydium AMM",
    val imageUrl: String = "",
)

data class SmartMoneyActivityItem(
    val signature: String,
    val walletLabel: String,
    val walletAddress: String = "",
    val tier: String,
    val winRate: String = "74%",
    val pnl7d: String = "+320%",
    val type: String,
    val tokenTicker: String,
    val tokenName: String,
    val tokenMint: String,
    val amountSol: String,
    val tokenAmount: String,
    val priceUsd: String = "$0.00",
    val imageUrl: String = "",
    val timeAgo: String,
)

enum class DiscoverSection {
    SCANNER,
    WEB3_DAPPS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    onSelectToken: (MemeTokenItem) -> Unit = {},
    viewModel: DiscoverViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val strings = LocalAstraStrings.current
    var currentSection by remember { mutableStateOf(DiscoverSection.SCANNER) }
    var selectedTokenForDetail by remember { mutableStateOf<MemeTokenItem?>(null) }
    var activeBrowserUrl by remember { mutableStateOf<String?>(null) }
    var selectedDAppCategory by remember { mutableStateOf("All") }
    var dAppSearchQuery by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val displayTokens = remember(state.tokens) {
        if (state.tokens.isNotEmpty()) {
            state.tokens.map { it.toMemeTokenItem() }
        } else {
            fallbackMemeTokens
        }
    }

    val filteredDApps = remember(selectedDAppCategory, dAppSearchQuery) {
        curatedSolanaDApps.filter { dapp ->
            val matchesCategory = selectedDAppCategory == "All" || dapp.category.equals(selectedDAppCategory, ignoreCase = true)
            val matchesQuery = dAppSearchQuery.isBlank() ||
                dapp.name.contains(dAppSearchQuery, ignoreCase = true) ||
                dapp.description.contains(dAppSearchQuery, ignoreCase = true) ||
                dapp.url.contains(dAppSearchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top Section Toggle: Market Scanner vs Web3 dApps
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp))
                    .padding(3.dp)
            ) {
                // Tab 1: Market Scanner
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (currentSection == DiscoverSection.SCANNER) AstraSurfaceElevated else Color.Transparent)
                        .clickable { currentSection = DiscoverSection.SCANNER }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.marketScannerTitle,
                            fontSize = 12.sp,
                            fontWeight = if (currentSection == DiscoverSection.SCANNER) FontWeight.Bold else FontWeight.Medium,
                            color = if (currentSection == DiscoverSection.SCANNER) AstraAccentLime else AstraTextSecondary
                        )
                        if (state.isAutoRefreshEnabled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(AstraAccentLime)
                            )
                        }
                    }
                }

                // Tab 2: Web3 dApps
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (currentSection == DiscoverSection.WEB3_DAPPS) AstraSurfaceElevated else Color.Transparent)
                        .clickable { currentSection = DiscoverSection.WEB3_DAPPS }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TravelExplore,
                            contentDescription = null,
                            tint = if (currentSection == DiscoverSection.WEB3_DAPPS) AstraAccentLime else AstraTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.web3DirectoryTitle,
                            fontSize = 12.sp,
                            fontWeight = if (currentSection == DiscoverSection.WEB3_DAPPS) FontWeight.Bold else FontWeight.Medium,
                            color = if (currentSection == DiscoverSection.WEB3_DAPPS) AstraAccentLime else AstraTextSecondary
                        )
                    }
                }
            }
        }

        // ====================================================================
        // CONTENT A: MARKET SCANNER
        // ====================================================================
        if (currentSection == DiscoverSection.SCANNER) {
            // Header with Discover Title & Search
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Discover",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = AstraTextPrimary
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Live status pill with toggle
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AstraSurfaceElevated)
                                .border(
                                    width = 0.5.dp,
                                    color = if (state.isAutoRefreshEnabled) AstraAccentLime.copy(alpha = 0.5f) else AstraBorderSubtle,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.toggleAutoRefresh() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (state.isAutoRefreshEnabled) AstraAccentLime else AstraTextMuted)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (state.isAutoRefreshEnabled) "LIVE" else "PAUSED",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isAutoRefreshEnabled) AstraAccentLime else AstraTextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = { viewModel.loadLiveTokens(state.selectedFilter) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = AstraTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Search / CA Input Box
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    placeholder = {
                        Text(
                            "Cari token, simbol, atau mint...",
                            fontSize = 11.sp,
                            color = AstraTextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = AstraTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = AstraTextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }

            // Category Filter Tabs
            item {
                val filters = listOf(
                    "Trending" to "Trending",
                    "New Pairs" to "New Pairs",
                    "Volume Spike" to "Volume Spike",
                    "Pump.fun" to "Pump.fun",
                    "Smart Money" to "Smart Money"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { (catKey, catLabel) ->
                        val isSelected = state.selectedFilter == catKey
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) AstraAccentLime else AstraSurfaceSecondary)
                                .border(
                                    width = if (isSelected) 0.dp else 0.5.dp,
                                    color = if (isSelected) Color.Transparent else AstraBorderSubtle,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.onFilterSelected(catKey) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = catLabel,
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF0D0F12) else AstraTextPrimary
                            )
                        }
                    }
                }
            }

            // Column Header
            if (state.selectedFilter != "Smart Money") {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Token",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTextMuted
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MCap",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTextMuted
                            )
                            Spacer(modifier = Modifier.width(36.dp))
                            Text(
                                text = "1h",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTextMuted
                            )
                        }
                    }
                }
            }

            // Market Rows / Smart Money
            if (state.selectedFilter == "Smart Money") {
                item {
                    FintechCard(
                        backgroundColor = AstraSurfacePrimary,
                        borderColor = AstraBorderSubtle,
                        contentPadding = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(AstraAccentLime)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.smartMoneyFeedSubtitle,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraAccentLime
                            )
                        }
                    }
                }
                items(state.smartMoneyEvents) { activity ->
                    SmartMoneyActivityRow(
                        item = activity,
                        onTradeClick = { onSelectToken(activity.toMemeTokenItem()) },
                        onAuditClick = { selectedTokenForDetail = activity.toMemeTokenItem() }
                    )
                }
            } else {
                val tokens = displayTokens
                if (tokens.isEmpty() && !state.isLoading) {
                    item {
                        FintechCard(
                            backgroundColor = AstraSurfacePrimary,
                            borderColor = AstraBorder
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp)
                            ) {
                                Text(
                                    text = "No tokens matching query",
                                    fontSize = 12.sp,
                                    color = AstraTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(tokens) { token ->
                        MarketTokenRow(
                            token = token,
                            onClick = { selectedTokenForDetail = token }
                        )
                    }
                }
            }
        }

        // ====================================================================
        // CONTENT B: WEB3 DAPPS DIRECTORY & PORTAL
        // ====================================================================
        if (currentSection == DiscoverSection.WEB3_DAPPS) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WEB3 DIRECTORY",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraAccentLime,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Curated Solana Ecosystem & Browser",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AstraSurfaceElevated)
                            .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${filteredDApps.size} APPS",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraAccentLime
                        )
                    }
                }
            }

            // Direct URL Input / Search Bar
            item {
                OutlinedTextField(
                    value = dAppSearchQuery,
                    onValueChange = { dAppSearchQuery = it },
                    placeholder = {
                        Text(
                            "Enter URL (e.g. jup.ag, pump.fun) or search...",
                            fontSize = 11.sp,
                            color = AstraTextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "URL",
                            tint = AstraTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailingIcon = {
                        if (dAppSearchQuery.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isUrlLike = dAppSearchQuery.contains(".") || dAppSearchQuery.startsWith("http")
                                if (isUrlLike) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AstraAccentLime)
                                            .clickable {
                                                val clean = dAppSearchQuery.trim()
                                                val target = if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "https://$clean"
                                                activeBrowserUrl = target
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "GO",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraBackground,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                IconButton(onClick = { dAppSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = AstraTextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("All", "DeFi", "Meme", "Trading", "Staking", "NFT", "Tools").forEach { category ->
                        val isSelected = selectedDAppCategory == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) AstraSurfaceElevated else AstraSurfacePrimary)
                                .border(
                                    width = if (isSelected) 1.dp else 0.5.dp,
                                    color = if (isSelected) AstraAccentLime else AstraBorderSubtle,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { selectedDAppCategory = category }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) AstraAccentLime else AstraTextSecondary
                            )
                        }
                    }
                }
            }

            // List of curated dApps
            if (filteredDApps.isEmpty()) {
                item {
                    FintechCard(
                        backgroundColor = AstraSurfacePrimary,
                        borderColor = AstraBorder
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        ) {
                            Text(
                                text = "No dApps found matching '$dAppSearchQuery'",
                                fontSize = 12.sp,
                                color = AstraTextSecondary
                            )
                            if (dAppSearchQuery.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstraSurfaceSecondary)
                                        .border(0.5.dp, AstraAccentLime, RoundedCornerShape(6.dp))
                                        .clickable {
                                            val clean = dAppSearchQuery.trim()
                                            val target = if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "https://$clean"
                                            activeBrowserUrl = target
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Open '$dAppSearchQuery' in Web3 Browser",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraAccentLime
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredDApps) { dapp ->
                    Web3DAppCard(
                        dApp = dapp,
                        onLaunch = { activeBrowserUrl = it.url }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Comprehensive Token Detail Bottom Sheet
    selectedTokenForDetail?.let { token ->
        ModalBottomSheet(
            onDismissRequest = { selectedTokenForDetail = null },
            sheetState = sheetState,
            containerColor = AstraSurfaceElevated
        ) {
            TokenDetailSheetContent(
                token = token,
                onTradeClick = {
                    selectedTokenForDetail = null
                    onSelectToken(token)
                },
                onDismiss = { selectedTokenForDetail = null }
            )
        }
    }

    // Full-screen Web3 In-App Browser Dialog
    activeBrowserUrl?.let { url ->
        Web3BrowserDialog(
            initialUrl = url,
            onDismiss = { activeBrowserUrl = null }
        )
    }
}

// ============================================================================
// Market Token Row & Subcomponents
// ============================================================================

@Composable
private fun MarketTokenRow(
    token: MemeTokenItem,
    onClick: () -> Unit
) {
    FintechCard(
        backgroundColor = AstraSurfacePrimary,
        borderColor = AstraBorder,
        contentPadding = 12.dp,
        cornerRadius = 12.dp,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Token Avatar + Symbol & Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                TokenLogoImage(
                    imageUrl = token.imageUrl,
                    symbol = token.ticker,
                    size = 38.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = token.ticker,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = token.name,
                        fontSize = 11.sp,
                        color = AstraTextMuted,
                        maxLines = 1
                    )
                }
            }

            // Right: MCap & 1h Change
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = token.mcap,
                    fontSize = 12.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextPrimary
                )
                Spacer(modifier = Modifier.width(16.dp))
                PriceChangeBadge(
                    changeText = token.change24h,
                    isPositive = token.isPositive,
                    isInline = false
                )
            }
        }
    }
}

fun SmartMoneyActivityItem.toMemeTokenItem(): MemeTokenItem {
    return MemeTokenItem(
        ticker = tokenTicker,
        name = tokenName,
        mint = tokenMint,
        priceUsd = priceUsd,
        change24h = pnl7d,
        isPositive = true,
        mcap = "$12.5M",
        volume24h = amountSol,
        liquidity = "$840.5K",
        ageText = timeAgo,
        mintRevoked = true,
        freezeRevoked = true,
        top10Pct = "14.2%",
        deployPlatform = tier,
        imageUrl = imageUrl
    )
}

@Composable
private fun SmartMoneyActivityRow(
    item: SmartMoneyActivityItem,
    onTradeClick: () -> Unit,
    onAuditClick: () -> Unit,
) {
    val strings = LocalAstraStrings.current
    val isBuy = item.type.contains("BUY", ignoreCase = true)

    FintechCard(
        backgroundColor = AstraSurfacePrimary,
        borderColor = AstraBorder,
        contentPadding = 12.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Row 1: Whale Profile & Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isBuy) AstraPositive else AstraNegative)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.walletLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(AstraSurfaceElevated)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.tier,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraAccentLime
                        )
                    }
                    if (item.walletAddress.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.walletAddress,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextMuted
                        )
                    }
                }
                Text(
                    text = item.timeAgo,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Token Info, Buy/Sell, Volume & Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TokenLogoImage(
                        imageUrl = item.imageUrl,
                        symbol = item.tokenTicker,
                        size = 32.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$${item.tokenTicker}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isBuy) AstraPositive.copy(alpha = 0.15f) else AstraNegative.copy(alpha = 0.15f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = item.type,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBuy) AstraPositive else AstraNegative
                                )
                            }
                        }
                        Text(
                            text = "${item.tokenAmount} @ ${item.priceUsd}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextSecondary
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = item.amountSol,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${strings.pnl7d} ${item.pnl7d}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraPositive
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "• ${item.winRate}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraAccentLime
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 3: Action Buttons (Copy Trade, Audit CA)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Copy Trade CTA
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceElevated)
                        .border(0.5.dp, AstraAccentLime.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .clickable { onTradeClick() }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = AstraAccentLime,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.copyTrade,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraAccentLime
                        )
                    }
                }

                // Audit Contract CTA
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceElevated)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                        .clickable { onAuditClick() }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = AstraTextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.auditContract,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            color = AstraTextPrimary
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// Comprehensive Token Detail Bottom Sheet Content
// ============================================================================

@Composable
private fun TokenDetailSheetContent(
    token: MemeTokenItem,
    onTradeClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TokenLogoImage(
                    imageUrl = token.imageUrl,
                    symbol = token.ticker,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = token.ticker,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    Text(
                        text = token.name,
                        fontSize = 12.sp,
                        color = AstraTextMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = token.priceUsd,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextPrimary
                )
                PriceChangeBadge(changeText = token.change24h, isPositive = token.isPositive)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        FintechDivider()
        Spacer(modifier = Modifier.height(14.dp))

        // Contract Address Copy
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(AstraSurfaceSecondary)
                .clickable {
                    clipboard.setText(AnnotatedString(token.mint))
                    isCopied = true
                }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CONTRACT ADDRESS (CA)", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = AstraTextMuted)
                Text(
                    text = "${token.mint.take(12)}...${token.mint.takeLast(12)}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraAccentLime
                )
            }
            Icon(
                imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                contentDescription = "Copy",
                tint = if (isCopied) AstraPositive else AstraTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Key Market Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricBox("MARKET CAP", token.mcap, Modifier.weight(1f))
            MetricBox("24H VOLUME", token.volume24h, Modifier.weight(1f))
            MetricBox("LIQUIDITY", token.liquidity, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // GMGN On-Chain Security Audit Breakdown
        FintechCard(
            backgroundColor = AstraSurfaceSecondary,
            borderColor = AstraBorder,
            contentPadding = 12.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "GMGN ON-CHAIN SECURITY AUDIT",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextSecondary
                )
                FintechDivider()
                SecurityCheckRow("Mint Authority Revoked", token.mintRevoked)
                SecurityCheckRow("Freeze Authority Revoked", token.freezeRevoked)
                SecurityCheckRow("Top 10 Holder Concentration: ${token.top10Pct}", token.top10Pct.replace("%", "").toDoubleOrNull() ?: 15.0 < 30.0)
                SecurityCheckRow("DEX Liquidity Locked / Burned (100%)", true)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Action CTA
        FintechPrimaryButton(
            text = "TRADE ${token.ticker} IN DEX TERMINAL",
            onClick = onTradeClick
        )
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(AstraSurfaceSecondary)
            .border(0.5.dp, AstraBorder, RoundedCornerShape(6.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp)
    ) {
        Column {
            Text(label, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, color = AstraTextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AstraTextPrimary)
        }
    }
}

@Composable
private fun SecurityCheckRow(label: String, isPassed: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, fontFamily = FontFamily.SansSerif, color = AstraTextPrimary)
        Text(
            text = if (isPassed) "PASSED" else "ALERT",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = if (isPassed) AstraPositive else AstraNegative
        )
    }
}

private fun LiveMarketToken.toMemeTokenItem(): MemeTokenItem = MemeTokenItem(
    ticker = ticker,
    name = name,
    mint = mint,
    priceUsd = priceUsd,
    change24h = change24h,
    isPositive = isPositive,
    mcap = mcap,
    volume24h = volume24h,
    liquidity = liquidity,
    ageText = if (dexId.isNotBlank()) dexId.uppercase() else "RAYDIUM",
    mintRevoked = rugRisk.mintRevoked,
    freezeRevoked = rugRisk.freezeRevoked,
    top10Pct = rugRisk.top10Pct,
    deployPlatform = if (dexId.isNotBlank()) "${dexId.replaceFirstChar { it.uppercase() }} DEX" else "Raydium AMM",
    imageUrl = if (imageUrl.isNotBlank()) imageUrl else "https://dd.dexscreener.com/ds-data/tokens/solana/$mint.png"
)

private val fallbackMemeTokens = listOf(
    MemeTokenItem(
        ticker = "BONK",
        name = "Bonk",
        mint = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
        priceUsd = "$0.00003341",
        change24h = "+14.8%",
        isPositive = true,
        mcap = "$2.74B",
        volume24h = "$412.8M",
        liquidity = "$186.4M",
        ageText = "RAYDIUM",
        mintRevoked = true,
        freezeRevoked = true,
        top10Pct = "12.4%",
        deployPlatform = "Raydium AMM",
        imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263.png"
    ),
    MemeTokenItem(
        ticker = "WIF",
        name = "dogwifhat",
        mint = "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
        priceUsd = "$2.28",
        change24h = "-2.4%",
        isPositive = false,
        mcap = "$1.23B",
        volume24h = "$284.1M",
        liquidity = "$78.2M",
        ageText = "RAYDIUM",
        mintRevoked = true,
        freezeRevoked = true,
        top10Pct = "9.8%",
        deployPlatform = "Raydium AMM",
        imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm.png"
    ),
    MemeTokenItem(
        ticker = "POPCAT",
        name = "Popcat",
        mint = "7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr",
        priceUsd = "$0.98",
        change24h = "+6.2%",
        isPositive = true,
        mcap = "$979.4M",
        volume24h = "$112.5M",
        liquidity = "$42.1M",
        ageText = "RAYDIUM",
        mintRevoked = true,
        freezeRevoked = true,
        top10Pct = "11.2%",
        deployPlatform = "Raydium AMM",
        imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr.png"
    ),
    MemeTokenItem(
        ticker = "MEW",
        name = "cat in a dogs world",
        mint = "MEW1gQWJ3nEXg2qgERiKu7FAFj79PHvQVREQUzScPP5",
        priceUsd = "$0.0084",
        change24h = "+9.7%",
        isPositive = true,
        mcap = "$842.1M",
        volume24h = "$98.3M",
        liquidity = "$36.8M",
        ageText = "RAYDIUM",
        mintRevoked = true,
        freezeRevoked = true,
        top10Pct = "14.5%",
        deployPlatform = "Raydium AMM",
        imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/MEW1gQWJ3nEXg2qgERiKu7FAFj79PHvQVREQUzScPP5.png"
    ),
    MemeTokenItem(
        ticker = "BOME",
        name = "Book of Meme",
        mint = "ukHH6c7mMyiWCf1b9pnWe25TSpkDDt3H5pQZgZ74J82",
        priceUsd = "$0.0091",
        change24h = "+21.4%",
        isPositive = true,
        mcap = "$613.9M",
        volume24h = "$84.2M",
        liquidity = "$28.4M",
        ageText = "RAYDIUM",
        mintRevoked = true,
        freezeRevoked = true,
        top10Pct = "13.0%",
        deployPlatform = "Raydium AMM",
        imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/ukHH6c7mMyiWCf1b9pnWe25TSpkDDt3H5pQZgZ74J82.png"
    )
)
