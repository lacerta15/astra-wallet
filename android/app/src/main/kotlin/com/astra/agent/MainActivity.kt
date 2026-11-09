package com.astra.agent

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.astra.agent.core.i18n.LanguageManager
import com.astra.agent.core.i18n.LocalAstraLanguage
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.device.wallet.AstraWalletManager
import com.astra.agent.ui.chat.AgentChatScreen
import com.astra.agent.ui.chat.AgentChatViewModel
import com.astra.agent.ui.discover.DiscoverScreen
import com.astra.agent.ui.home.HomeScreen
import com.astra.agent.ui.home.HomeViewModel
import com.astra.agent.ui.navigation.AstraBottomBar
import com.astra.agent.ui.navigation.AstraDestination
import com.astra.agent.ui.onboarding.WalletOnboardingScreen
import com.astra.agent.ui.security.SecurityCenterScreen
import com.astra.agent.ui.security.SecurityViewModel
import com.astra.agent.ui.splash.AstraBootSplash
import com.astra.agent.ui.theme.ASTRATheme
import com.astra.agent.ui.theme.AstraSurface
import com.astra.agent.ui.trade.TradeTerminalScreen
import com.astra.agent.ui.wallet.WalletAssetsScreen

class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = application as AstraApplication
                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(
                    sessionManager = app.sessionManager,
                    apiClient = app.apiClient,
                    wsClient = app.webSocketClient
                ) as T
            }
        }
    }

    private val chatViewModel: AgentChatViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = application as AstraApplication
                @Suppress("UNCHECKED_CAST")
                return AgentChatViewModel(
                    sessionManager = app.sessionManager,
                    apiClient = app.apiClient
                ) as T
            }
        }
    }

    private val securityViewModel: SecurityViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = application as AstraApplication
                @Suppress("UNCHECKED_CAST")
                return SecurityViewModel(
                    sessionManager = app.sessionManager,
                    apiClient = app.apiClient
                ) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // OWASP MASVS-PRIVACY-1: Enforce FLAG_SECURE on Window in release builds to prevent
        // screen sniffing, recording, and thumbnail leaks of financial balances and private keys.
        val isDebuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!isDebuggable) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }
        // OWASP MSTG-PLATFORM-9: Prevent Tapjacking / Overlay Attacks by rejecting obscured touches
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge()
        setContent {
            val currentLang by LanguageManager.currentLanguage.collectAsState()
            val currentStrings by LanguageManager.currentStrings.collectAsState()

            CompositionLocalProvider(
                LocalAstraLanguage provides currentLang,
                LocalAstraStrings provides currentStrings
            ) {
                ASTRATheme {
                    var showBootSplash by remember { mutableStateOf(true) }
                    val app = application as AstraApplication
                    val isPaired = remember { app.sessionManager.getPairing().isPaired }
                    val deviceName = remember { app.sessionManager.getDeviceName() }
                    var isWalletReady by remember { mutableStateOf(AstraWalletManager.isWalletInitialized(app)) }

                    Crossfade(
                        targetState = showBootSplash,
                        animationSpec = tween(500),
                        label = "BootToMainCrossfade"
                    ) { isSplash ->
                        if (isSplash) {
                            AstraBootSplash(
                                onEnterTerminal = { showBootSplash = false },
                                isPaired = isPaired,
                                deviceName = deviceName
                            )
                        } else if (!isWalletReady) {
                            WalletOnboardingScreen(
                                onWalletReady = { _ ->
                                    isWalletReady = true
                                }
                            )
                        } else {
                            AstraMainContainer(
                                homeViewModel = homeViewModel,
                                chatViewModel = chatViewModel,
                                securityViewModel = securityViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AstraMainContainer(
    homeViewModel: HomeViewModel,
    chatViewModel: AgentChatViewModel,
    securityViewModel: SecurityViewModel,
) {
    var currentDestination by remember { mutableStateOf(AstraDestination.HOME) }

    // Selected token state passed from Discover to Trade
    var tradeTicker by remember { mutableStateOf("BONK") }
    var tradeName by remember { mutableStateOf("Bonk") }
    var tradeMint by remember { mutableStateOf("DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263") }

    var showSecurityCenter by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AstraSurface,
        bottomBar = {
            AstraBottomBar(
                currentDestination = currentDestination,
                onNavigate = { 
                    currentDestination = it
                    showSecurityCenter = false
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AstraSurface)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentDestination) {
                AstraDestination.HOME -> {
                    HomeScreen(
                        viewModel = homeViewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding()),
                        onNavigateToTrade = { currentDestination = AstraDestination.TRADE },
                        onNavigateToAgent = { currentDestination = AstraDestination.AGENT },
                        onNavigateToWallet = { currentDestination = AstraDestination.WALLET },
                        onNavigateToTradeWithToken = { ticker, name, mint ->
                            tradeTicker = ticker
                            tradeName = name
                            tradeMint = mint
                            currentDestination = AstraDestination.TRADE
                        }
                    )
                }

                AstraDestination.TRADE -> {
                    TradeTerminalScreen(
                        initialTicker = tradeTicker,
                        initialName = tradeName,
                        initialMint = tradeMint,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    )
                }

                AstraDestination.DISCOVER -> {
                    DiscoverScreen(
                        onSelectToken = { token ->
                            tradeTicker = token.ticker
                            tradeName = token.name
                            tradeMint = token.mint
                            currentDestination = AstraDestination.TRADE
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    )
                }

                AstraDestination.AGENT -> {
                    AgentChatScreen(
                        viewModel = chatViewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    )
                }

                AstraDestination.WALLET -> {
                    if (showSecurityCenter) {
                        BackHandler {
                            showSecurityCenter = false
                        }
                        SecurityCenterScreen(
                            viewModel = securityViewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        )
                    } else {
                        WalletAssetsScreen(
                            onNavigateToTrade = { currentDestination = AstraDestination.TRADE },
                            onOpenSecurity = { showSecurityCenter = true },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        )
                    }
                }
            }
        }
    }
}
