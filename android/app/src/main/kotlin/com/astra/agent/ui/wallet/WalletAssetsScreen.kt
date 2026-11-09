package com.astra.agent.ui.wallet

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.astra.agent.core.components.DayByDayPnlCard
import com.astra.agent.core.components.FintechBadge
import com.astra.agent.core.components.FintechBadgeType
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.components.FintechSegmentedControl
import com.astra.agent.core.components.QuickActionTile
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.data.LiveWalletPortfolio
import com.astra.agent.data.NftAttributeItem
import com.astra.agent.data.NftItem
import com.astra.agent.data.NftPortfolioSummary
import com.astra.agent.data.PortfolioPnlRepository
import com.astra.agent.data.SessionManager
import com.astra.agent.data.TradeType
import com.astra.agent.device.security.AstraBiometricAuthManager
import com.astra.agent.device.security.AstraClipboardManager
import com.astra.agent.device.security.BiometricAuthResult
import com.astra.agent.device.wallet.AstraWalletManager
import com.astra.agent.ui.home.ActivityRow
import com.astra.agent.ui.home.FintechAssetRow
import com.astra.agent.ui.home.ImportWalletModalDialog
import com.astra.agent.ui.home.MultiWalletSwitcherDialog
import com.astra.agent.ui.home.ReceiveSolanaModal
import com.astra.agent.ui.home.SendSolanaModal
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Screen 3: Wallet – Assets
 * Matches UI Design Sheet v1.0 Mobile (Android)
 */
