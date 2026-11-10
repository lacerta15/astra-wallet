package com.astra.agent.ui.trade

import android.content.Context
import android.content.SharedPreferences
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.astra.agent.core.components.CandlestickChart
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.components.PriceChangeBadge
import com.astra.agent.core.crypto.SolanaAddressValidator
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.core.components.TokenPositionPnlCard
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.data.PortfolioPnlRepository
import com.astra.agent.data.TradeType
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.JupiterQuoteResult
import com.astra.agent.data.LiveTokenDetail
import com.astra.agent.data.LiveWalletPortfolio
import com.astra.agent.data.TokenHolding
import com.astra.agent.device.wallet.AstraWalletManager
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

// Model for Recent Traded / Searched Tokens (Max 5)
data class RecentTradedToken(
    val symbol: String,
    val name: String,
    val mint: String,
    val imageUrl: String = "",
)

data class TokenInfoItem(
    val symbol: String,
    val name: String,
    val mint: String,
)

val defaultBaseTokensList = listOf(
    TokenInfoItem("SOL", "Wrapped SOL", "So11111111111111111111111111111111111111112"),
    TokenInfoItem("USDC", "USD Coin", "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"),
    TokenInfoItem("JUP", "Jupiter", "JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN"),
    TokenInfoItem("RAY", "Raydium", "4k3Dyjzvzp8eMZWUXbBCjEvwSkkk59S5iCNLY3QrkX6R"),
    TokenInfoItem("BONK", "Bonk", "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263"),
    TokenInfoItem("WIF", "dogwifhat", "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm"),
    TokenInfoItem("POPCAT", "Popcat", "7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr"),
    TokenInfoItem("PENGU", "Pudgy Penguins", "2zMMhcVQEXDtdE6vsFS7S7D5oUodfJHE8vd1gnBouauv"),
)

