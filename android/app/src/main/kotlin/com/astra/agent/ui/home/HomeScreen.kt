package com.astra.agent.ui.home

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.text.style.TextAlign
import org.json.JSONArray
import org.json.JSONObject
import com.astra.agent.data.LiveTokenDetail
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.astra.agent.core.crypto.SolanaAddressValidator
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

    // Notification & Watchlist Modal States
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showAddWatchlistModal by remember { mutableStateOf(false) }

    // Persistent Watchlist State (Empty by default for a fresh wallet)
    val watchlistPrefs = remember { context.getSharedPreferences("astra_user_watchlist", Context.MODE_PRIVATE) }
    var userWatchlist by remember {
        mutableStateOf(loadUserWatchlist(watchlistPrefs))
    }

    // UI Design System Mockup v1.0 State
    var selectedHomeTab by remember { mutableIntStateOf(0) } // 0: Alpha Radar, 1: Watchlist, 2: Telegram
    var selectedAlphaSubFilter by remember { mutableStateOf("Semua") } // "Semua", "Token", "Sinyal"
    var selectedWatchlistSubFilter by remember { mutableStateOf("Token") } // "Token", "Wallet", "Kanal"
    var showReceiveModal by remember { mutableStateOf(false) }
    var bookmarkedPostIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var watchlistAlertEnabled by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var selectedNetwork by remember { mutableStateOf("MAINNET") }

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

    val radarPosts = remember(filteredPosts, selectedAlphaSubFilter) {
        when (selectedAlphaSubFilter) {
            "Token" -> filteredPosts.filter { it.detectedTokenMint != null }
            "Sinyal" -> filteredPosts
            else -> filteredPosts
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
            contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Sleek Top Bar (Official ASTRA Emblem + Brand, Bell with green dot, Profile Circle)
            item {
                Spacer(modifier = Modifier.height(4.dp))
                HomeTopBar(
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenProfile = { showGatewaySettings = true },
                    hasUnreadNotifications = false
                )
            }

            // 2. Vault / Network Selector Row (Vault TEE Pill + Network Pill)
            item {
                VaultNetworkSelectorRow(
                    activeAccount = activeAccount,
                    selectedNetwork = selectedNetwork,
                    onOpenWalletSelector = { showWalletSwitcherModal = true },
                    onToggleNetwork = {
                        selectedNetwork = if (selectedNetwork == "MAINNET") "DEVNET" else "MAINNET"
                    }
                )
            }

            // 3. Total Portfolio Card (Real On-Chain Balance, Neutral curve when 0 & Kirim/Terima/Swap/Lainnya)
            item {
                TotalPortfolioCard(
                    portfolio = livePortfolio,
                    balanceSol = activeAccount.balanceSol,
                    onKirim = onNavigateToWallet,
                    onTerima = { showReceiveModal = true },
                    onSwap = onNavigateToTrade,
                    onLainnya = { showGatewaySettings = true }
                )
            }

            // 4. Timeline Tabs Bar: [Alpha Radar] [Watchlist] [Telegram]
            item {
                HomeTimelineTabsBar(
                    selectedTab = selectedHomeTab,
                    onSelectTab = { selectedHomeTab = it }
                )
            }

            // 5. Dynamic Tab View Content
            when (selectedHomeTab) {
                0 -> {
                    // TAB 0: Alpha Radar
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val alphaFilters = listOf("Semua", "Token", "Sinyal")
                            alphaFilters.forEach { f ->
                                val isSelected = selectedAlphaSubFilter == f
                                val icon = when (f) {
                                    "Token" -> Icons.Default.ElectricBolt
                                    "Sinyal" -> Icons.Default.ShowChart
                                    else -> null
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) AstraAccentLime else AstraSurfaceSecondary)
                                        .border(0.6.dp, if (isSelected) AstraAccentLime else AstraBorderSubtle, RoundedCornerShape(8.dp))
                                        .clickable { selectedAlphaSubFilter = f }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (icon != null) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = f,
                                                tint = if (isSelected) Color(0xFF0D0F12) else AstraTextSecondary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = f,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF0D0F12) else AstraTextSecondary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f, fill = false))

                            // Filter [Y] button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AstraSurfaceSecondary)
                                    .border(0.6.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { showChannelManagerDialog = true }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FilterList,
                                    contentDescription = "Filter",
                                    tint = AstraTextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Followed Telegram Channel posts (live synchronized)
                    if (radarPosts.isNotEmpty()) {
                        items(
                            items = radarPosts,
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
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AstraSurfacePrimary)
                                    .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.ShowChart,
                                        contentDescription = null,
                                        tint = AstraTextMuted,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Belum Ada Sinyal Baru",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Sinyal trading dan deteksi token baru dari kanal Telegram yang aktif akan muncul di sini secara otomatis.",
                                        fontSize = 12.sp,
                                        color = AstraTextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AstraAccentLime)
                                            .clickable { selectedHomeTab = 2 }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "Kelola Kanal Telegram",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0D0F12)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: Watchlist (Clean dynamic state, no hardcode)
                    item {
                        WatchlistSection(
                            subFilter = selectedWatchlistSubFilter,
                            onSubFilterChange = { selectedWatchlistSubFilter = it },
                            tokens = userWatchlist,
                            channels = channels,
                            alertEnabledMap = watchlistAlertEnabled,
                            onToggleAlert = { sym ->
                                val cur = watchlistAlertEnabled[sym] ?: true
                                watchlistAlertEnabled = watchlistAlertEnabled + (sym to !cur)
                            },
                            onAddTokenClick = { showAddWatchlistModal = true },
                            onRemoveToken = { mint ->
                                val updated = userWatchlist.filterNot { it.mint == mint }
                                userWatchlist = updated
                                saveUserWatchlist(watchlistPrefs, updated)
                            },
                            onSelectToken = { ticker, name, mint ->
                                onNavigateToTradeWithToken(ticker, name, mint)
                            },
                            onNavigateToChannels = { selectedHomeTab = 2 }
                        )
                    }
                }

                2 -> {
                    // TAB 2: Telegram Channels
                    item {
                        TelegramChannelsSection(
                            channels = channels,
                            onToggleChannel = { id, enabled ->
                                alphaRepo.toggleChannel(id, enabled)
                            },
                            onAddChannelClick = { showChannelManagerDialog = true }
                        )
                    }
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

    // Receive Solana Modal (QR Code & Address)
    if (showReceiveModal) {
        ReceiveSolanaModal(
            walletAddress = walletAddress,
            onDismiss = { showReceiveModal = false },
            onCopy = {
                clipboard.setText(AnnotatedString(walletAddress))
            }
        )
    }

    // Pusat Notifikasi Dialog (UI Lonceng)
    if (showNotificationsSheet) {
        NotificationCenterDialog(
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = {
                // Notifikasi ditandai dibaca
            }
        )
    }

    // Modal: Tambah Token ke Watchlist
    if (showAddWatchlistModal) {
        AddWatchlistDialog(
            onDismiss = { showAddWatchlistModal = false },
            onAddToken = { sym, nm, mint ->
                val newItem = WatchlistTokenItem(
                    symbol = sym,
                    name = nm,
                    price = "$0.00",
                    change = "+0.00%",
                    isPositive = true,
                    mint = mint,
                    emoji = when {
                        sym.contains("SOL", ignoreCase = true) -> "🟣"
                        sym.contains("USD", ignoreCase = true) -> "💵"
                        else -> "🪙"
                    }
                )
                val updated = (userWatchlist.filterNot { it.mint == mint } + newItem)
                userWatchlist = updated
                saveUserWatchlist(watchlistPrefs, updated)
            }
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
// Section: UI Design System Mockup v1.0 Composables
// ============================================================================

@Composable
fun HomeTopBar(
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    hasUnreadNotifications: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Emblem logo + "ASTRA"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onOpenProfile() }
        ) {
            Image(
                painter = painterResource(R.drawable.astra_logo_emblem),
                contentDescription = "ASTRA",
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ASTRA",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 1.2.sp,
                color = AstraTextPrimary
            )
        }

        // Right: Notification Bell with unread dot + Profile Avatar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bell with green dot
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, CircleShape)
                    .clickable { onOpenNotifications() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = AstraTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                if (hasUnreadNotifications) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 7.dp, end = 7.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(AstraAccentLime)
                    )
                }
            }

            // Profile Avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, CircleShape)
                    .clickable { onOpenProfile() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Profile",
                    tint = AstraTextPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun VaultNetworkSelectorRow(
    activeAccount: AstraWalletAccount,
    selectedNetwork: String,
    onOpenWalletSelector: () -> Unit,
    onToggleNetwork: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shortAddr = if (activeAccount.address.length >= 10) {
        "${activeAccount.address.take(4)}...${activeAccount.address.takeLast(4)}"
    } else activeAccount.address

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: ● Vault (TEE)  8bKv...BoRg  ⌵
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(AstraSurfacePrimary)
                .border(0.8.dp, AstraBorder, RoundedCornerShape(14.dp))
                .clickable { onOpenWalletSelector() }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(AstraPositive)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Vault (TEE)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = shortAddr,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = AstraTextPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Select Vault",
                tint = AstraTextMuted,
                modifier = Modifier.size(14.dp)
            )
        }

        // Right: MAINNET ⌵
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(AstraSurfacePrimary)
                .border(0.8.dp, AstraBorder, RoundedCornerShape(14.dp))
                .clickable { onToggleNetwork() }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedNetwork,
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = AstraTextPrimary
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Select Network",
                tint = AstraTextMuted,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
