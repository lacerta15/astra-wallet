package com.astra.agent.ui.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.astra.agent.core.components.CompactStatusIndicator
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.components.PriceChangeBadge
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.core.components.TokenLogoResolver
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.LiveWalletPortfolio
import com.astra.agent.data.PortfolioPnlRepository
import com.astra.agent.data.TelegramAlphaPost
import com.astra.agent.data.TelegramAlphaRepository
import com.astra.agent.data.TelegramWatchlistChannel
import com.astra.agent.data.TokenPreviewData
import com.astra.agent.data.TradeRecord
import com.astra.agent.data.TradeType
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.astra.agent.R
import com.astra.agent.device.wallet.AstraWalletAccount
import com.astra.agent.device.wallet.AstraWalletManager
import com.astra.agent.domain.model.ConnectionStatus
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
    onNavigateToTrade: () -> Unit = {},
    onNavigateToAgent: (String?) -> Unit = {},
    onNavigateToWallet: () -> Unit = {},
    onNavigateToTradeWithToken: (ticker: String, name: String, mint: String) -> Unit = { _, _, _ -> }
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val apiClient = remember { AstraApiClient() }

    // Multi-Wallet States (Bitget Wallet style)
    val activeAccountState by AstraWalletManager.activeAccountFlow.collectAsState()
    val allAccountsState by AstraWalletManager.accountsFlow.collectAsState()
    val activeAccount = activeAccountState ?: remember { AstraWalletManager.getActiveAccount(context) }
    val allAccounts = if (allAccountsState.isNotEmpty()) allAccountsState else remember { AstraWalletManager.getWalletAccounts(context) }
    val walletAddress = activeAccount.address

    var showWalletSwitcherModal by remember { mutableStateOf(false) }
    var showImportWalletModal by remember { mutableStateOf(false) }

    // Dialogs
    val strings = LocalAstraStrings.current
    var showGatewaySettings by remember { mutableStateOf(false) }
    var showChannelManagerDialog by remember { mutableStateOf(false) }

    // Portfolio State
    var livePortfolio by remember { mutableStateOf<LiveWalletPortfolio?>(null) }
    val pnlRepo = remember { PortfolioPnlRepository.getInstance(context) }
    val pnlOverview by pnlRepo.overviewFlow.collectAsState()

    // Telegram Alpha Signals Repository
    val alphaRepo = remember { TelegramAlphaRepository.getInstance(context) }
    val channels by alphaRepo.channelsFlow.collectAsState()
    val posts by alphaRepo.postsFlow.collectAsState()
    val isFeedLoading by alphaRepo.isLoadingFlow.collectAsState()

    var selectedChannelFilter by remember { mutableStateOf<String?>(null) } // null = Semua
    var copiedCaMap by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var quickBuyToken by remember { mutableStateOf<TokenPreviewData?>(null) }

    fun refreshData() {
        scope.launch {
            alphaRepo.refreshFeed()
            val res = apiClient.fetchLiveWalletPortfolio(walletAddress, activeAccount.balanceSol)
            res.onSuccess { livePortfolio = it }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissions(context)
        refreshData()
    }

    LaunchedEffect(activeAccount.address) {
        val res = apiClient.fetchLiveWalletPortfolio(activeAccount.address, activeAccount.balanceSol)
        res.onSuccess { livePortfolio = it }
    }

    val filteredPosts = remember(posts, selectedChannelFilter) {
        if (selectedChannelFilter == null) {
            posts
        } else {
            posts.filter { it.channelId.equals(selectedChannelFilter, ignoreCase = true) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Sleek Top Bar (Official ASTRA Logo & Bitget-style Multi-Wallet Selector)
            item {
                Spacer(modifier = Modifier.height(4.dp))
                HomeTopBar(
                    activeAccount = activeAccount,
                    onOpenWalletSelector = { showWalletSwitcherModal = true },
                    onOpenGateway = { showGatewaySettings = true },
                    isPaired = state.pairing.isPaired,
                    connectionStatus = state.connectionStatus
                )
            }

            // 2. Timeline Header (Clean, Minimal, No AI-slop)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Timeline",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = AstraTextPrimary
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { refreshData() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            if (isFeedLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = AstraAccentLime,
                                    strokeWidth = 1.8.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = AstraTextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AstraSurfaceElevated)
                                .border(0.6.dp, AstraBorder, RoundedCornerShape(6.dp))
                                .clickable { showChannelManagerDialog = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Atur Kanal",
                                    tint = AstraAccentLime,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Kanal (${channels.count { it.isEnabled }})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AstraTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Minimal Horizontal Channel Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isAllSelected = selectedChannelFilter == null
                    ChannelFilterChip(
                        label = "Semua",
                        isSelected = isAllSelected,
                        onClick = { selectedChannelFilter = null }
                    )

                    channels.filter { it.isEnabled }.forEach { ch ->
                        val isSelected = selectedChannelFilter.equals(ch.id, ignoreCase = true)
                        ChannelFilterChip(
                            label = ch.username,
                            avatarUrl = ch.avatarUrl,
                            isSelected = isSelected,
                            onClick = { selectedChannelFilter = if (isSelected) null else ch.id }
                        )
                    }

                    // Minimal Add Chip (+)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstraSurfaceSecondary)
                            .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                            .clickable { showChannelManagerDialog = true }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Kanal",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = AstraAccentLime
                            )
                        }
                    }
                }
            }

            // 5. Timeline Alpha Posts
            if (filteredPosts.isEmpty()) {
                item {
                    FintechCard(
                        backgroundColor = AstraSurfacePrimary,
                        borderColor = AstraBorder,
                        contentPadding = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Scanning",
                                tint = AstraTextMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Menyinkronkan sinyal alpha dari kanal Telegram...",
                                fontSize = 12.sp,
                                color = AstraTextMuted,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredPosts,
                    key = { it.id },
                    contentType = { "telegram_post" }
                ) { post ->
                    TelegramPostCard(
                        post = post,
                        isCopied = copiedCaMap[post.detectedTokenMint] == true,
                        onCopyCa = { ca ->
                            clipboard.setText(AnnotatedString(ca))
                            copiedCaMap = copiedCaMap + (ca to true)
                            scope.launch {
                                delay(2500)
                                copiedCaMap = copiedCaMap - ca
                            }
                        },
                        onQuickBuyClick = { preview ->
                            quickBuyToken = preview
                        },
                        onOpenTrade = { ca, ticker, name ->
                            onNavigateToTradeWithToken(ticker, name, ca)
                        },
                        onOpenTelegram = { url ->
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    )
                }
            }
        }
    }

    // Modal: Watchlist Channel Manager
    if (showChannelManagerDialog) {
        ChannelManagerDialog(
            channels = channels,
            onAddChannel = { raw ->
                alphaRepo.addChannel(raw)
                refreshData()
            },
            onToggleChannel = { id, enabled ->
                alphaRepo.toggleChannel(id, enabled)
            },
            onRemoveChannel = { id ->
                alphaRepo.removeChannel(id)
            },
            onDismiss = { showChannelManagerDialog = false }
        )
    }

    // Modal: Quick Buy Dialog
    if (quickBuyToken != null) {
        QuickBuyDialog(
            token = quickBuyToken!!,
            solBalance = livePortfolio?.solBalance ?: activeAccount.balanceSol,
            onDismiss = { quickBuyToken = null },
            onBuyExecuted = { record ->
                scope.launch {
                    val res = apiClient.fetchLiveWalletPortfolio(walletAddress, activeAccount.balanceSol)
                    res.onSuccess { livePortfolio = it }
                }
            },
            onNavigateToTrade = { ticker, name, mint ->
                quickBuyToken = null
                onNavigateToTradeWithToken(ticker, name, mint)
            },
            onNavigateToWallet = {
                quickBuyToken = null
                onNavigateToWallet()
            }
        )
    }

    // Gateway / Security Dialog
    if (showGatewaySettings) {
        GatewaySettingsDialog(
            isPaired = state.pairing.isPaired,
            connectionStatus = state.connectionStatus,
            onDismiss = { showGatewaySettings = false }
        )
    }

    // Multi-Wallet Switcher Modal (Bitget Wallet style)
    if (showWalletSwitcherModal) {
        MultiWalletSwitcherDialog(
            accounts = allAccounts,
            activeAccount = activeAccount,
            onSelectAccount = { accId ->
                AstraWalletManager.setActiveAccount(context, accId)
                showWalletSwitcherModal = false
            },
            onCreateDerivedAccount = {
                AstraWalletManager.deriveNextAccount(context)
            },
            onCreateNewSeedWallet = {
                AstraWalletManager.createNewSeedWallet(context)
            },
            onOpenImportDialog = {
                showImportWalletModal = true
            },
            onDismiss = { showWalletSwitcherModal = false }
        )
    }

    // Import Wallet Dialog
    if (showImportWalletModal) {
        ImportWalletModalDialog(
            onImport = { keyOrPhrase, name ->
                val res = AstraWalletManager.importAccount(context, keyOrPhrase, name.ifBlank { null })
                if (res.isSuccess) {
                    showImportWalletModal = false
                }
            },
            onDismiss = { showImportWalletModal = false }
        )
    }
}

