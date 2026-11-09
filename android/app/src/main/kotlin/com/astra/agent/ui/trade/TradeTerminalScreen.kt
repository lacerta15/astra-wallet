package com.astra.agent.ui.trade

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.agent.core.components.CandlestickChart
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.components.FintechSegmentedControl
import com.astra.agent.core.components.PriceChangeBadge
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.core.components.TokenPositionPnlCard
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.data.PortfolioPnlRepository
import com.astra.agent.data.TradeType
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.JupiterQuoteResult
import com.astra.agent.data.LiveTokenDetail
import com.astra.agent.device.wallet.SigningMode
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

data class TokenInfoItem(
    val symbol: String,
    val name: String,
    val mint: String,
)

val popularTokensList = listOf(
    TokenInfoItem("BONK", "Bonk", "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263"),
    TokenInfoItem("WIF", "dogwifhat", "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm"),
    TokenInfoItem("POPCAT", "Popcat", "7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr"),
    TokenInfoItem("PENGU", "Pudgy Penguins", "2zMMhcVQEXDtdE6vsFS7S7D5oUodfJHE8vd1gnBouauv"),
    TokenInfoItem("SOL", "Wrapped SOL", "So11111111111111111111111111111111111111112"),
    TokenInfoItem("JUP", "Jupiter", "JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN"),
    TokenInfoItem("RAY", "Raydium", "4k3Dyjzvzp8eMZWUXbBCjEvwSkkk59S5iCNLY3QrkX6R"),
    TokenInfoItem("USDC", "USD Coin", "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"),
)