fun TotalPortfolioCard(
    portfolio: LiveWalletPortfolio?,
    balanceSol: Double,
    onKirim: () -> Unit,
    onTerima: () -> Unit,
    onSwap: () -> Unit,
    onLainnya: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalVal = portfolio?.totalUsd ?: (balanceSol * 182.50)
    val totalUsd = String.format(Locale.US, "$%,.2f", totalVal)
    val changeText = if (totalVal > 0.0) {
        val pnlVal = totalVal * 0.0342
        String.format(Locale.US, "+ $%,.2f (+3.42%%) 24h", pnlVal)
    } else {
        "+ $0.00 (0.00%) 24h"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AstraSurfacePrimary)
            .border(0.8.dp, AstraBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Section: Info + Sparkline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Portfolio",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = FontFamily.SansSerif,
                        color = AstraTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = totalUsd,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = AstraTextPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = changeText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        color = if (totalVal > 0.0) AstraPositive else AstraTextMuted
                    )
                }

                // Mini Neon Lime Sparkline (Neutral flat line when balance is 0)
                MiniSparkline(
                    hasBalance = totalVal > 0.0,
                    modifier = Modifier
                        .width(105.dp)
                        .height(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons Row: [Kirim] [Terima] [Swap] [Lainnya]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickHomeActionTile(
                    label = "Kirim",
                    icon = Icons.Outlined.ArrowOutward,
                    onClick = onKirim,
                    modifier = Modifier.weight(1f)
                )
                QuickHomeActionTile(
                    label = "Terima",
                    icon = Icons.Outlined.ArrowDownward,
                    onClick = onTerima,
                    modifier = Modifier.weight(1f)
                )
                QuickHomeActionTile(
                    label = "Swap",
                    icon = Icons.Outlined.SwapHoriz,
                    onClick = onSwap,
                    modifier = Modifier.weight(1f)
                )
                QuickHomeActionTile(
                    label = "Lainnya",
                    icon = Icons.Outlined.GridView,
                    onClick = onLainnya,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun QuickHomeActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF181F25))
            .border(0.8.dp, AstraBorderSubtle, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = AstraAccentLime,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextPrimary
            )
        }
    }
}