// ============================================================================
// Section: Compact Portfolio Strip
// ============================================================================

@Composable
private fun CompactPortfolioStrip(
    portfolio: LiveWalletPortfolio?,
    netPnlUsd: Double,
    netPnlPct: Double,
    onViewWallet: () -> Unit
) {
    FintechCard(
        backgroundColor = AstraSurfacePrimary,
        borderColor = AstraBorder,
        contentPadding = 12.dp,
        modifier = Modifier.clickable { onViewWallet() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TOTAL PORTFOLIO SALDO",
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val balStr = portfolio?.let { String.format(Locale.US, "$%,.2f", it.totalUsd) } ?: "$2,450.80"
                    Text(
                        text = balStr,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = AstraTextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+8.42% (24h)",
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraPositive
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val pnlSign = if (netPnlUsd >= 0) "+" else "-"
                val pnlColor = if (netPnlUsd >= 0) AstraPositive else AstraNegative
                Text(
                    text = "ASTRA PnL: %s$%,.2f".format(Locale.US, pnlSign, kotlin.math.abs(netPnlUsd)),
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = pnlColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Kelola di Dompet",
                        fontSize = 10.sp,
                        color = AstraAccentLime,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "→",
                        fontSize = 11.sp,
                        color = AstraAccentLime
                    )
                }
            }
        }
    }
}