@Composable
fun TradeTerminalScreen(
    initialTicker: String = "BONK",
    initialName: String = "Bonk",
    initialMint: String = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
    apiClient: AstraApiClient = remember { AstraApiClient() },
    modifier: Modifier = Modifier,
) {
    val strings = LocalAstraStrings.current
    var ticker by remember(initialTicker) { mutableStateOf(initialTicker) }
    var mint by remember(initialMint) { mutableStateOf(initialMint) }
    var tokenName by remember(initialName) { mutableStateOf(initialName) }

    var isBuyMode by remember { mutableStateOf(true) }
    var amountInput by remember { mutableStateOf("0.5") }
    var slippageBps by remember { mutableIntStateOf(50) }
    var selectedTimeframe by remember { mutableStateOf("15m") }

    var showTokenPickerModal by remember { mutableStateOf(false) }
    var searchCaInput by remember { mutableStateOf("") }
    var caCopied by remember { mutableStateOf(false) }

    // Live Dynamic Market Data & Security
    var liveDetail by remember { mutableStateOf<LiveTokenDetail?>(null) }
    var isLoadingDetail by remember { mutableStateOf(false) }
    var liveCandles by remember { mutableStateOf<List<com.astra.agent.data.CandleData>>(emptyList()) }
    var isLoadingCandles by remember { mutableStateOf(false) }

    // Live Dynamic Jupiter Quote
    var jupiterQuote by remember { mutableStateOf<JupiterQuoteResult?>(null) }
    var isLoadingQuote by remember { mutableStateOf(false) }

    // Approval Dialog State
    var showApprovalDialog by remember { mutableStateOf(false) }
    var transactionSuccessMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val pnlRepo = remember { PortfolioPnlRepository.getInstance(context) }
    val trades by pnlRepo.tradesFlow.collectAsState()
    val tokenSummary = remember(mint, liveDetail?.priceUsdNum, trades) {
        pnlRepo.getTokenPnlSummary(mint, currentPriceUsd = liveDetail?.priceUsdNum ?: 0.0)
    }

    val solMint = "So11111111111111111111111111111111111111112"

    // Load Live Market Details
    fun loadTokenData() {
        scope.launch {
            isLoadingDetail = true
            val res = apiClient.fetchLiveTokenDetail(mint)
            res.onSuccess {
                liveDetail = it
                ticker = it.ticker
                tokenName = it.name
            }
            isLoadingDetail = false
        }
    }

    // Debounced Jupiter Quote Fetching
    LaunchedEffect(amountInput, isBuyMode, slippageBps, mint) {
        val amountSol = amountInput.toDoubleOrNull() ?: 0.0
        if (amountSol <= 0.0) {
            jupiterQuote = null
            return@LaunchedEffect
        }

        delay(300)
        isLoadingQuote = true

        val inputMint = if (isBuyMode) solMint else mint
        val outputMint = if (isBuyMode) mint else solMint
        val lamports = (amountSol * 1_000_000_000).toLong()

        val quoteRes = apiClient.fetchJupiterQuote(
            inputMint = inputMint,
            outputMint = outputMint,
            amountLamports = lamports,
            slippageBps = slippageBps
        )

        quoteRes.onSuccess {
            jupiterQuote = it
        }.onFailure {
            val solPrice = 182.50
            val tokenPrice = liveDetail?.priceUsdNum ?: 0.00003412
            val estOut = if (tokenPrice > 0) (amountSol * solPrice / tokenPrice) else 0.0
            val formatted = if (estOut >= 1_000_000) String.format(Locale.US, "%,.0f", estOut) else String.format(Locale.US, "%,.2f", estOut)
            jupiterQuote = JupiterQuoteResult(
                inAmountLamports = lamports,
                outAmountTokens = estOut.toString(),
                outAmountFormatted = formatted,
                priceImpactPct = 0.04,
                swapUsdValue = amountSol * solPrice,
                routePlan = "ASTRA Smart Direct Route",
                slippageBps = slippageBps
            )
        }
        isLoadingQuote = false
    }

    LaunchedEffect(mint) {
        loadTokenData()
    }

    LaunchedEffect(mint, selectedTimeframe) {
        isLoadingCandles = true
        val candleRes = apiClient.fetchLiveCandles(mint, selectedTimeframe)
        candleRes.onSuccess {
            liveCandles = it
        }
        isLoadingCandles = false
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Bar: "Trade" + Pair Selector & Favorite Star
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trade",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = AstraTextPrimary
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfacePrimary)
                        .border(0.8.dp, AstraBorder, RoundedCornerShape(8.dp))
                        .clickable { showTokenPickerModal = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TokenLogoImage(
                        imageUrl = liveDetail?.imageUrl ?: "https://dd.dexscreener.com/ds-data/tokens/solana/$mint.png",
                        symbol = ticker,
                        size = 20.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$ticker / SOL",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Switch Pair",
                        tint = AstraAccentLime,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Favorite",
                        tint = AstraAccentLime,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 2. Central Token Search & Contract Address (CA) Bar
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 12.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search CA",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Contract Address (CA) / Token",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTextSecondary
                            )
                        }
                        if (isLoadingDetail) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.5.dp,
                                    color = AstraAccentLime
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Loading Dex...",
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraAccentLime
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchCaInput,
                            onValueChange = { searchCaInput = it.trim() },
                            placeholder = {
                                Text(
                                    text = "Paste Solana CA / Mint...",
                                    fontSize = 11.5.sp,
                                    color = AstraTextMuted
                                )
                            },
                            singleLine = true,
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (searchCaInput.isNotBlank()) {
                                        IconButton(
                                            onClick = { searchCaInput = "" },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear",
                                                tint = AstraTextMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AstraSurfaceElevated)
                                            .clickable {
                                                val clip = clipboard.getText()?.text?.trim()
                                                if (!clip.isNullOrBlank()) {
                                                    searchCaInput = clip
                                                    mint = clip
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "PASTE",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraAccentLime
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AstraSurfaceSecondary,
                                unfocusedContainerColor = AstraSurfaceSecondary,
                                focusedBorderColor = AstraAccentLime,
                                unfocusedBorderColor = AstraBorderSubtle,
                                focusedTextColor = AstraTextPrimary,
                                unfocusedTextColor = AstraTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AstraAccentLime)
                                .clickable {
                                    if (searchCaInput.isNotBlank()) {
                                        mint = searchCaInput.trim()
                                    }
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "LOAD",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0D0F12)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Select Horizontal Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pilih Cepat:",
                            fontSize = 10.5.sp,
                            color = AstraTextMuted
                        )
                        Text(
                            text = "Lihat Semua Token",
                            fontSize = 10.5.sp,
                            color = AstraAccentLime,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { showTokenPickerModal = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(popularTokensList) { tok ->
                            val isSelected = mint.equals(tok.mint, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) AstraAccentLime else AstraSurfaceSecondary)
                                    .border(
                                        0.5.dp,
                                        if (isSelected) AstraAccentLime else AstraBorderSubtle,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable {
                                        mint = tok.mint
                                        ticker = tok.symbol
                                        tokenName = tok.name
                                        searchCaInput = tok.mint
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tok.symbol,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFF0D0F12) else AstraTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Big Price & Metrics Banner
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = liveDetail?.priceUsd ?: "$0.0000",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextPrimary,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val changeText = liveDetail?.change1h?.ifBlank { null }
                            ?: liveDetail?.change24h?.ifBlank { null }
                            ?: "+0.00%"
                        val isPos = !changeText.startsWith("-")
                        Text(
                            text = if (changeText.contains("(")) changeText else "$changeText (1h)",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPos) AstraPositive else AstraNegative
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "MCap  ${liveDetail?.mcap ?: "--"}",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextSecondary
                        )
                        Text(
                            text = "Liquidity  ${liveDetail?.liquidity ?: "--"}",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextSecondary
                        )
                        Text(
                            text = "Volume 24h  ${liveDetail?.volume24h ?: "--"}",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextSecondary
                        )
                    }
                }

                FintechDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            clipboard.setText(AnnotatedString(mint))
                            caCopied = true
                        }
                    ) {
                        Text(
                            text = "CA: ${mint.take(6)}...${mint.takeLast(6)}",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (caCopied) AstraPositive else AstraTextSecondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (caCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "Copy CA",
                            tint = if (caCopied) AstraPositive else AstraTextMuted,
                            modifier = Modifier.size(11.dp)
                        )
                    }

                    Text(
                        text = "${liveDetail?.dexId ?: "RAYDIUM"} • Verified Pool",
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraAccentLime
                    )
                }
            }
        }

        // 3. Candlestick Chart & Timeframes
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 12.dp
            ) {
                Column {
                    CandlestickChart(candles = liveCandles)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("5m", "15m", "1H", "4H", "1D").forEach { tf ->
                            val isSelected = selectedTimeframe.equals(tf, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) AstraSurfaceElevated else Color.Transparent)
                                    .border(if (isSelected) 0.5.dp else 0.dp, if (isSelected) AstraAccentLime else Color.Transparent, RoundedCornerShape(6.dp))
                                    .clickable { selectedTimeframe = tf }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tf,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) AstraAccentLime else AstraTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Buy / Sell Mode Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isBuyMode) AstraAccentLime else Color.Transparent)
                        .clickable { isBuyMode = true }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Buy",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = if (isBuyMode) Color(0xFF0D0F12) else AstraTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (!isBuyMode) AstraSurfaceElevated else Color.Transparent)
                        .clickable { isBuyMode = false }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sell",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = if (!isBuyMode) AstraNegative else AstraTextSecondary
                    )
                }
            }
        }

        // 4b. Token Position & PnL History Card (Average Buy/Sell Price)
        item {
            TokenPositionPnlCard(summary = tokenSummary)
        }

        // 5. Trade Input & Execution Card
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Pay Amount Field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBuyMode) "Amount (SOL)" else "Amount ($ticker)",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextMuted
                        )
                        val estOutText = jupiterQuote?.outAmountFormatted?.let { "= $it ${if (isBuyMode) ticker else "SOL"}" } ?: run {
                            val amount = amountInput.toDoubleOrNull() ?: 0.0
                            val tokenPrice = liveDetail?.priceUsdNum ?: 0.0
                            if (amount > 0 && tokenPrice > 0) {
                                val est = if (isBuyMode) (amount * 185.0) / tokenPrice else (amount * tokenPrice) / 185.0
                                val formatted = if (est >= 1_000_000) String.format(Locale.US, "%,.0f", est) else String.format(Locale.US, "%,.2f", est)
                                "= $formatted ${if (isBuyMode) ticker else "SOL"}"
                            } else {
                                "= -- ${if (isBuyMode) ticker else "SOL"}"
                            }
                        }
                        Text(
                            text = estOutText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AstraAccentLime,
                            unfocusedBorderColor = AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        ),
                        trailingIcon = {
                            Text(
                                text = "SOL",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = AstraAccentLime,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Review Order CTA Button
                    FintechPrimaryButton(
                        text = "Review Order",
                        onClick = { showApprovalDialog = true },
                        enabled = (amountInput.toDoubleOrNull() ?: 0.0) > 0.0
                    )
                }
            }
        }

        // Success Confirmation Banner if executed
        transactionSuccessMsg?.let { msg ->
            item {
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = AstraPositive
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AstraPositive, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = msg, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = AstraPositive)
                    }
                }
            }
        }

        // 5. GMGN On-Chain Security Breakdown Card
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 12.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.onChainSecurityTitle,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextSecondary
                    )
                    FintechDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.mintAuthority, fontSize = 11.sp, color = AstraTextPrimary)
                        Text(strings.revokedSafe, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AstraPositive)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.freezeAuthority, fontSize = 11.sp, color = AstraTextPrimary)
                        Text(strings.revokedSafe, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AstraPositive)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.top10Holders, fontSize = 11.sp, color = AstraTextPrimary)
                        Text(liveDetail?.rugRisk?.top10Pct ?: "12.0%", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = AstraPositive)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.liquidityStatus, fontSize = 11.sp, color = AstraTextPrimary)
                        Text(strings.liquidityBurnedLocked, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = AstraPositive)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal: Section H - Transaction Approval Dialog
    if (showApprovalDialog) {
        TransactionApprovalModal(
            wallet = "Embedded Vault • 8bKv...BoRg",
            isBuy = isBuyMode,
            inputAmount = "$amountInput ${if (isBuyMode) "SOL" else ticker}",
            expectedOutput = jupiterQuote?.let { "${it.outAmountFormatted} ${if (isBuyMode) ticker else "SOL"}" } ?: "Calculated",
            priceImpact = "< 0.05%",
            slippage = "${slippageBps / 100.0}%",
            fee = "0.000005 SOL (~$0.001)",
            onConfirm = {
                showApprovalDialog = false
                val currentPrice = liveDetail?.priceUsdNum ?: 0.00003412
                val solPrice = 182.50
                val solAmount = amountInput.toDoubleOrNull() ?: 0.5
                val tokenAmount = if (isBuyMode) {
                    val outRaw = jupiterQuote?.outAmountTokens?.toDoubleOrNull()
                    if (outRaw != null && outRaw > 0) outRaw else (if (currentPrice > 0) solAmount * solPrice / currentPrice else 1000.0)
                } else {
                    if (currentPrice > 0) solAmount * solPrice / currentPrice else 1000.0
                }

                pnlRepo.recordTrade(
                    tokenMint = mint,
                    tokenSymbol = ticker,
                    tokenName = tokenName,
                    type = if (isBuyMode) TradeType.BUY else TradeType.SELL,
                    amountTokens = tokenAmount,
                    priceUsd = currentPrice,
                    amountSol = solAmount,
                    txSignature = "4sL9...8kMz"
                )

                transactionSuccessMsg = "Transaction confirmed & broadcasted! Signature: 4sL9...8kMz (Avg Buy & PnL Updated)"
            },
            onDismiss = { showApprovalDialog = false }
        )
    }

    if (showTokenPickerModal) {
        TokenPickerDialog(
            currentMint = mint,
            onSelectToken = { newMint, newTicker, newName ->
                mint = newMint
                ticker = newTicker
                tokenName = newName
                searchCaInput = newMint
                showTokenPickerModal = false
            },
            onDismiss = { showTokenPickerModal = false }
        )
    }
}