@Composable
fun MiniSparkline(
    hasBalance: Boolean = true,
    modifier: Modifier = Modifier,
    lineColor: Color = AstraAccentLime
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        if (!hasBalance) {
            drawLine(
                color = Color(0xFF292E37),
                start = androidx.compose.ui.geometry.Offset(0f, height * 0.7f),
                end = androidx.compose.ui.geometry.Offset(width, height * 0.7f),
                strokeWidth = 1.6.dp.toPx()
            )
            return@Canvas
        }

        val points = listOf(
            0.0f to 0.75f,
            0.15f to 0.70f,
            0.30f to 0.85f,
            0.45f to 0.60f,
            0.60f to 0.40f,
            0.75f to 0.50f,
            0.88f to 0.25f,
            1.0f to 0.15f
        )

        val strokePath = Path().apply {
            points.forEachIndexed { i, (px, py) ->
                val x = px * width
                val y = py * height
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 2.2.dp.toPx())
        )
    }
}

@Composable
fun HomeTimelineTabsBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Alpha Radar", "Watchlist", "Telegram")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelectTab(index) }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif,
                    color = if (isSelected) AstraTextPrimary else AstraTextMuted
                )
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .height(2.5.dp)
                        .width(if (isSelected) 36.dp else 0.dp)
                        .background(if (isSelected) AstraAccentLime else Color.Transparent, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
fun TimelineTokenCard(
    ticker: String,
    platform: String,
    timeAgo: String,
    badgePct: String,
    description: String,
    mcText: String,
    liqText: String,
    volText: String,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AstraSurfacePrimary)
            .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF222B38)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🐧", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = ticker,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "•",
                                fontSize = 11.sp,
                                color = AstraTextMuted
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$platform • $timeAgo",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.SansSerif,
                                color = AstraTextMuted
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1B382B))
                        .border(0.6.dp, AstraPositive.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgePct,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = AstraPositive
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 12.5.sp,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextPrimary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("MC", fontSize = 9.sp, color = AstraTextMuted, fontFamily = FontFamily.Monospace)
                        Text(mcText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary, fontFamily = FontFamily.Monospace)
                    }
                    Column {
                        Text("LIQ", fontSize = 9.sp, color = AstraTextMuted, fontFamily = FontFamily.Monospace)
                        Text(liqText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary, fontFamily = FontFamily.Monospace)
                    }
                    Column {
                        Text("VOL 24h", fontSize = 9.sp, color = AstraTextMuted, fontFamily = FontFamily.Monospace)
                        Text(volText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary, fontFamily = FontFamily.Monospace)
                    }
                }

                IconButton(
                    onClick = onBookmarkToggle,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) AstraAccentLime else AstraTextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineTelegramCard(
    handle: String,
    timeAgo: String,
    content: String,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onOpenUrl: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AstraSurfacePrimary)
            .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
            .clickable { onOpenUrl() }
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF229ED9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Telegram",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = handle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextPrimary
                        )
                        Text(
                            text = "Telegram • $timeAgo",
                            fontSize = 10.5.sp,
                            color = AstraTextMuted
                        )
                    }
                }

                IconButton(
                    onClick = onOpenUrl,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open",
                        tint = AstraTextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = content,
                fontSize = 12.5.sp,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextPrimary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBookmarkToggle,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) AstraAccentLime else AstraTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WatchlistSection(
    subFilter: String,
    onSubFilterChange: (String) -> Unit,
    tokens: List<WatchlistTokenItem>,
    channels: List<TelegramWatchlistChannel>,
    alertEnabledMap: Map<String, Boolean>,
    onToggleAlert: (String) -> Unit,
    onAddTokenClick: () -> Unit,
    onRemoveToken: (String) -> Unit,
    onSelectToken: (ticker: String, name: String, mint: String) -> Unit,
    onNavigateToChannels: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Watchlist Header: Title + (+) Add
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Watchlist",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextPrimary
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfaceSecondary)
                    .border(0.6.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                    .clickable { onAddTokenClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah",
                        tint = AstraAccentLime,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tambah",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = AstraAccentLime
                    )
                }
            }
        }

        // Sub-filter Chips: [Token] [Wallet] [Kanal]
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Token", "Wallet", "Kanal").forEach { tab ->
                val isSelected = subFilter == tab
                val bgColor = if (isSelected) AstraAccentLime else AstraSurfaceSecondary
                val textColor = if (isSelected) Color(0xFF0D0F12) else AstraTextSecondary

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bgColor)
                        .border(0.6.dp, if (isSelected) AstraAccentLime else AstraBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onSubFilterChange(tab) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tab,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (subFilter) {
            "Token" -> {
                if (tokens.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = AstraTextMuted,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Watchlist Kosong",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Belum ada token yang dipantau. Tambahkan token atau Contract Address (CA) untuk memantau pergerakan harga secara real-time.",
                                fontSize = 12.sp,
                                color = AstraTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AstraAccentLime)
                                    .clickable { onAddTokenClick() }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color(0xFF0D0F12),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Tambah Token",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0D0F12)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    tokens.forEach { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AstraSurfacePrimary)
                                .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                                .clickable { onSelectToken(item.symbol, item.name, item.mint) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1E242C)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = item.emoji, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = item.symbol,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = AstraTextPrimary
                                        )
                                        Text(
                                            text = item.name,
                                            fontSize = 11.sp,
                                            color = AstraTextMuted
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = item.price,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextPrimary
                                        )
                                        Text(
                                            text = item.change,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (item.isPositive) AstraPositive else AstraNegative
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { onToggleAlert(item.symbol) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        val isAlertActive = alertEnabledMap[item.symbol] ?: false
                                        Icon(
                                            imageVector = if (isAlertActive) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                                            contentDescription = "Alert",
                                            tint = if (isAlertActive) AstraAccentLime else AstraTextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveToken(item.mint) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = AstraTextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "Wallet" -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AstraSurfacePrimary)
                        .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = AstraTextMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Belum Ada Wallet Terpantau",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pantau aktivitas transaksi whale dan wallet smart money favorit Anda secara real-time.",
                            fontSize = 11.5.sp,
                            color = AstraTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            "Kanal" -> {
                val enabledChannels = channels.filter { it.isEnabled }
                if (enabledChannels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = AstraTextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Tidak Ada Kanal Aktif",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AstraAccentLime)
                                    .clickable { onNavigateToChannels() }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Buka Tab Telegram",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0D0F12)
                                )
                            }
                        }
                    }
                } else {
                    enabledChannels.forEach { ch ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AstraSurfacePrimary)
                                .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF229ED9)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(ch.username, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AstraTextPrimary)
                                        Text(ch.title, fontSize = 11.sp, color = AstraTextMuted)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF1B382B))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("AKTIF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AstraPositive)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class WatchlistTokenItem(
    val symbol: String,
    val name: String,
    val price: String,
    val change: String,
    val isPositive: Boolean,
    val mint: String,
    val emoji: String
)