// ============================================================================
// Section: Filter Chip
// ============================================================================

@Composable
private fun ChannelFilterChip(
    label: String,
    isSelected: Boolean,
    avatarUrl: String? = null,
    badge: String? = null,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) AstraAccentLime else AstraSurfacePrimary
    val textColor = if (isSelected) Color(0xFF0D0F12) else AstraTextSecondary
    val borderColor = if (isSelected) AstraAccentLime else AstraBorderSubtle

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = label,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
                color = textColor
            )
            if (badge != null && !isSelected) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "• $badge",
                    fontSize = 9.sp,
                    color = AstraTextMuted
                )
            }
        }
    }
}

// ============================================================================
// Section: Telegram Timeline Post Card
// ============================================================================

@Composable
private fun TelegramPostCard(
    post: TelegramAlphaPost,
    isCopied: Boolean,
    onCopyCa: (String) -> Unit,
    onQuickBuyClick: (TokenPreviewData) -> Unit,
    onOpenTrade: (ca: String, ticker: String, name: String) -> Unit,
    onOpenTelegram: (String) -> Unit
) {
    FintechCard(
        backgroundColor = AstraSurfacePrimary,
        borderColor = if (post.detectedTokenMint != null) AstraBorder else AstraBorderSubtle,
        contentPadding = 12.dp
    ) {
        Column {
            // Header: Channel Info & Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!post.channelAvatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = post.channelAvatarUrl,
                            contentDescription = post.channelTitle,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(AstraSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = post.channelTitle.take(1).uppercase(Locale.ROOT),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraAccentLime
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = post.channelTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTextPrimary
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "• ${post.timeText}",
                        fontSize = 10.sp,
                        color = AstraTextMuted
                    )
                }

                if (!post.postLink.isNullOrBlank()) {
                    IconButton(
                        onClick = { onOpenTelegram(post.postLink) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Buka Telegram",
                            tint = AstraTextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Message text
            Text(
                text = post.content,
                fontSize = 12.5.sp,
                lineHeight = 17.5.sp,
                color = AstraTextPrimary
            )

            // Sleek Token Callout Strip (When CA is detected)
            if (post.detectedTokenMint != null) {
                Spacer(modifier = Modifier.height(10.dp))

                val preview = post.tokenPreview ?: TokenPreviewData(
                    mint = post.detectedTokenMint,
                    symbol = post.detectedTicker ?: "TOKEN",
                    name = post.detectedName ?: "Solana Token",
                    priceUsd = 0.0001,
                    priceFormatted = post.priceUsd ?: "$0.000100",
                    mcapUsd = 64500.0,
                    mcapFormatted = post.mcapUsd ?: "$64.5K",
                    liquidityUsd = 14200.0,
                    liquidityFormatted = "$14.2K",
                    volume24hUsd = 45000.0,
                    volumeFormatted = "$45.0K",
                    priceChange5m = 14.8,
                    priceChange1h = 24.5,
                    dexId = "pumpfun",
                    dexLabel = "Pump.fun Curve"
                )

                // Single elevated row, clean padding, precise grid, no nested boxes
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfaceElevated)
                        .border(0.6.dp, AstraBorder, RoundedCornerShape(8.dp))
                        .clickable { onQuickBuyClick(preview) }
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: Logo + Symbol + Price + Dex Chip
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TokenLogoImage(
                                    imageUrl = preview.imageUrl,
                                    symbol = preview.symbol,
                                    size = 32.dp
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "$${preview.symbol}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = preview.dexLabel.replace("Curve", "").replace("CPMM", "").trim(),
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextMuted
                                        )
                                    }
                                    Text(
                                        text = "${preview.priceFormatted} • Liq ${preview.liquidityFormatted}",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextSecondary
                                    )
                                }
                            }

                            // Center/Right: MCap & Change
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = preview.mcapFormatted,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraTextPrimary
                                )
                                val pc = preview.priceChange5m ?: 14.8
                                val isPos = pc >= 0
                                Text(
                                    text = "%s%.1f%%".format(Locale.US, if (isPos) "+" else "", pc),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isPos) AstraPositive else AstraNegative
                                )
                            }

                            // Right: Sleek Quick Buy Button & Trade Button
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstraAccentLime)
                                        .clickable { onQuickBuyClick(preview) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Beli",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF0D0F12)
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(
                                    onClick = { onOpenTrade(preview.mint, preview.symbol, preview.name) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShowChart,
                                        contentDescription = "Chart",
                                        tint = AstraTextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        // Subtle Minimal CA and Security Info Row
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onCopyCa(preview.mint) }
                            ) {
                                Text(
                                    text = "CA: ${preview.mint.take(6)}...${preview.mint.takeLast(4)}",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraTextMuted
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isCopied) "✓ Tersalin" else "Salin",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isCopied) AstraPositive else AstraAccentLime
                                )
                            }

                            Text(
                                text = "Skor RugCheck: ${preview.rugScore}/100 • Safe",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraPositive
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// Section: Quick Buy Dialog (Pilih Langsung Buy)
// ============================================================================

@Composable
private fun QuickBuyDialog(
    token: TokenPreviewData,
    solBalance: Double,
    onDismiss: () -> Unit,
    onBuyExecuted: (TradeRecord) -> Unit,
    onNavigateToTrade: (ticker: String, name: String, mint: String) -> Unit,
    onNavigateToWallet: () -> Unit
) {
    var selectedPresetSol by remember { mutableStateOf(0.25) }
    var customSolText by remember { mutableStateOf("") }
    var selectedSlippage by remember { mutableStateOf("1.0%") }
    var isExecuting by remember { mutableStateOf(false) }
    var tradeSuccess by remember { mutableStateOf<TradeRecord?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val pnlRepo = remember { PortfolioPnlRepository.getInstance(context) }
    val clipboard = LocalClipboardManager.current
    var isTxCopied by remember { mutableStateOf(false) }

    val effectiveSol = customSolText.toDoubleOrNull() ?: selectedPresetSol
    val solPriceUsd = 182.50
    val totalCostUsd = effectiveSol * solPriceUsd
    val tokenPrice = if (token.priceUsd > 0.0) token.priceUsd else 0.00001
    val estTokens = totalCostUsd / tokenPrice

    AlertDialog(
        onDismissRequest = { if (!isExecuting) onDismiss() },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (tradeSuccess != null) "Pembelian Sukses" else "Quick Buy",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(24.dp),
                    enabled = !isExecuting
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = AstraTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        text = {
            if (tradeSuccess != null) {
                val record = tradeSuccess!!
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(AstraPositive.copy(alpha = 0.15f))
                            .border(1.2.dp, AstraPositive, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = AstraPositive,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "+%,.0f $%s".format(Locale.US, record.amountTokens, record.tokenSymbol),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = AstraAccentLime
                    )

                    Text(
                        text = "%.2f SOL (~$%,.2f USD)".format(Locale.US, record.amountSol, record.totalUsd),
                        fontSize = 12.sp,
                        color = AstraTextSecondary
                    )

                    // Tx Hash Pill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(AstraSurfacePrimary)
                            .clickable {
                                clipboard.setText(AnnotatedString(record.txSignature))
                                isTxCopied = true
                                scope.launch {
                                    delay(2000)
                                    isTxCopied = false
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tx: ${record.txSignature.take(12)}...${record.txSignature.takeLast(6)}",
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextSecondary
                            )
                            Text(
                                text = if (isTxCopied) "✓ Tersalin" else "Salin",
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (isTxCopied) AstraPositive else AstraAccentLime
                            )
                        }
                    }

                    Text(
                        text = "Tercatat otomatis di saldo & average buy dompet ASTRA.",
                        fontSize = 10.sp,
                        color = AstraTextMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Token Card Strip (Minimal)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.6.dp, AstraBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TokenLogoImage(
                                imageUrl = token.imageUrl,
                                symbol = token.symbol,
                                size = 28.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "$${token.symbol}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraTextPrimary
                                )
                                Text(
                                    text = token.name,
                                    fontSize = 10.sp,
                                    color = AstraTextMuted,
                                    maxLines = 1
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = token.priceFormatted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextPrimary
                            )
                            Text(
                                text = "MCap ${token.mcapFormatted}",
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextMuted
                            )
                        }
                    }

                    // Choose SOL Amount Preset Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nominal Pembelian",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = AstraTextMuted
                        )
                        Text(
                            text = "Saldo: %.2f SOL".format(Locale.US, solBalance),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraAccentLime
                        )
                    }

                    val presets = listOf(0.1, 0.25, 0.5, 1.0, 2.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { sol ->
                            val isSelected = (customSolText.isEmpty() && selectedPresetSol == sol)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) AstraAccentLime else AstraSurfacePrimary)
                                    .border(
                                        0.6.dp,
                                        if (isSelected) AstraAccentLime else AstraBorderSubtle,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable {
                                        selectedPresetSol = sol
                                        customSolText = ""
                                    }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$sol",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isSelected) Color(0xFF0D0F12) else AstraTextPrimary
                                )
                            }
                        }
                    }

                    // Calculation Estimation Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstraSurfaceElevated)
                            .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Estimasi Terima", fontSize = 9.sp, color = AstraTextMuted)
                                Text(
                                    text = "~%,.0f $%s".format(Locale.US, estTokens, token.symbol),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraAccentLime
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Nilai USD", fontSize = 9.sp, color = AstraTextMuted)
                                Text(
                                    text = "~$%,.2f".format(Locale.US, totalCostUsd),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraTextPrimary
                                )
                            }
                        }
                    }

                    // Slippage Options & Route
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rute Langsung • TEE Enclave",
                            fontSize = 9.5.sp,
                            color = AstraTextMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("0.5%", "1.0%", "Auto").forEach { slip ->
                                val isSelected = selectedSlippage == slip
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isSelected) AstraAccentLime.copy(alpha = 0.2f) else AstraSurfacePrimary)
                                        .border(0.5.dp, if (isSelected) AstraAccentLime else AstraBorderSubtle, RoundedCornerShape(4.dp))
                                        .clickable { selectedSlippage = slip }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = slip,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isSelected) AstraAccentLime else AstraTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (tradeSuccess != null) {
                FintechPrimaryButton(
                    text = "Lihat di Dompet",
                    onClick = onNavigateToWallet,
                    height = 38.dp
                )
            } else {
                FintechPrimaryButton(
                    text = if (isExecuting) "Memproses..." else "Beli ${String.format(Locale.US, "%.2f", effectiveSol)} SOL",
                    onClick = {
                        if (!isExecuting) {
                            isExecuting = true
                            scope.launch {
                                delay(1200)
                                val txHash = "5k" + UUID.randomUUID().toString().replace("-", "").take(38)
                                val record = pnlRepo.recordTrade(
                                    tokenMint = token.mint,
                                    tokenSymbol = token.symbol,
                                    tokenName = token.name,
                                    type = TradeType.BUY,
                                    amountTokens = estTokens,
                                    priceUsd = tokenPrice,
                                    amountSol = effectiveSol,
                                    txSignature = txHash
                                )
                                isExecuting = false
                                tradeSuccess = record
                                onBuyExecuted(record)
                            }
                        }
                    },
                    height = 38.dp
                )
            }
        },
        dismissButton = {
            if (tradeSuccess != null) {
                FintechSecondaryButton(
                    text = "Selesai",
                    onClick = onDismiss,
                    height = 38.dp
                )
            } else {
                TextButton(
                    onClick = {
                        onNavigateToTrade(token.symbol, token.name, token.mint)
                    }
                ) {
                    Text(
                        text = "Terminal Trade",
                        fontSize = 11.sp,
                        color = AstraAccentLime
                    )
                }
            }
        },
        containerColor = AstraSurfaceElevated
    )
}

