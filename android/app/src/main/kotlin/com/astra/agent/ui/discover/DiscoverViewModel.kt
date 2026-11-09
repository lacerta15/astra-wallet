package com.astra.agent.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.LiveMarketToken
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

data class DiscoverUiState(
    val tokens: List<LiveMarketToken> = emptyList(),
    val smartMoneyEvents: List<SmartMoneyActivityItem> = emptyList(),
    val isLoading: Boolean = false,
    val isSilentRefreshing: Boolean = false,
    val isAutoRefreshEnabled: Boolean = true,
    val lastRefreshedEpoch: Long = System.currentTimeMillis(),
    val searchQuery: String = "",
    val selectedFilter: String = "Trending",
    val isCaTokenDetected: Boolean = false,
    val errorMessage: String? = null,
)

@OptIn(FlowPreview::class)
class DiscoverViewModel(
    private val apiClient: AstraApiClient = AstraApiClient()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var activeSearchJob: Job? = null
    private var autoRefreshJob: Job? = null

    init {
        loadLiveTokens("Trending")
        loadSmartMoneyFallback()
        startAutoRefreshLoop()

        searchQueryFlow
            .debounce(500)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.isNotBlank()) {
                    loadLiveTokens(query)
                } else {
                    loadLiveTokens(_uiState.value.selectedFilter)
                }
            }
            .launchIn(viewModelScope)
    }

    fun startAutoRefreshLoop() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(7_000)
                val state = _uiState.value
                if (state.isAutoRefreshEnabled && state.searchQuery.isBlank() && state.selectedFilter != "Smart Money") {
                    refreshSilently(state.selectedFilter)
                }
            }
        }
    }

    private suspend fun refreshSilently(filter: String) {
        _uiState.update { it.copy(isSilentRefreshing = true) }
        val result = apiClient.fetchLiveSolanaPairs(filter)
        result.onSuccess { liveTokens ->
            if (liveTokens.isNotEmpty()) {
                _uiState.update { current ->
                    current.copy(
                        tokens = liveTokens,
                        isSilentRefreshing = false,
                        lastRefreshedEpoch = System.currentTimeMillis()
                    )
                }
            } else {
                _uiState.update { it.copy(isSilentRefreshing = false) }
            }
        }.onFailure {
            _uiState.update { it.copy(isSilentRefreshing = false) }
        }
    }

    fun toggleAutoRefresh() {
        val next = !_uiState.value.isAutoRefreshEnabled
        _uiState.update { it.copy(isAutoRefreshEnabled = next) }
        if (next) {
            startAutoRefreshLoop()
        } else {
            autoRefreshJob?.cancel()
            autoRefreshJob = null
        }
    }

    fun loadLiveTokens(query: String = "Trending") {
        val cleanQuery = query.trim()
        val isCa = isSolanaContractAddress(cleanQuery)

        activeSearchJob?.cancel()
        activeSearchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isCaTokenDetected = isCa, errorMessage = null) }

            val result = if (isCa) {
                apiClient.fetchTokenByContractAddress(cleanQuery)
            } else {
                apiClient.fetchLiveSolanaPairs(cleanQuery)
            }

            result.onSuccess { liveTokens ->
                _uiState.update { current ->
                    current.copy(
                        tokens = if (liveTokens.isNotEmpty()) liveTokens else current.tokens,
                        isLoading = false,
                        errorMessage = if (liveTokens.isEmpty()) "No active pairs found for '$cleanQuery'" else null
                    )
                }
            }.onFailure { error ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to connect to DexScreener API"
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchQueryFlow.value = newQuery
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        if (filter != "Smart Money") {
            loadLiveTokens(filter)
        }
    }

    private fun isSolanaContractAddress(input: String): Boolean {
        val clean = input.trim()
        return clean.length in 32..44 && !clean.contains(" ") && clean.all { it.isLetterOrDigit() }
    }

    private fun loadSmartMoneyFallback() {
        val fallback = listOf(
            SmartMoneyActivityItem(
                signature = "5mN9kX4pQz8v...bonk1",
                walletLabel = "Alpha Whale #1",
                walletAddress = "5Q54...8K9L",
                tier = "WHALE",
                winRate = "78% WR",
                pnl7d = "+482.5%",
                type = "BUY",
                tokenTicker = "BONK",
                tokenName = "Bonk",
                tokenMint = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
                amountSol = "45.0 SOL",
                tokenAmount = "1.32B BONK",
                priceUsd = "$0.0000214",
                imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263.png",
                timeAgo = "Just now"
            ),
            SmartMoneyActivityItem(
                signature = "4vW2Lp8xYz...wif2",
                walletLabel = "Solana KOL Alpha",
                walletAddress = "DfMx...7u4Q",
                tier = "KOL",
                winRate = "84% WR",
                pnl7d = "+620.0%",
                type = "BUY",
                tokenTicker = "WIF",
                tokenName = "dogwifhat",
                tokenMint = "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
                amountSol = "80.0 SOL",
                tokenAmount = "5,887 WIF",
                priceUsd = "$2.48",
                imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm.png",
                timeAgo = "2m ago"
            ),
            SmartMoneyActivityItem(
                signature = "3xP8qA1z...pop3",
                walletLabel = "Raydium Sniper #3",
                walletAddress = "9xLp...2mQz",
                tier = "SNIPER",
                winRate = "71% WR",
                pnl7d = "+340.2%",
                type = "BUY",
                tokenTicker = "POPCAT",
                tokenName = "Popcat",
                tokenMint = "7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr",
                amountSol = "28.5 SOL",
                tokenAmount = "19,250 POPCAT",
                priceUsd = "$1.32",
                imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr.png",
                timeAgo = "7m ago"
            ),
            SmartMoneyActivityItem(
                signature = "2kR5vL9m...trump4",
                walletLabel = "Pump.fun Insider #7",
                walletAddress = "H8kG...5vWx",
                tier = "INSIDER",
                winRate = "91% WR",
                pnl7d = "+1,420%",
                type = "BUY",
                tokenTicker = "TRUMP",
                tokenName = "Official Trump",
                tokenMint = "6p6xgHyF7AeQHyQTHp05GQkydprApbfg283zmErBpump",
                amountSol = "50.0 SOL",
                tokenAmount = "520 TRUMP",
                priceUsd = "$17.50",
                imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/6p6xgHyF7AeQHyQTHp05GQkydprApbfg283zmErBpump.png",
                timeAgo = "12m ago"
            ),
            SmartMoneyActivityItem(
                signature = "7tY4bN8x...coge5",
                walletLabel = "Meme Momentum Fund",
                walletAddress = "7vPn...4rJk",
                tier = "KOL",
                winRate = "79% WR",
                pnl7d = "+510.0%",
                type = "BUY",
                tokenTicker = "COGE",
                tokenName = "COGE COIN",
                tokenMint = "8UQdy5sHMVWUWSHeA5B3ZuuAVNumjSLPXdf19MXcpump",
                amountSol = "32.0 SOL",
                tokenAmount = "2.18M COGE",
                priceUsd = "$0.00268",
                imageUrl = "https://dd.dexscreener.com/ds-data/tokens/solana/8UQdy5sHMVWUWSHeA5B3ZuuAVNumjSLPXdf19MXcpump.png",
                timeAgo = "19m ago"
            )
        )
        _uiState.update { it.copy(smartMoneyEvents = fallback) }
    }

    override fun onCleared() {
        super.onCleared()
        autoRefreshJob?.cancel()
    }
}