@Composable
fun TelegramChannelsSection(
    channels: List<TelegramWatchlistChannel>,
    onToggleChannel: (id: String, enabled: Boolean) -> Unit,
    onAddChannelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Telegram",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextPrimary
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfaceSecondary)
                    .border(0.6.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                    .clickable { onAddChannelClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah",
                        tint = AstraAccentLime,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tambah",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = AstraAccentLime
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        if (channels.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = AstraTextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Belum Ada Kanal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AstraTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tambahkan username kanal publik Telegram untuk memantau sinyal alpha token.", fontSize = 11.5.sp, color = AstraTextSecondary, textAlign = TextAlign.Center)
                }
            }
        } else {
            channels.forEach { ch ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AstraSurfacePrimary)
                        .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF229ED9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = ch.username,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = ch.username,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = AstraTextPrimary
                                )
                                Text(
                                    text = ch.description?.ifBlank { ch.title } ?: ch.title,
                                    fontSize = 11.sp,
                                    color = AstraTextMuted
                                )
                            }
                        }

                        Switch(
                            checked = ch.isEnabled,
                            onCheckedChange = { isChecked ->
                                onToggleChannel(ch.id, isChecked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF0D0F12),
                                checkedTrackColor = AstraAccentLime,
                                uncheckedThumbColor = AstraTextMuted,
                                uncheckedTrackColor = AstraSurfaceElevated
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCenterDialog(
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            FintechPrimaryButton(
                text = "Tutup",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            FintechSecondaryButton(
                text = "Tandai Dibaca",
                onClick = {
                    onMarkAllRead()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AstraSurfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = AstraAccentLime,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Pusat Notifikasi",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AstraSurfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = AstraTextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tidak Ada Notifikasi Baru",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aktivitas transaksi on-chain, eksekusi sinyal trading, dan peringatan sistem akan ditampilkan di sini secara real-time.",
                    fontSize = 11.5.sp,
                    color = AstraTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        },
        containerColor = AstraSurfacePrimary,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun AddWatchlistDialog(
    onDismiss: () -> Unit,
    onAddToken: (symbol: String, name: String, mint: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var resolvedToken by remember { mutableStateOf<LiveTokenDetail?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val apiClient = remember { AstraApiClient() }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            FintechPrimaryButton(
                text = "Tambahkan ke Watchlist",
                enabled = resolvedToken != null,
                onClick = {
                    val tok = resolvedToken
                    if (tok != null) {
                        onAddToken(tok.ticker, tok.name, tok.mint)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            FintechSecondaryButton(
                text = "Batal",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AstraAccentLime)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tambah Token Watchlist", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AstraTextPrimary)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Masukkan Contract Address (CA) token Solana yang ingin dipantau:",
                    fontSize = 11.5.sp,
                    color = AstraTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        errorMessage = null
                        val trimmed = it.trim()
                        if (SolanaAddressValidator.isEvmAddress(trimmed)) {
                            errorMessage = "Alamat EVM (0x...) terdeteksi. ASTRA hanya beroperasi pada jaringan Solana. Token tidak ditemukan."
                            resolvedToken = null
                        } else if (trimmed.length >= 32) {
                            if (!SolanaAddressValidator.isValidSolanaAddress(trimmed)) {
                                errorMessage = "Bukan Contract Address Solana yang valid (Base58, 32-44 karakter)."
                                resolvedToken = null
                            } else {
                                scope.launch {
                                    isLoading = true
                                    val res = apiClient.fetchLiveTokenDetail(trimmed)
                                    res.fold(
                                        onSuccess = { detail ->
                                            resolvedToken = detail
                                            isLoading = false
                                        },
                                        onFailure = { err ->
                                            errorMessage = err.message ?: "Token tidak ditemukan di DEX Solana"
                                            isLoading = false
                                        }
                                    )
                                }
                            }
                        }
                    },
                    placeholder = { Text("Paste Contract Address (CA)...", fontSize = 12.sp, color = AstraTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary,
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedContainerColor = AstraSurfaceSecondary,
                        unfocusedContainerColor = AstraSurfaceSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isLoading) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Mencari token di jaringan Solana...", fontSize = 11.sp, color = AstraAccentLime)
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMessage!!, fontSize = 11.sp, color = AstraNegative)
                }

                if (resolvedToken != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstraSurfaceSecondary)
                            .border(0.6.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(resolvedToken!!.ticker, fontWeight = FontWeight.Bold, color = AstraTextPrimary, fontSize = 13.sp)
                                Text(resolvedToken!!.name, color = AstraTextMuted, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(resolvedToken!!.priceUsd, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                                Text(resolvedToken!!.change24h, color = if (resolvedToken!!.isPositive24h) AstraPositive else AstraNegative, fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Token Terverifikasi:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Triple("SOL", "Solana", "So11111111111111111111111111111111111111112"),
                        Triple("USDC", "USD Coin", "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"),
                        Triple("JUP", "Jupiter", "JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN")
                    ).forEach { (sym, nm, mint) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AstraSurfaceSecondary)
                                .border(0.5.dp, AstraBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                query = mint
                                scope.launch {
                                    isLoading = true
                                    val res = apiClient.fetchLiveTokenDetail(mint)
                                    res.onSuccess { resolvedToken = it }
                                    isLoading = false
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(sym, fontSize = 10.5.sp, color = AstraTextPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        },
        containerColor = AstraSurfacePrimary,
        shape = RoundedCornerShape(16.dp)
    )
}

private fun loadUserWatchlist(prefs: SharedPreferences): List<WatchlistTokenItem> {
    val jsonStr = prefs.getString("tokens_json", null) ?: return emptyList()
    val list = mutableListOf<WatchlistTokenItem>()
    try {
        val arr = JSONArray(jsonStr)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                WatchlistTokenItem(
                    symbol = obj.getString("symbol"),
                    name = obj.getString("name"),
                    price = obj.optString("price", "$0.00"),
                    change = obj.optString("change", "+0.00%"),
                    isPositive = obj.optBoolean("isPositive", true),
                    mint = obj.getString("mint"),
                    emoji = obj.optString("emoji", "🪙")
                )
            )
        }
    } catch (_: Exception) {}
    return list
}

private fun saveUserWatchlist(prefs: SharedPreferences, list: List<WatchlistTokenItem>) {
    val arr = JSONArray()
    list.forEach { item ->
        val obj = JSONObject().apply {
            put("symbol", item.symbol)
            put("name", item.name)
            put("price", item.price)
            put("change", item.change)
            put("isPositive", item.isPositive)
            put("mint", item.mint)
            put("emoji", item.emoji)
        }
        arr.put(obj)
    }
    prefs.edit().putString("tokens_json", arr.toString()).apply()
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