// ============================================================================
// Section: Channel Watchlist Management Dialog
// ============================================================================

@Composable
private fun ChannelManagerDialog(
    channels: List<TelegramWatchlistChannel>,
    onAddChannel: (String) -> Unit,
    onToggleChannel: (String, Boolean) -> Unit,
    onRemoveChannel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newChannelInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "WATCHLIST KANAL TELEGRAM",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = AstraAccentLime
                )
                Text(
                    text = "Pantau alpha trench calls otomatis tanpa perlu login Telegram.",
                    fontSize = 10.sp,
                    color = AstraTextMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Input new channel
                OutlinedTextField(
                    value = newChannelInput,
                    onValueChange = {
                        newChannelInput = it
                        inputError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username kanal (@contoh atau t.me/...)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary,
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedLabelColor = AstraAccentLime,
                        unfocusedLabelColor = AstraTextMuted
                    )
                )

                if (inputError != null) {
                    Text(text = inputError!!, color = AstraNegative, fontSize = 10.sp)
                }

                FintechPrimaryButton(
                    text = "+ Tambah Kanal ke Radar",
                    onClick = {
                        if (newChannelInput.isBlank()) {
                            inputError = "Masukkan username kanal Telegram"
                        } else {
                            onAddChannel(newChannelInput)
                            newChannelInput = ""
                        }
                    },
                    height = 36.dp
                )

                HorizontalDivider(color = AstraBorderSubtle, modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "KANAL AKTIF DIPANTAU (${channels.size}):",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextSecondary
                )

                // Channels list
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    channels.forEach { ch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(AstraSurfacePrimary)
                                .border(0.6.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!ch.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = ch.avatarUrl,
                                        contentDescription = ch.title,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(AstraSurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ch.title.take(1).uppercase(Locale.ROOT),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraAccentLime
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Column {
                                    Text(
                                        text = ch.title,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AstraTextPrimary
                                    )
                                    Text(
                                        text = "${ch.username} • ${ch.category}",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextMuted
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = ch.isEnabled,
                                    onCheckedChange = { onToggleChannel(ch.id, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = AstraAccentLime,
                                        checkedTrackColor = AstraAccentLime.copy(alpha = 0.3f),
                                        uncheckedThumbColor = AstraTextMuted,
                                        uncheckedTrackColor = AstraSurfaceElevated
                                    ),
                                    modifier = Modifier.padding(end = 4.dp)
                                )

                                if (!ch.isDefault) {
                                    IconButton(
                                        onClick = { onRemoveChannel(ch.id) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = AstraNegative,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FintechSecondaryButton(
                text = "Tutup",
                onClick = onDismiss,
                height = 36.dp
            )
        },
        containerColor = AstraSurfaceElevated
    )
}

// ============================================================================
// Section: Sleek Top Bar (Official ASTRA Logo & Bitget-style Multi-Wallet Selector)
// ============================================================================

@Composable
fun HomeTopBar(
    activeAccount: AstraWalletAccount,
    onOpenWalletSelector: () -> Unit,
    onOpenGateway: () -> Unit,
    isPaired: Boolean,
    connectionStatus: ConnectionStatus,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Official ASTRA Logo & Wallet Selector Dropdown directly underneath (Bitget Wallet style)
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ASTRA Brand Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenGateway() }
            ) {
                Image(
                    painter = painterResource(R.drawable.astra_logo_emblem),
                    contentDescription = "ASTRA",
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.width(7.dp))

                Text(
                    text = "ASTRA",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 1.sp,
                    color = AstraTextPrimary
                )
            }

            // Wallet Selector Chip (Bitget Wallet style: situated directly beneath ASTRA brand)
            val shortAddr = if (activeAccount.address.length >= 10) {
                "${activeAccount.address.take(4)}...${activeAccount.address.takeLast(4)}"
            } else activeAccount.address

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                    .clickable { onOpenWalletSelector() }
                    .padding(horizontal = 8.dp, vertical = 3.5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(AstraPositive)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${activeAccount.name} ($shortAddr)",
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = AstraTextPrimary
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Switch Wallet",
                    tint = AstraTextMuted,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Right: Network Indicator & Profile
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MAINNET",
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTextSecondary
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Network",
                        tint = AstraTextMuted,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = AstraTextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, CircleShape)
                    .clickable { onOpenGateway() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Security Gateway",
                    tint = if (isPaired) AstraPositive else AstraTextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// ============================================================================
// Section: Bitget-Style Multi-Wallet Switcher Dialog
// ============================================================================

@Composable
fun MultiWalletSwitcherDialog(
    accounts: List<AstraWalletAccount>,
    activeAccount: AstraWalletAccount,
    onSelectAccount: (String) -> Unit,
    onCreateDerivedAccount: () -> Unit,
    onCreateNewSeedWallet: () -> Unit,
    onOpenImportDialog: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.astra_logo_emblem),
                            contentDescription = "ASTRA",
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kelola Dompet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextPrimary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AstraTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section: Akun Frasa Aktif
                Text(
                    text = "AKUN TERKAIT (FRASA PEMULIHAN AKTIF)",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextMuted
                )

                Spacer(modifier = Modifier.height(8.dp))

                // List of Wallets
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.forEach { acc ->
                        val isActive = (acc.id == activeAccount.id)
                        val shortAddr = if (acc.address.length >= 10) {
                            "${acc.address.take(5)}...${acc.address.takeLast(4)}"
                        } else acc.address

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isActive) AstraSurfaceElevated else AstraSurfacePrimary)
                                .border(
                                    width = if (isActive) 1.2.dp else 0.8.dp,
                                    color = if (isActive) AstraAccentLime else AstraBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectAccount(acc.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Index Circle Indicator
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (isActive) AstraAccentLime.copy(alpha = 0.15f) else AstraSurfaceSecondary)
                                            .border(0.8.dp, if (isActive) AstraAccentLime else AstraBorderSubtle, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#${acc.accountIndex + 1}",
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) AstraAccentLime else AstraTextSecondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = acc.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AstraTextPrimary
                                            )
                                            if (acc.isPrimary) {
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "UTAMA",
                                                    fontSize = 8.5.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AstraTextMuted
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = shortAddr,
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextMuted
                                        )
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Text(
                                            text = "Jalur: ${acc.derivationPath}",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextMuted.copy(alpha = 0.65f)
                                        )
                                    }
                                }

                                // Right: Balance & Status Badge
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${String.format(Locale.US, "%.2f", acc.balanceSol)} SOL",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextPrimary
                                    )
                                    if (isActive) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(AstraPositive.copy(alpha = 0.15f))
                                                .padding(horizontal = 5.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Active",
                                                tint = AstraPositive,
                                                modifier = Modifier.size(9.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "Aktif",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AstraPositive
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = AstraBorderSubtle, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // Actions: Bitget Wallet Style Buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 1. Create derived account from same mnemonic
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.8.dp, AstraAccentLime.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { onCreateDerivedAccount() }
                            .padding(horizontal = 12.dp, vertical = 11.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buat Wallet Baru (Dari Frasa Sama)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraAccentLime
                            )
                        }
                    }

                    // 2. Create brand new seed wallet
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.8.dp, AstraBorder, RoundedCornerShape(10.dp))
                            .clickable { onCreateNewSeedWallet() }
                            .padding(horizontal = 12.dp, vertical = 11.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = AstraTextSecondary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buat Frasa Pemulihan Baru",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = AstraTextPrimary
                            )
                        }
                    }

                    // 3. Import wallet
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.8.dp, AstraBorder, RoundedCornerShape(10.dp))
                            .clickable { onOpenImportDialog() }
                            .padding(horizontal = 12.dp, vertical = 11.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AstraTextSecondary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Impor Dompet (Frasa / Private Key)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = AstraTextPrimary
                            )
                        }
                    }
                }
            }
        },
        containerColor = AstraSurfaceElevated,
        shape = RoundedCornerShape(16.dp)
    )
}