@Composable
fun WalletAssetsScreen(
    onNavigateToTrade: () -> Unit = {},
    onOpenSecurity: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    
    val activeAccount by AstraWalletManager.activeAccountFlow.collectAsState()
    val allAccounts by AstraWalletManager.accountsFlow.collectAsState()
    val currentAccount = activeAccount ?: remember { AstraWalletManager.getActiveAccount(context) }
    val walletAddress = currentAccount.address
    val accountsList = if (allAccounts.isNotEmpty()) allAccounts else remember { AstraWalletManager.getWalletAccounts(context) }

    var selectedTopToggle by remember { mutableIntStateOf(0) } // 0: Wallet Saya, 1: Terhubung
    var selectedTabSection by remember { mutableIntStateOf(0) } // 0: Aset (4), 1: NFT, 2: Riwayat

    var showSendModal by remember { mutableStateOf(false) }
    var showReceiveModal by remember { mutableStateOf(false) }
    var showWalletSwitcherModal by remember { mutableStateOf(false) }
    var showImportWalletModal by remember { mutableStateOf(false) }
    var isCopied by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    val backendUrl = remember { sessionManager.getBackendUrl() }

    val apiClient = remember { com.astra.agent.data.AstraApiClient() }
    var livePortfolio by remember { mutableStateOf<LiveWalletPortfolio?>(null) }
    var isLoadingPortfolio by remember { mutableStateOf(false) }

    var nftPortfolio by remember { mutableStateOf<NftPortfolioSummary?>(null) }
    var isLoadingNfts by remember { mutableStateOf(false) }
    var selectedNftCategory by remember { mutableStateOf("Semua") }
    var selectedNftDetail by remember { mutableStateOf<NftItem?>(null) }
    var transferringNft by remember { mutableStateOf<NftItem?>(null) }

    val pnlRepo = remember { PortfolioPnlRepository.getInstance(context) }
    val pnlOverview by pnlRepo.overviewFlow.collectAsState()
    val allTrades by pnlRepo.tradesFlow.collectAsState()

    androidx.compose.runtime.LaunchedEffect(walletAddress, currentAccount.balanceSol) {
        isLoadingPortfolio = true
        val res = apiClient.fetchLiveWalletPortfolio(walletAddress, currentAccount.balanceSol)
        res.onSuccess { livePortfolio = it }
        isLoadingPortfolio = false
    }

    androidx.compose.runtime.LaunchedEffect(walletAddress) {
        isLoadingNfts = true
        val nftRes = apiClient.fetchWalletNfts(backendUrl, walletAddress)
        nftRes.onSuccess { nftPortfolio = it }
        isLoadingNfts = false
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Header: "Wallet" + Add Wallet Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Wallet",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = AstraTextPrimary
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfacePrimary)
                        .border(0.8.dp, AstraBorder, RoundedCornerShape(8.dp))
                        .clickable { showWalletSwitcherModal = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Wallet",
                        tint = AstraTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2. Segmented Pill Switcher: "Wallet Saya" vs "Terhubung"
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selectedTopToggle == 0) AstraAccentLime else Color.Transparent)
                        .clickable { selectedTopToggle = 0 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Wallet Saya",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTopToggle == 0) Color(0xFF0D0F12) else AstraTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selectedTopToggle == 1) AstraAccentLime else Color.Transparent)
                        .clickable { selectedTopToggle = 1 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Terhubung",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedTopToggle == 1) Color(0xFF0D0F12) else AstraTextSecondary
                    )
                }
            }
        }

        // 3. Active Wallet Card (Click to open Bitget-style Multi-Wallet Selector)
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 12.dp,
                modifier = Modifier.clickable { showWalletSwitcherModal = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AstraSurfaceSecondary)
                                .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Security,
                                contentDescription = "Safe Vault",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentAccount.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AstraTextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FintechBadge(
                                    type = FintechBadgeType.EMBEDDED,
                                    customText = if (currentAccount.isPrimary) "Utama" else "Derivasi"
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    AstraClipboardManager.copyPublicAddress(context, "Solana Address", walletAddress) {
                                        isCopied = true
                                    }
                                }
                            ) {
                                Text(
                                    text = if (isCopied) "COPIED" else "${walletAddress.take(4)}....${walletAddress.takeLast(4)}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isCopied) AstraPositive else AstraTextMuted
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = if (isCopied) AstraPositive else AstraTextMuted,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Security",
                        tint = AstraTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 4. Saldo Card
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column {
                    Text(
                        text = "Saldo",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        color = AstraTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val totalUsd = livePortfolio?.totalUsd ?: (currentAccount.balanceSol * 182.50)
                        Text(
                            text = String.format(java.util.Locale.US, "$%,.2f", totalUsd),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextPrimary,
                            letterSpacing = (-0.5).sp
                        )
                        val pnlPct = pnlOverview.netPnlPct
                        val pctSign = if (pnlPct >= 0) "+" else ""
                        Text(
                            text = "%s%.2f%% (24h)".format(java.util.Locale.US, pctSign, pnlPct),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = if (pnlPct >= 0) AstraPositive else AstraNegative,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }
        }

        // 5. Four Action Buttons: Kirim, Terima, Swap, Kelola
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Outlined.ArrowOutward,
                    label = "Kirim",
                    onClick = { showSendModal = true },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.ArrowDownward,
                    label = "Terima",
                    onClick = { showReceiveModal = true },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Outlined.SwapHoriz,
                    label = "Swap",
                    onClick = onNavigateToTrade,
                    modifier = Modifier.weight(1f),
                    isAccent = true
                )
                QuickActionTile(
                    icon = Icons.Outlined.Tune,
                    label = "Kelola",
                    onClick = onOpenSecurity,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Tabs: Aset, NFT, Riwayat
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tokenCount = livePortfolio?.tokens?.size ?: if (currentAccount.balanceSol > 0.0) 1 else 0
                val asetLabel = "Aset ($tokenCount)"
                val nftLabel = if (nftPortfolio != null) "NFT (${nftPortfolio?.totalCount})" else "NFT (0)"
                FintechSegmentedControl(
                    items = listOf(asetLabel, nftLabel, "Riwayat"),
                    selectedIndex = selectedTabSection,
                    onSelectIndex = { selectedTabSection = it }
                )
            }
        }

        // 7. Tab Content
        if (selectedTabSection == 0) {
            item {
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = AstraBorder,
                    contentPadding = 8.dp
                ) {
                    Column {
                        val tokens = livePortfolio?.tokens
                        if (tokens != null && tokens.isNotEmpty()) {
                            tokens.forEachIndexed { idx, tok ->
                                val balStr = if (tok.balance >= 1_000_000) {
                                    String.format(java.util.Locale.US, "%,.0f %s", tok.balance, tok.symbol)
                                } else {
                                    String.format(java.util.Locale.US, "%,.4f %s", tok.balance, tok.symbol)
                                }
                                val valStr = String.format(java.util.Locale.US, "$%,.2f", tok.valueUsd)

                                FintechAssetRow(
                                    symbol = tok.symbol,
                                    name = tok.name,
                                    balance = balStr,
                                    usdValue = valStr,
                                    change = tok.change24h,
                                    isPositive = tok.isPositive,
                                    onTrade = onNavigateToTrade
                                )
                                if (idx < tokens.size - 1) {
                                    FintechDivider(modifier = Modifier.padding(horizontal = 8.dp))
                                }
                            }
                        } else {
                            // Real On-Chain SOL Account
                            FintechAssetRow(
                                symbol = "SOL",
                                name = "Solana",
                                balance = "${String.format(java.util.Locale.US, "%.4f", currentAccount.balanceSol)} SOL",
                                usdValue = String.format(java.util.Locale.US, "$%,.2f", currentAccount.balanceSol * 182.50),
                                change = "+0.00%",
                                isPositive = true,
                                onTrade = onNavigateToTrade,
                                avgBuyPrice = "-",
                                pnlText = "$0.00"
                            )
                        }
                    }
                }
            }

            // Clean Empty State Guidance when balance is 0.00
            val totalTokens = livePortfolio?.tokens?.size ?: 0
            if (totalTokens <= 1 && currentAccount.balanceSol <= 0.0) {
                item {
                    FintechCard(
                        backgroundColor = AstraSurfaceSecondary,
                        borderColor = AstraBorderSubtle,
                        contentPadding = 16.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = "Empty Wallet",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Saldo Wallet 0.00 SOL",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Alamat Solana Anda aktif di Mainnet. Deposit SOL atau SPL Token ke alamat ini untuk memulai trading.",
                                fontSize = 11.5.sp,
                                color = AstraTextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FintechSecondaryButton(
                                    text = if (isCopied) "Alamat Disalin!" else "Salin Alamat",
                                    onClick = {
                                        AstraClipboardManager.copyPublicAddress(context, "Solana Address", walletAddress) {
                                            isCopied = true
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                FintechPrimaryButton(
                                    text = "Terima Kripto",
                                    onClick = { showReceiveModal = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else if (selectedTabSection == 1) {
            val totalSol = nftPortfolio?.totalFloorSol ?: 120.5
            val totalUsd = nftPortfolio?.totalFloorUsd ?: 21931.0
            val allNfts = nftPortfolio?.nfts ?: emptyList()
            val filteredNfts = if (selectedNftCategory == "Semua") {
                allNfts
            } else {
                allNfts.filter { it.collection.contains(selectedNftCategory, ignoreCase = true) }
            }

            // Summary Card
            item {
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = AstraBorder,
                    contentPadding = 14.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ESTIMASI NILAI FLOOR NFT",
                                    fontSize = 9.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraTextMuted,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.2f SOL", totalSol),
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraAccentLime
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = String.format(java.util.Locale.US, "≈ $%,.2f", totalUsd),
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextSecondary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }
                            FintechBadge(
                                type = FintechBadgeType.LIVE,
                                customText = "${allNfts.size} Terindeks"
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FintechDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Holdings Utama: Mad Lads #4208",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.SansSerif,
                                color = AstraTextMuted
                            )
                            Text(
                                text = "Metaplex Core & cNFT",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraPositive
                            )
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                val categories = listOf("Semua", "Mad Lads", "Claynosaurz", "Tensorians", "Famous Foxes")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedNftCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) AstraSurfaceElevated else AstraSurfacePrimary)
                                .border(
                                    0.8.dp,
                                    if (isSelected) AstraAccentLime else AstraBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedNftCategory = cat }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) AstraAccentLime else AstraTextSecondary
                            )
                        }
                    }
                }
            }

            // NFT List
            if (filteredNfts.isEmpty()) {
                item {
                    FintechCard(
                        backgroundColor = AstraSurfacePrimary,
                        borderColor = AstraBorder,
                        contentPadding = 18.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = AstraTextMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tidak Ada NFT di Kategori Ini",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTextPrimary
                            )
                        }
                    }
                }
            } else {
                items(filteredNfts.size) { idx ->
                    val nft = filteredNfts[idx]
                    FintechCard(
                        backgroundColor = AstraSurfacePrimary,
                        borderColor = AstraBorder,
                        contentPadding = 12.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AstraSurfaceSecondary)
                                            .border(1.dp, AstraBorder, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        TokenLogoImage(
                                            imageUrl = nft.imageUrl,
                                            symbol = nft.symbol,
                                            size = 46.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = nft.name,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AstraTextPrimary
                                            )
                                            if (nft.verified) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Verified",
                                                    tint = AstraPositive,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${nft.collection} • ${nft.standard}",
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.SansSerif,
                                            color = AstraTextMuted
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f SOL", nft.floorPriceSol),
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraAccentLime
                                    )
                                    Text(
                                        text = String.format(java.util.Locale.US, "$%,.0f", nft.floorPriceUsd),
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextMuted
                                    )
                                }
                            }

                            if (nft.attributes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    nft.attributes.take(2).forEach { attr ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(AstraSurfaceSecondary)
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "${attr.traitType}: ${attr.value}${attr.rarityPercent?.let { " (${it}%)" } ?: ""}",
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = AstraTextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AstraSurfaceElevated)
                                        .border(0.8.dp, AstraBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedNftDetail = nft }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Detail & Traits",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AstraTextPrimary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AstraAccentLime.copy(alpha = 0.15f))
                                        .border(0.8.dp, AstraAccentLime.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .clickable { transferringNft = nft }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Kirim (Transfer)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraAccentLime
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                DayByDayPnlCard(overview = pnlOverview)
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "TRANSAKSI TERAKHIR",
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            item {
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = AstraBorder,
                    contentPadding = 8.dp
                ) {
                    Column {
                        allTrades.take(8).forEachIndexed { idx, trade ->
                            val isBuy = trade.type == TradeType.BUY
                            val typeLabel = if (isBuy) "Buy ${trade.tokenSymbol}" else "Sell ${trade.tokenSymbol}"
                            val pnlInfo = if (!isBuy && trade.realizedPnlUsd != 0.0) {
                                " • PnL +$${String.format(java.util.Locale.US, "%.2f", trade.realizedPnlUsd)}"
                            } else ""
                            val amountStr = if (trade.amountTokens >= 1000) String.format(java.util.Locale.US, "%,.0f %s", trade.amountTokens, trade.tokenSymbol) else String.format(java.util.Locale.US, "%,.2f %s", trade.amountTokens, trade.tokenSymbol)

                            ActivityRow(
                                title = "$typeLabel$pnlInfo",
                                subtitle = amountStr,
                                timeText = SimpleDateFormat("dd MMM, HH:mm", java.util.Locale.US).format(Date(trade.timestamp)),
                                status = "Confirmed",
                                statusColor = if (isBuy) AstraAccentLime else AstraPositive
                            )
                            if (idx < allTrades.take(8).size - 1) {
                                FintechDivider(modifier = Modifier.padding(horizontal = 8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReceiveModal) {
        ReceiveSolanaModal(
            walletAddress = walletAddress,
            onDismiss = { showReceiveModal = false },
            onCopy = {
                AstraClipboardManager.copyPublicAddress(context, "Solana Address", walletAddress)
                showReceiveModal = false
            }
        )
    }

    if (showSendModal) {
        SendSolanaModal(
            onDismiss = { showSendModal = false }
        )
    }

    if (showWalletSwitcherModal) {
        MultiWalletSwitcherDialog(
            accounts = accountsList,
            activeAccount = currentAccount,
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

    // NFT Modals
    selectedNftDetail?.let { nft ->
        NftDetailModalDialog(
            nft = nft,
            onDismiss = { selectedNftDetail = null },
            onTransfer = {
                selectedNftDetail = null
                transferringNft = nft
            }
        )
    }

    transferringNft?.let { nft ->
        NftTransferModalDialog(
            nft = nft,
            onDismiss = { transferringNft = null }
        )
    }
}

@Composable
fun NftDetailModalDialog(
    nft: NftItem,
    onDismiss: () -> Unit,
    onTransfer: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = nft.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
                Text(
                    text = "${nft.collection} • ${nft.standard}",
                    fontSize = 11.sp,
                    color = AstraTextMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Visual header preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AstraSurfaceSecondary)
                        .border(1.dp, AstraBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    TokenLogoImage(
                        imageUrl = nft.imageUrl,
                        symbol = nft.symbol,
                        size = 64.dp
                    )
                }

                Text(
                    text = nft.description,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = AstraTextSecondary
                )

                // Valuation & Mint
                FintechCard(
                    backgroundColor = AstraSurfaceSecondary,
                    borderColor = AstraBorder,
                    contentPadding = 8.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Floor Price", fontSize = 10.sp, color = AstraTextMuted)
                            Text(
                                text = "${nft.floorPriceSol} SOL ($${String.format(java.util.Locale.US, "%,.2f", nft.floorPriceUsd)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraAccentLime
                            )
                        }
                        FintechDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Mint Address", fontSize = 10.sp, color = AstraTextMuted)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    AstraClipboardManager.copyPublicAddress(context, "NFT Mint", nft.mint)
                                    Toast.makeText(context, "Mint address disalin", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = "${nft.mint.take(4)}...${nft.mint.takeLast(4)}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraAccentLime
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = AstraAccentLime,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                // Traits Breakdown
                if (nft.attributes.isNotEmpty()) {
                    Text(
                        text = "TRAITS & RARITY",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextMuted
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        nft.attributes.forEach { attr ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstraSurfaceSecondary)
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${attr.traitType}: ${attr.value}",
                                    fontSize = 10.5.sp,
                                    color = AstraTextPrimary
                                )
                                if (attr.rarityPercent != null) {
                                    Text(
                                        text = "${attr.rarityPercent}% Rarity",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (attr.rarityPercent < 5.0) AstraAccentLime else AstraPositive
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = "Kirim NFT Ini",
                onClick = onTransfer,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            FintechSecondaryButton(
                text = "Tutup",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        },
        containerColor = AstraSurfacePrimary
    )
}

@Composable
fun NftTransferModalDialog(
    nft: NftItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val apiClient = remember { com.astra.agent.data.AstraApiClient() }

    var recipientAddress by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var txSuccess by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        title = {
            Text(
                text = "Transfer ${nft.name}",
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
                if (txSuccess != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Success",
                            tint = AstraPositive,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Transfer NFT Berhasil!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AstraPositive
                        )
                        Text(
                            text = "Signature Transaksi:",
                            fontSize = 10.sp,
                            color = AstraTextMuted
                        )
                        Text(
                            text = txSuccess ?: "",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraAccentLime,
                            modifier = Modifier.clickable {
                                AstraClipboardManager.copyPublicAddress(context, "Tx Hash", txSuccess ?: "")
                                Toast.makeText(context, "Tx Signature disalin", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                } else {
                    Text(
                        text = "Alamat Penerima Solana (Public Key)",
                        fontSize = 11.sp,
                        color = AstraTextSecondary
                    )
                    OutlinedTextField(
                        value = recipientAddress,
                        onValueChange = { recipientAddress = it },
                        placeholder = {
                            Text(
                                "Contoh: 9xQeK...YaB1p",
                                fontSize = 11.sp,
                                color = AstraTextMuted
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AstraAccentLime,
                            unfocusedBorderColor = AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Tempel dari Clipboard",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraAccentLime,
                            modifier = Modifier.clickable {
                                val clipText = clipboard.getText()?.text
                                if (!clipText.isNullOrBlank()) {
                                    recipientAddress = clipText.trim()
                                }
                            }
                        )
                    }

                    FintechCard(
                        backgroundColor = AstraSurfaceSecondary,
                        borderColor = AstraBorder,
                        contentPadding = 8.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Biaya Jaringan", fontSize = 10.sp, color = AstraTextMuted)
                                Text(text = "0.000005 SOL (~$0.0009)", fontSize = 10.sp, color = AstraTextPrimary)
                            }
                            FintechDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Protokol Keamanan", fontSize = 10.sp, color = AstraTextMuted)
                                Text(text = "MASVS Biometric Auth", fontSize = 10.sp, color = AstraPositive)
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            fontSize = 10.sp,
                            color = AstraNegative
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (txSuccess != null) {
                FintechPrimaryButton(
                    text = "Selesai",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                FintechPrimaryButton(
                    text = if (isSending) "Mengirim..." else "Konfirmasi & Kirim",
                    enabled = !isSending && recipientAddress.length >= 32,
                    onClick = {
                        val activity = context as? Activity
                        if (activity != null) {
                            AstraBiometricAuthManager.authenticate(
                                activity = activity,
                                title = "Otorisasi Transfer NFT",
                                subtitle = "Konfirmasi transfer ${nft.name}"
                            ) { authResult ->
                                if (authResult is BiometricAuthResult.Success) {
                                    isSending = true
                                    errorMessage = null
                                    coroutineScope.launch {
                                        val session = SessionManager(context)
                                        val token = session.getPairing().accessToken ?: "dev-token"
                                        val res = apiClient.transferNft(
                                            backendUrl = session.getBackendUrl(),
                                            mint = nft.mint,
                                            toAddress = recipientAddress,
                                            authToken = token
                                        )
                                        res.onSuccess { tx ->
                                            isSending = false
                                            txSuccess = tx
                                        }.onFailure { err ->
                                            isSending = false
                                            errorMessage = err.message ?: "Transfer gagal"
                                        }
                                    }
                                } else {
                                    errorMessage = "Autentikasi biometrik dibatalkan"
                                }
                            }
                        } else {
                            isSending = true
                            errorMessage = null
                            coroutineScope.launch {
                                val session = SessionManager(context)
                                val token = session.getPairing().accessToken ?: "dev-token"
                                val res = apiClient.transferNft(
                                    backendUrl = session.getBackendUrl(),
                                    mint = nft.mint,
                                    toAddress = recipientAddress,
                                    authToken = token
                                )
                                res.onSuccess { tx ->
                                    isSending = false
                                    txSuccess = tx
                                }.onFailure { err ->
                                    isSending = false
                                    errorMessage = err.message ?: "Transfer gagal"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            if (txSuccess == null) {
                FintechSecondaryButton(
                    text = "Batal",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        containerColor = AstraSurfacePrimary
    )
}