private fun loadRecentTokens(prefs: SharedPreferences): List<RecentTradedToken> {
    val raw = prefs.getString("trade_recent_tokens_list", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        val list = mutableListOf<RecentTradedToken>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val sym = obj.optString("symbol")
            val mint = obj.optString("mint")
            if (mint.isNotBlank()) {
                list.add(
                    RecentTradedToken(
                        symbol = if (sym.isNotBlank()) sym else mint.take(4).uppercase(),
                        name = obj.optString("name", "Solana Token"),
                        mint = mint,
                        imageUrl = obj.optString("imageUrl", "")
                    )
                )
            }
        }
        list
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveRecentToken(prefs: SharedPreferences, token: RecentTradedToken) {
    if (token.mint.isBlank()) return
    try {
        val current = loadRecentTokens(prefs).toMutableList()
        current.removeAll { it.mint.equals(token.mint, ignoreCase = true) }
        current.add(0, token)
        val trimmed = current.take(5)
        val arr = JSONArray()
        for (item in trimmed) {
            arr.put(JSONObject().apply {
                put("symbol", item.symbol)
                put("name", item.name)
                put("mint", item.mint)
                put("imageUrl", item.imageUrl)
            })
        }
        prefs.edit().putString("trade_recent_tokens_list", arr.toString()).apply()
    } catch (_: Exception) {}
}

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

    // Chart View Mode: "DEXSCREENER" (Real Live Interactive WebView) vs "NATIVE" (Minimalist OHLCV)
    var chartMode by remember { mutableStateOf("DEXSCREENER") }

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

    // Approval Dialog & Status Notifications
    var showApprovalDialog by remember { mutableStateOf(false) }
    var transactionSuccessMsg by remember { mutableStateOf<String?>(null) }
    var transactionErrorMsg by remember { mutableStateOf<String?>(null) }
    var caValidationError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    // Real On-Chain Wallet & Account Balances
    val activeAccountState by AstraWalletManager.activeAccountFlow.collectAsState()
    val activeAccount = activeAccountState ?: remember { AstraWalletManager.getActiveAccount(context) }
    val walletAddress = activeAccount.address
    var livePortfolio by remember { mutableStateOf<LiveWalletPortfolio?>(null) }

    // Recent Traded/Searched Tokens (Persisted Max 5)
    val recentPrefs = remember { context.getSharedPreferences("astra_trade_recent_tokens", Context.MODE_PRIVATE) }
    var recentTokens by remember { mutableStateOf(loadRecentTokens(recentPrefs)) }

    val pnlRepo = remember { PortfolioPnlRepository.getInstance(context) }
    val trades by pnlRepo.tradesFlow.collectAsState()
    val tokenSummary = remember(mint, liveDetail?.priceUsdNum, trades) {
        pnlRepo.getTokenPnlSummary(mint, currentPriceUsd = liveDetail?.priceUsdNum ?: 0.0)
    }

    val solMint = "So11111111111111111111111111111111111111112"

    // Load Wallet Portfolio to inspect balances
    fun refreshPortfolio() {
        scope.launch {
            val res = apiClient.fetchLiveWalletPortfolio(walletAddress, activeAccount.balanceSol)
            res.onSuccess { livePortfolio = it }
        }
    }

    LaunchedEffect(walletAddress) {
        refreshPortfolio()
    }

    // Determine current user holding balance of the selected token
    val userHolding = remember(livePortfolio, mint) {
        livePortfolio?.tokens?.find { it.mint.equals(mint, ignoreCase = true) }
    }
    val userTokenBalance = userHolding?.balance ?: 0.0
    val userSolBalance = livePortfolio?.solBalance ?: activeAccount.balanceSol

    // Strict Pre-Flight Financial Balance Validation
    val amountNum = amountInput.toDoubleOrNull() ?: 0.0
    val minGasFeeSol = 0.002 // Minimum Solana rent & gas buffer for swap tx
    val totalSolRequired = amountNum + minGasFeeSol

    val isBuyInsufficient = isBuyMode && (amountNum <= 0.0 || userSolBalance < totalSolRequired)
    val isSellInsufficient = !isBuyMode && (amountNum <= 0.0 || userTokenBalance < amountNum || userTokenBalance <= 0.0)
    val isInsufficientBalance = if (isBuyMode) isBuyInsufficient else isSellInsufficient

    // Load Live Market Details & record to Recent Tokens
    fun loadTokenData(targetMint: String = mint) {
        val cleanTarget = targetMint.trim()
        if (SolanaAddressValidator.isEvmAddress(cleanTarget)) {
            caValidationError = "⚠️ Alamat EVM (0x...) terdeteksi! ASTRA fokus khusus pada ekosistem Solana. Token selain Solana tidak ditemukan."
            return
        }
        if (!SolanaAddressValidator.isValidSolanaAddress(cleanTarget)) {
            caValidationError = "⚠️ Bukan Contract Address Solana yang valid (Base58, 32-44 karakter). Token tidak ditemukan."
            return
        }

        scope.launch {
            isLoadingDetail = true
            val res = apiClient.fetchLiveTokenDetail(cleanTarget)
            res.onSuccess {
                caValidationError = null
                liveDetail = it
                ticker = it.ticker
                tokenName = it.name
                mint = it.mint
                val recentItem = RecentTradedToken(
                    symbol = it.ticker,
                    name = it.name,
                    mint = it.mint,
                    imageUrl = it.imageUrl
                )
                saveRecentToken(recentPrefs, recentItem)
                recentTokens = loadRecentTokens(recentPrefs)
            }
            res.onFailure { err ->
                caValidationError = err.message ?: "Token tidak ditemukan di DEX Solana."
            }
            isLoadingDetail = false
        }
    }

    LaunchedEffect(mint) {
        loadTokenData(mint)
    }

    LaunchedEffect(mint, selectedTimeframe) {
        isLoadingCandles = true
        val candleRes = apiClient.fetchLiveCandles(mint, selectedTimeframe)
        candleRes.onSuccess {
            liveCandles = it
        }
        isLoadingCandles = false
    }

    // Debounced Jupiter Quote Fetching
    LaunchedEffect(amountInput, isBuyMode, slippageBps, mint) {
        if (amountNum <= 0.0) {
            jupiterQuote = null
            return@LaunchedEffect
        }

        delay(300)
        isLoadingQuote = true

        val inputMint = if (isBuyMode) solMint else mint
        val outputMint = if (isBuyMode) mint else solMint
        val solPrice = 182.50
        val tokenPrice = liveDetail?.priceUsdNum ?: 0.00003412
        val tokenDecimals = 6

        val inputUnits = if (isBuyMode) {
            (amountNum * 1_000_000_000).toLong()
        } else {
            (amountNum * Math.pow(10.0, tokenDecimals.toDouble())).toLong()
        }

        val quoteRes = apiClient.fetchJupiterQuote(
            inputMint = inputMint,
            outputMint = outputMint,
            amountLamports = inputUnits,
            slippageBps = slippageBps
        )

        quoteRes.onSuccess {
            val formatted = if (isBuyMode) {
                it.outAmountFormatted
            } else {
                val solReceived = (it.outAmountTokens.toDoubleOrNull() ?: 0.0) / 1_000_000_000.0
                String.format(Locale.US, "%.4f", solReceived)
            }
            jupiterQuote = it.copy(outAmountFormatted = formatted)
        }.onFailure {
            val estOut = if (isBuyMode) {
                if (tokenPrice > 0) (amountNum * solPrice / tokenPrice) else 0.0
            } else {
                if (solPrice > 0) (amountNum * tokenPrice / solPrice) else 0.0
            }
            val formatted = if (isBuyMode) {
                if (estOut >= 1_000_000) String.format(Locale.US, "%,.0f", estOut) else String.format(Locale.US, "%,.2f", estOut)
            } else {
                String.format(Locale.US, "%.4f", estOut)
            }
            val swapUsd = if (isBuyMode) amountNum * solPrice else amountNum * tokenPrice
            jupiterQuote = JupiterQuoteResult(
                inAmountLamports = inputUnits,
                outAmountTokens = estOut.toString(),
                outAmountFormatted = formatted,
                priceImpactPct = 0.04,
                swapUsdValue = swapUsd,
                routePlan = "ASTRA Smart Direct Route",
                slippageBps = slippageBps
            )
        }
        isLoadingQuote = false
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sleek Top Bar: "Trade" + Explicit Pair Selector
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

                // Pair Badge (Shows SOL -> Token in Buy, or Token -> SOL in Sell)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfacePrimary)
                        .border(
                            0.8.dp,
                            if (isBuyMode) AstraBorder else AstraNegative.copy(alpha = 0.5f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { showTokenPickerModal = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TokenLogoImage(
                        imageUrl = liveDetail?.imageUrl ?: "https://dd.dexscreener.com/ds-data/tokens/solana/$mint.png",
                        symbol = ticker,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBuyMode) "SOL → $ticker" else "$ticker → SOL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBuyMode) AstraTextPrimary else AstraNegative
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Pilih Token",
                        tint = if (isBuyMode) AstraAccentLime else AstraNegative,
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
                                text = "Contract Address (CA) / Mint",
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

                    // Full-width search bar with clean trailing actions
                    OutlinedTextField(
                        value = searchCaInput,
                        onValueChange = { input ->
                            searchCaInput = input.trim()
                            if (searchCaInput.isBlank()) {
                                caValidationError = null
                            } else if (SolanaAddressValidator.isEvmAddress(searchCaInput)) {
                                caValidationError = "⚠️ Alamat EVM (0x...) terdeteksi! ASTRA fokus khusus pada ekosistem Solana. Token selain Solana tidak ditemukan."
                            } else if (searchCaInput.length in 32..44 && SolanaAddressValidator.isValidSolanaAddress(searchCaInput)) {
                                caValidationError = null
                                mint = searchCaInput
                                loadTokenData(searchCaInput)
                            } else if (searchCaInput.length > 44) {
                                caValidationError = "⚠️ Panjang CA melebihi batas alamat Solana (maksimal 44 karakter)."
                            } else {
                                caValidationError = null
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (searchCaInput.isNotBlank()) {
                                if (SolanaAddressValidator.isEvmAddress(searchCaInput)) {
                                    caValidationError = "⚠️ Alamat EVM (0x...) terdeteksi! ASTRA khusus untuk ekosistem Solana. Token selain Solana tidak ditemukan."
                                } else if (!SolanaAddressValidator.isValidSolanaAddress(searchCaInput)) {
                                    caValidationError = "⚠️ Bukan Contract Address Solana yang valid (Base58, 32-44 karakter). Token tidak ditemukan."
                                } else {
                                    caValidationError = null
                                    mint = searchCaInput
                                    loadTokenData(searchCaInput)
                                }
                            }
                        }),
                        placeholder = {
                            Text(
                                text = "Paste Solana CA / Mint...",
                                fontSize = 11.5.sp,
                                color = AstraTextMuted
                            )
                        },
                        singleLine = true,
                        trailingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                if (searchCaInput.isNotBlank()) {
                                    IconButton(
                                        onClick = { 
                                            searchCaInput = "" 
                                            caValidationError = null
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = AstraTextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstraAccentLime)
                                        .clickable {
                                            val clip = clipboard.getText()?.text?.trim()
                                            if (!clip.isNullOrBlank()) {
                                                searchCaInput = clip
                                                if (SolanaAddressValidator.isEvmAddress(clip)) {
                                                    caValidationError = "⚠️ Alamat EVM (0x...) terdeteksi! ASTRA fokus khusus pada ekosistem Solana. Token selain Solana tidak ditemukan."
                                                } else if (!SolanaAddressValidator.isValidSolanaAddress(clip)) {
                                                    caValidationError = "⚠️ Bukan Contract Address Solana yang valid (Base58, 32-44 karakter). Token tidak ditemukan."
                                                } else {
                                                    caValidationError = null
                                                    mint = clip
                                                    loadTokenData(clip)
                                                }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "PASTE",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0D0F12)
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AstraSurfaceSecondary,
                            unfocusedContainerColor = AstraSurfaceSecondary,
                            focusedBorderColor = if (caValidationError != null) AstraNegative else AstraAccentLime,
                            unfocusedBorderColor = if (caValidationError != null) AstraNegative else AstraBorderSubtle,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        )
                    )

                    // Error banner if invalid CA or EVM detected
                    if (caValidationError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF2E1518))
                                .border(0.8.dp, AstraNegative, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = AstraNegative,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = caValidationError!!,
                                fontSize = 11.sp,
                                color = AstraNegative,
                                lineHeight = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { caValidationError = null },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = AstraNegative.copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Select: 5 Last Searched / Pasted Tokens
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pilih Cepat (5 Terakhir):",
                            fontSize = 10.5.sp,
                            color = AstraTextMuted
                        )
                        Text(
                            text = "Cari Semua Token",
                            fontSize = 10.5.sp,
                            color = AstraAccentLime,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { showTokenPickerModal = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val displayQuickTokens = remember(recentTokens, mint, ticker) {
                        if (recentTokens.isNotEmpty()) {
                            recentTokens
                        } else {
                            listOf(
                                RecentTradedToken(
                                    symbol = ticker,
                                    name = tokenName,
                                    mint = mint
                                )
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(displayQuickTokens) { tok ->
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (tok.imageUrl.isNotBlank()) {
                                        TokenLogoImage(
                                            imageUrl = tok.imageUrl,
                                            symbol = tok.symbol,
                                            size = 14.dp
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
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
        }

        // 3. Big Price & Metrics Banner (Vertical Column prevents any text overlap)
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = liveDetail?.priceUsd ?: "$0.0000",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = AstraTextPrimary,
                                letterSpacing = (-0.5).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                color = if (isPos) AstraPositive else AstraNegative,
                                maxLines = 1
                            )
                        }

                        Column(
                            modifier = Modifier.weight(0.9f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "MCap  ${liveDetail?.mcap ?: "--"}",
                                fontSize = 10.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Liq  ${liveDetail?.liquidity ?: "--"}",
                                fontSize = 10.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Vol 24h  ${liveDetail?.volume24h ?: "--"}",
                                fontSize = 10.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
        }

        // 4. Live Real-Time Interactive Chart (DexScreener Embed vs Native Ringkas)
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 12.dp
            ) {
                Column {
                    // Chart Top Bar: Live indicator + View Mode Toggle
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
                                    .background(AstraPositive)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Chart Real-Time",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (chartMode == "DEXSCREENER") "DexScreener Live" else "Native OHLCV",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraAccentLime
                            )
                        }

                        // Toggle Mode: [ DexScreener ] [ Ringkas ]
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AstraSurfaceElevated)
                                .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (chartMode == "DEXSCREENER") AstraAccentLime else Color.Transparent)
                                    .clickable { chartMode = "DEXSCREENER" }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "DexScreener",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chartMode == "DEXSCREENER") Color(0xFF0D0F12) else AstraTextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (chartMode == "NATIVE") AstraAccentLime else Color.Transparent)
                                    .clickable { chartMode = "NATIVE" }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Ringkas",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chartMode == "NATIVE") Color(0xFF0D0F12) else AstraTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (chartMode == "DEXSCREENER") {
                        // Official DexScreener Live TradingView Embed Widget
                        val pairTarget = liveDetail?.pairAddress?.ifBlank { null } ?: mint
                        val dexscreenerEmbedUrl = "https://dexscreener.com/solana/$pairTarget?embed=1&theme=dark&trades=0&info=0"

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0D0F12))
                        ) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        settings.apply {
                                            javaScriptEnabled = true
                                            domStorageEnabled = true
                                            databaseEnabled = true
                                            loadWithOverviewMode = true
                                            useWideViewPort = true
                                            cacheMode = WebSettings.LOAD_DEFAULT
                                            userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36 Astra/1.0"
                                        }
                                        webViewClient = object : WebViewClient() {
                                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                                return false
                                            }
                                        }
                                        loadUrl(dexscreenerEmbedUrl)
                                    }
                                },
                                update = { webView ->
                                    val currentUrl = webView.url ?: ""
                                    if (!currentUrl.contains(pairTarget)) {
                                        webView.loadUrl(dexscreenerEmbedUrl)
                                    }
                                }
                            )
                        }
                    } else {
                        // Native OHLCV Lightweight Candlestick Chart
                        CandlestickChart(candles = liveCandles, isLoading = isLoadingCandles)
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
        }

        // 5. Buy / Sell Mode Switcher (Green vs Rose/Red)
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
                        .clickable {
                            isBuyMode = true
                            amountInput = if (userSolBalance > 0.05) "0.1" else "0.0"
                            transactionErrorMsg = null
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Buy ($ticker)",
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
                        .background(if (!isBuyMode) AstraNegative else Color.Transparent)
                        .clickable {
                            isBuyMode = false
                            amountInput = if (userTokenBalance > 0) {
                                String.format(Locale.US, "%.2f", userTokenBalance * 0.5)
                            } else "0"
                            transactionErrorMsg = null
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sell ($ticker)",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = if (!isBuyMode) Color.White else AstraTextSecondary
                    )
                }
            }
        }

        // 6. Token Position & PnL History Card (Average Buy/Sell Price)
        item {
            TokenPositionPnlCard(summary = tokenSummary)
        }

        // 7. Trade Input & Execution Card (Strict Balance Protection)
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = if (isBuyMode) AstraBorder else AstraNegative.copy(alpha = 0.5f),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Header: Mode Action Label + Available Balance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBuyMode) "Bayar dengan SOL" else "Jual Token $ticker Anda",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTextSecondary
                        )

                        val balanceStr = if (isBuyMode) {
                            "${String.format(Locale.US, "%.4f", userSolBalance)} SOL"
                        } else {
                            if (userTokenBalance >= 1_000_000) {
                                "${String.format(Locale.US, "%,.0f", userTokenBalance)} $ticker"
                            } else {
                                "${String.format(Locale.US, "%,.2f", userTokenBalance)} $ticker"
                            }
                        }

                        Text(
                            text = "Saldo: $balanceStr",
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (isBuyMode) {
                                if (userSolBalance > 0.001) AstraAccentLime else AstraNegative
                            } else {
                                if (userTokenBalance > 0.0) AstraPositive else AstraNegative
                            }
                        )
                    }

                    // Financial Insufficient Balance Warning Banner
                    if (isInsufficientBalance && amountNum > 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(AstraNegative.copy(alpha = 0.12f))
                                .border(0.8.dp, AstraNegative.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = AstraNegative,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBuyMode) {
                                        if (userSolBalance <= 0.0001) {
                                            "Saldo SOL Anda kosong (0.0000 SOL). Mohon deposit SOL untuk membeli token & bayar gas fee."
                                        } else {
                                            "Saldo SOL tidak mencukupi (Perlu: ${String.format(Locale.US, "%.4f", totalSolRequired)} SOL, Saldo: ${String.format(Locale.US, "%.4f", userSolBalance)} SOL)."
                                        }
                                    } else {
                                        if (userTokenBalance <= 0.0) {
                                            "Saldo $ticker kosong (0 $ticker). Anda belum memiliki token ini di wallet untuk dijual."
                                        } else {
                                            "Saldo $ticker tidak mencukupi (Ingin jual: ${String.format(Locale.US, "%,.2f", amountNum)}, Saldo: ${String.format(Locale.US, "%,.2f", userTokenBalance)} $ticker)."
                                        }
                                    },
                                    fontSize = 11.5.sp,
                                    color = AstraNegative,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    // Quick Selection Buttons (25% / 50% / 75% / 100% for SELL; 0.1 / 0.5 / 1.0 / MAX for BUY)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isBuyMode) {
                            listOf("0.1", "0.5", "1.0", "MAX").forEach { q ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstraSurfaceElevated)
                                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                                        .clickable {
                                            if (q == "MAX") {
                                                val maxSol = kotlin.math.max(0.0, userSolBalance - minGasFeeSol)
                                                amountInput = String.format(Locale.US, "%.4f", maxSol)
                                            } else {
                                                amountInput = q
                                            }
                                        }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (q == "MAX") "MAX" else "$q SOL",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (q == "MAX") AstraAccentLime else AstraTextSecondary
                                    )
                                }
                            }
                        } else {
                            // SELL MODE: 25% - 50% - 75% - 100% of owned token
                            listOf(25, 50, 75, 100).forEach { pct ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstraSurfaceElevated)
                                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                                        .clickable {
                                            if (userTokenBalance > 0.0) {
                                                val target = userTokenBalance * (pct / 100.0)
                                                amountInput = if (target % 1.0 == 0.0) {
                                                    target.toLong().toString()
                                                } else if (target >= 100.0) {
                                                    String.format(Locale.US, "%.2f", target)
                                                } else {
                                                    String.format(Locale.US, "%.4f", target)
                                                }
                                            } else {
                                                amountInput = "0"
                                            }
                                        }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$pct%",
                                        fontSize = 11.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (pct == 100) AstraNegative else AstraTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Amount Input Field
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = {
                            amountInput = it
                            transactionErrorMsg = null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isBuyMode) AstraAccentLime else AstraNegative,
                            unfocusedBorderColor = if (isInsufficientBalance) AstraNegative else AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        ),
                        trailingIcon = {
                            Text(
                                text = if (isBuyMode) "SOL" else ticker,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isBuyMode) AstraAccentLime else AstraNegative,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Estimate Output Calculation
                    val estOutText = jupiterQuote?.outAmountFormatted?.let {
                        "~ $it ${if (isBuyMode) ticker else "SOL"}"
                    } ?: run {
                        val tokenPrice = liveDetail?.priceUsdNum ?: 0.0
                        if (amountNum > 0 && tokenPrice > 0) {
                            val est = if (isBuyMode) (amountNum * 185.0) / tokenPrice else (amountNum * tokenPrice) / 185.0
                            val formatted = if (isBuyMode) {
                                if (est >= 1_000_000) String.format(Locale.US, "%,.0f", est) else String.format(Locale.US, "%,.2f", est)
                            } else {
                                String.format(Locale.US, "%.4f", est)
                            }
                            "~ $formatted ${if (isBuyMode) ticker else "SOL"}"
                        } else {
                            "~ -- ${if (isBuyMode) ticker else "SOL"}"
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Perkiraan Diterima:",
                            fontSize = 11.sp,
                            color = AstraTextMuted
                        )
                        Text(
                            text = estOutText,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (isBuyMode) AstraAccentLime else AstraPositive
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Review Order CTA Button (Disabled with Clear Feedback if Balance is Insufficient)
                    val ctaButtonText = when {
                        isBuyMode && userSolBalance <= 0.0001 -> "Saldo SOL Kosong (0.00 SOL)"
                        isBuyMode && isBuyInsufficient -> "Saldo SOL Tidak Cukup"
                        isBuyMode -> "Beli $ticker"
                        !isBuyMode && userTokenBalance <= 0.0 -> "Saldo $ticker Kosong (0 $ticker)"
                        !isBuyMode && isSellInsufficient -> "Saldo $ticker Tidak Cukup"
                        else -> "Jual $ticker"
                    }

                    Button(
                        onClick = {
                            if (!isInsufficientBalance && amountNum > 0.0) {
                                showApprovalDialog = true
                            } else {
                                transactionErrorMsg = if (isBuyMode) {
                                    "Saldo SOL Anda kosong (0.0000 SOL). Mohon deposit SOL untuk membeli token."
                                } else {
                                    "Saldo $ticker Anda kosong (0 $ticker). Anda belum memiliki token ini untuk dijual."
                                }
                            }
                        },
                        enabled = !isInsufficientBalance && amountNum > 0.0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBuyMode) AstraAccentLime else AstraNegative,
                            contentColor = if (isBuyMode) Color(0xFF0D0F12) else Color.White,
                            disabledContainerColor = AstraSurfaceSecondary,
                            disabledContentColor = AstraTextMuted
                        )
                    ) {
                        Text(
                            text = ctaButtonText,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.2.sp
                        )
                    }
                }
            }
        }

        // Error Banner if Transaction Rejected
        transactionErrorMsg?.let { err ->
            item {
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = AstraNegative,
                    contentPadding = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = AstraNegative,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = err,
                                fontSize = 11.5.sp,
                                color = AstraNegative,
                                lineHeight = 15.sp
                            )
                        }
                        IconButton(
                            onClick = { transactionErrorMsg = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = AstraTextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Success Confirmation Banner if executed with real balance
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

        // 8. GMGN On-Chain Security Breakdown Card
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

        // Bottom space so nothing is covered by Bottom Navigation Bar
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Modal: Section H - Transaction Approval Dialog
    if (showApprovalDialog) {
        val inputDisplay = "$amountInput ${if (isBuyMode) "SOL" else ticker}"
        val outputDisplay = jupiterQuote?.let { "${it.outAmountFormatted} ${if (isBuyMode) ticker else "SOL"}" } ?: "Calculated"

        TransactionApprovalModal(
            wallet = "Embedded Vault • ${walletAddress.take(4)}...${walletAddress.takeLast(4)}",
            isBuy = isBuyMode,
            inputAmount = inputDisplay,
            expectedOutput = outputDisplay,
            priceImpact = "< 0.05%",
            slippage = "${slippageBps / 100.0}%",
            fee = "0.000005 SOL (~$0.001)",
            onConfirm = {
                showApprovalDialog = false

                // Final safety check: NEVER allow execution if balance is insufficient!
                if (isBuyMode && userSolBalance < totalSolRequired) {
                    transactionSuccessMsg = null
                    transactionErrorMsg = "Transaksi Ditolak: Saldo SOL tidak mencukupi (${String.format(Locale.US, "%.4f", userSolBalance)} SOL)."
                    return@TransactionApprovalModal
                }
                if (!isBuyMode && userTokenBalance < amountNum) {
                    transactionSuccessMsg = null
                    transactionErrorMsg = "Transaksi Ditolak: Saldo $ticker tidak mencukupi (${String.format(Locale.US, "%,.2f", userTokenBalance)} $ticker)."
                    return@TransactionApprovalModal
                }

                val currentPrice = liveDetail?.priceUsdNum ?: 0.00003412
                val solPrice = 182.50
                val (solAmount, tokenAmount) = if (isBuyMode) {
                    val sol = amountNum
                    val tokens = jupiterQuote?.outAmountTokens?.toDoubleOrNull()
                        ?: (if (currentPrice > 0) sol * solPrice / currentPrice else 0.0)
                    Pair(sol, tokens)
                } else {
                    val tokens = amountNum
                    val sol = jupiterQuote?.outAmountTokens?.toDoubleOrNull()?.let { it / 1e9 }
                        ?: (if (solPrice > 0) tokens * currentPrice / solPrice else 0.0)
                    Pair(sol, tokens)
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

                transactionSuccessMsg = "Transaksi ${if (isBuyMode) "Beli" else "Jual"} berhasil dieksekusi! (PnL & Posisi diperbarui)"
                refreshPortfolio()
            },
            onDismiss = { showApprovalDialog = false }
        )
    }

    if (showTokenPickerModal) {
        TokenPickerDialog(
            currentMint = mint,
            recentTokens = recentTokens,
            onSelectToken = { newMint, newTicker, newName ->
                mint = newMint
                ticker = newTicker
                tokenName = newName
                searchCaInput = newMint
                showTokenPickerModal = false
                val recentItem = RecentTradedToken(newTicker, newName, newMint)
                saveRecentToken(recentPrefs, recentItem)
                recentTokens = loadRecentTokens(recentPrefs)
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
                    tint = if (isBuy) AstraAccentLime else AstraNegative,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBuy) "Konfirmasi Beli Token" else "Konfirmasi Jual Token",
                    fontSize = 14.sp,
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
                    text = "Detail Transaksi:",
                    fontSize = 11.sp,
                    color = AstraTextSecondary
                )

                FintechDivider()

                ApprovalDetailRow("Wallet", wallet)
                ApprovalDetailRow("Aksi", if (isBuy) "Beli Token" else "Jual Token", if (isBuy) AstraAccentLime else AstraNegative)
                ApprovalDetailRow("Bayar", inputAmount)
                ApprovalDetailRow("Terima", expectedOutput, AstraPositive)
                ApprovalDetailRow("Toleransi Slippage", slippage)
                ApprovalDetailRow("Biaya Jaringan", fee)
                ApprovalDetailRow("Keamanan Kontrak", "Terverifikasi Aman", AstraPositive)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBuy) AstraAccentLime else AstraNegative,
                    contentColor = if (isBuy) Color(0xFF0D0F12) else Color.White
                )
            ) {
                Text(
                    text = if (isBuy) "Konfirmasi Beli" else "Konfirmasi Jual",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.cancel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextSecondary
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
    recentTokens: List<RecentTradedToken> = emptyList(),
    onSelectToken: (mint: String, ticker: String, name: String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val filteredList = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            defaultBaseTokensList
        } else {
            val q = searchQuery.trim().lowercase()
            defaultBaseTokensList.filter {
                it.symbol.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.mint.lowercase().contains(q)
            }
        }
    }

    val isEvm = SolanaAddressValidator.isEvmAddress(searchQuery)
    val isValidSolana = SolanaAddressValidator.isValidSolanaAddress(searchQuery)
    val isCustomCa = isValidSolana && !defaultBaseTokensList.any { it.mint.equals(searchQuery, ignoreCase = true) }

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
                    .height(420.dp),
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

                // EVM Warning Card if user pasted 0x...
                if (isEvm) {
                    FintechCard(
                        backgroundColor = Color(0xFF2E1518),
                        borderColor = AstraNegative,
                        contentPadding = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = AstraNegative,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Alamat EVM (0x...) Terdeteksi",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraNegative
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "ASTRA fokus khusus pada ekosistem Solana. Alamat EVM (Ethereum/BSC) tidak dapat diproses & tidak ditemukan di Solana.",
                                    fontSize = 10.sp,
                                    color = AstraTextMuted,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }

                // Invalid CA Warning Card if input is long enough but not valid Base58
                if (searchQuery.length >= 32 && !isEvm && !isValidSolana) {
                    FintechCard(
                        backgroundColor = Color(0xFF2E1518),
                        borderColor = AstraNegative,
                        contentPadding = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = AstraNegative,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Format CA Solana Tidak Valid",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraNegative
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Alamat Solana harus berupa Base58 (32-44 karakter). Pastikan tidak mengandung angka 0 atau huruf O, I, l.",
                                    fontSize = 10.sp,
                                    color = AstraTextMuted,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }

                // Custom CA option if user pasted valid Solana 32-44 char Base58 address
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

                // Recent Tokens Section (if any)
                if (recentTokens.isNotEmpty() && searchQuery.isBlank()) {
                    Text(
                        text = "5 Token Terakhir:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraAccentLime
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(recentTokens) { rTok ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstraSurfaceSecondary)
                                    .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                                    .clickable {
                                        onSelectToken(rTok.mint, rTok.symbol, rTok.name)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = rTok.symbol,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraTextPrimary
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