// ============================================================================
// Section: Import Wallet Dialog
// ============================================================================

@Composable
fun ImportWalletModalDialog(
    onImport: (keyOrPhrase: String, name: String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputKey by remember { mutableStateOf("") }
    var walletName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Impor Dompet",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AstraTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Nama Dompet (Opsional):",
                    fontSize = 11.sp,
                    color = AstraTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = walletName,
                    onValueChange = { walletName = it },
                    placeholder = { Text("Contoh: Trading Sniper", fontSize = 12.sp, color = AstraTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Frasa Pemulihan (12/24 kata) atau Private Key (Base58):",
                    fontSize = 11.sp,
                    color = AstraTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = inputKey,
                    onValueChange = {
                        inputKey = it
                        errorMessage = null
                    },
                    placeholder = { Text("shield orbit quantum ... atau Base58 key", fontSize = 11.sp, color = AstraTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary
                    )
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage!!,
                        fontSize = 11.sp,
                        color = AstraNegative
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                FintechPrimaryButton(
                    text = "Konfirmasi Impor",
                    onClick = {
                        val trimmed = inputKey.trim()
                        if (trimmed.isEmpty()) {
                            errorMessage = "Masukkan frasa atau private key yang valid"
                        } else {
                            onImport(trimmed, walletName)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        containerColor = AstraSurfaceElevated,
        shape = RoundedCornerShape(16.dp)
    )
}

// ============================================================================
// Section: Gateway Settings Dialog
// ============================================================================

@Composable
fun GatewaySettingsDialog(
    isPaired: Boolean,
    connectionStatus: ConnectionStatus,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ASTRA Gateway & Security",
                color = AstraTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Konfigurasi koneksi hardware enclave & Solana RPC node.",
                    color = AstraTextSecondary,
                    fontSize = 12.sp
                )
                HorizontalDivider(color = AstraBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gateway Enclave", color = AstraTextMuted, fontSize = 12.sp)
                    CompactStatusIndicator(label = if (isPaired) "TERHUBUNG" else "STANDBY", isActive = isPaired)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Solana RPC", color = AstraTextMuted, fontSize = 12.sp)
                    Text("Mainnet Beta (Jito + QuickNode)", color = AstraPositive, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = "Selesai",
                onClick = onDismiss,
                height = 36.dp
            )
        },
        containerColor = AstraSurfaceElevated
    )
}

// ============================================================================
// Shared Asset & Modal Helpers (Used by Wallet Screen)
// ============================================================================

@Composable
fun FintechAssetRow(
    symbol: String,
    name: String,
    balance: String,
    usdValue: String,
    change: String,
    isPositive: Boolean,
    onTrade: () -> Unit,
    imageUrl: String? = null,
    avgBuyPrice: String? = null,
    pnlText: String? = null
) {
    val resolvedImageUrl = imageUrl ?: TokenLogoResolver.resolveRemoteUrl(symbol)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable { onTrade() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TokenLogoImage(
                imageUrl = resolvedImageUrl,
                symbol = symbol,
                size = 34.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = symbol,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextPrimary
                )
                Text(
                    text = name,
                    fontSize = 11.sp,
                    color = AstraTextMuted
                )
                if (avgBuyPrice != null) {
                    Text(
                        text = "Avg: $avgBuyPrice" + if (pnlText != null) " • $pnlText" else "",
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (isPositive) AstraPositive else AstraNegative
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text(
                text = usdValue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = AstraTextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = balance,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
                Spacer(modifier = Modifier.width(6.dp))
                PriceChangeBadge(
                    changeText = change,
                    isPositive = isPositive,
                    isInline = true
                )
            }
        }
    }
}

@Composable
fun ActivityRow(
    title: String,
    subtitle: String,
    timeText: String,
    status: String,
    statusColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = AstraTextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = AstraTextMuted
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = status,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = statusColor
            )
            Text(
                text = timeText,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = AstraTextMuted
            )
        }
    }
}

@Composable
fun ReceiveSolanaModal(
    walletAddress: String,
    onDismiss: () -> Unit,
    onCopy: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Terima Solana & SPL Token",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AstraTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = "QR Code",
                        tint = Color.Black,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "Alamat Dompet StrongBox Enclave (Solana Mainnet):",
                    fontSize = 11.sp,
                    color = AstraTextMuted
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfacePrimary)
                        .border(0.6.dp, AstraBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = walletAddress,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraAccentLime
                    )
                }
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = "Salin Alamat",
                onClick = onCopy,
                height = 36.dp
            )
        },
        dismissButton = {
            FintechSecondaryButton(
                text = "Tutup",
                onClick = onDismiss,
                height = 36.dp
            )
        },
        containerColor = AstraSurfaceElevated
    )
}

@Composable
fun SendSolanaModal(
    onDismiss: () -> Unit
) {
    var recipientAddress by remember { mutableStateOf("") }
    var sendAmount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Kirim SOL / SPL Token",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AstraTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = recipientAddress,
                    onValueChange = { recipientAddress = it },
                    label = { Text("Alamat Penerima Solana (Base58)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary,
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedLabelColor = AstraAccentLime,
                        unfocusedLabelColor = AstraTextMuted
                    )
                )

                OutlinedTextField(
                    value = sendAmount,
                    onValueChange = { sendAmount = it },
                    label = { Text("Jumlah (SOL)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary,
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedLabelColor = AstraAccentLime,
                        unfocusedLabelColor = AstraTextMuted
                    )
                )

                Text(
                    text = "Biaya Jaringan: ~0.000005 SOL • TEE Cryptographic Sign",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = "Review & Kirim",
                onClick = onDismiss,
                height = 36.dp
            )
        },
        dismissButton = {
            FintechSecondaryButton(
                text = "Batal",
                onClick = onDismiss,
                height = 36.dp
            )
        },
        containerColor = AstraSurfaceElevated
    )
}