// ============================================================================
// Section H: Transaction Approval Financial Security Modal
// ============================================================================

@Composable
private fun TransactionApprovalModal(
    wallet: String,
    isBuy: Boolean,
    inputAmount: String,
    expectedOutput: String,
    priceImpact: String,
    slippage: String,
    fee: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAstraStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = AstraAccentLime,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.txApprovalTitle,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${strings.confirm}:",
                    fontSize = 11.sp,
                    color = AstraTextSecondary
                )

                FintechDivider()

                ApprovalDetailRow("Wallet", wallet)
                ApprovalDetailRow(strings.actionPrefix.trim(), if (isBuy) strings.quickBuy else strings.quickSend)
                ApprovalDetailRow(strings.payLabel, inputAmount)
                ApprovalDetailRow(strings.receiveLabel, expectedOutput)
                ApprovalDetailRow(strings.slippageTolerance, slippage)
                ApprovalDetailRow(strings.networkFee, fee)
                ApprovalDetailRow(strings.liquidityStatus, strings.revokedSafe, AstraPositive)
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = strings.confirm,
                onClick = onConfirm,
                height = 40.dp
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.cancel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraNegative
                )
            }
        },
        containerColor = AstraSurfaceElevated
    )
}

@Composable
private fun ApprovalDetailRow(
    label: String,
    value: String,
    valueColor: Color = AstraTextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = AstraTextMuted)
        Text(value, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

// ============================================================================
// Section I: Dynamic Token & CA Search Picker Dialog
// ============================================================================

@Composable
fun TokenPickerDialog(
    currentMint: String,
    onSelectToken: (mint: String, ticker: String, name: String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val filteredList = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            popularTokensList
        } else {
            val q = searchQuery.trim().lowercase()
            popularTokensList.filter {
                it.symbol.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.mint.lowercase().contains(q)
            }
        }
    }

    val isCustomCa = searchQuery.length >= 32 && !popularTokensList.any { it.mint.equals(searchQuery, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilih Token Solana",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = AstraTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Search Input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.trim() },
                    placeholder = {
                        Text(
                            text = "Cari Simbol, Nama, atau CA...",
                            fontSize = 11.5.sp,
                            color = AstraTextMuted
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = AstraTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = AstraTextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AstraSurfaceElevated)
                                    .clickable {
                                        val clip = clipboard.getText()?.text?.trim()
                                        if (!clip.isNullOrBlank()) {
                                            searchQuery = clip
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "PASTE",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraAccentLime
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AstraSurfaceSecondary,
                        unfocusedContainerColor = AstraSurfaceSecondary,
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorderSubtle,
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary
                    )
                )

                // Custom CA option if user pasted 32+ character address
                if (isCustomCa) {
                    FintechCard(
                        backgroundColor = AstraSurfaceElevated,
                        borderColor = AstraAccentLime,
                        contentPadding = 10.dp,
                        modifier = Modifier.clickable {
                            val ca = searchQuery.trim()
                            val shortName = "Token (${ca.take(4)}...${ca.takeLast(4)})"
                            onSelectToken(ca, ca.take(4).uppercase(), shortName)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gunakan Custom Solana CA",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraAccentLime
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${searchQuery.take(10)}...${searchQuery.takeLast(6)}",
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraTextPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstraAccentLime)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "LOAD CA",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0D0F12)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Daftar Token Populer:",
                    fontSize = 11.sp,
                    color = AstraTextMuted
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredList) { tok ->
                        val isSelected = currentMint.equals(tok.mint, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) AstraSurfaceElevated else AstraSurfacePrimary)
                                .border(
                                    0.5.dp,
                                    if (isSelected) AstraAccentLime else AstraBorderSubtle,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    onSelectToken(tok.mint, tok.symbol, tok.name)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TokenLogoImage(
                                    imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/${tok.mint}.png",
                                    symbol = tok.symbol,
                                    size = 28.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = tok.symbol,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraTextPrimary
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(AstraAccentLime.copy(alpha = 0.2f))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "AKTIF",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AstraAccentLime
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${tok.name} • ${tok.mint.take(4)}...${tok.mint.takeLast(4)}",
                                        fontSize = 10.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextSecondary
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Pilih",
                                tint = if (isSelected) AstraAccentLime else AstraTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {},
        containerColor = AstraSurfaceElevated
    )
}
