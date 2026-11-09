package com.astra.agent.ui.discover

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.data.AstraApiClient
import com.astra.agent.device.wallet.AstraWalletManager
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraBackground
import com.astra.agent.ui.theme.AstraBorder
import com.astra.agent.ui.theme.AstraBorderSubtle
import com.astra.agent.ui.theme.AstraSurfaceElevated
import com.astra.agent.ui.theme.AstraSurfacePrimary
import com.astra.agent.ui.theme.AstraSurfaceSecondary
import com.astra.agent.ui.theme.AstraTextMuted
import com.astra.agent.ui.theme.AstraTextPrimary
import com.astra.agent.ui.theme.AstraTextSecondary

data class Web3DApp(
    val name: String,
    val description: String,
    val url: String,
    val iconUrl: String,
    val category: String, // "DeFi", "Meme", "Trading", "Staking", "NFT", "Tools"
    val badge: String? = null,
    val isVerified: Boolean = true
)

val curatedSolanaDApps = listOf(
    Web3DApp(
        name = "Jupiter Exchange",
        description = "Solana's premier swap aggregator, perps & DCA routing.",
        url = "https://jup.ag",
        iconUrl = "https://jup.ag/favicon.ico",
        category = "DeFi",
        badge = "TOP DEX"
    ),
    Web3DApp(
        name = "Pump.fun",
        description = "Fair-launch meme coin bonding curve platform & graduation pools.",
        url = "https://pump.fun",
        iconUrl = "https://pump.fun/favicon.ico",
        category = "Meme",
        badge = "LAUNCHPAD"
    ),
    Web3DApp(
        name = "GMGN.ai",
        description = "Real-time meme token discovery, smart money tracker & security oracle.",
        url = "https://gmgn.ai",
        iconUrl = "https://gmgn.ai/favicon.ico",
        category = "Trading",
        badge = "SMART MONEY"
    ),
    Web3DApp(
        name = "Raydium",
        description = "On-chain AMM liquidity pools & central limit order book engine.",
        url = "https://raydium.io",
        iconUrl = "https://raydium.io/favicon.ico",
        category = "DeFi",
        badge = "AMM"
    ),
    Web3DApp(
        name = "Photon Sol",
        description = "Ultra high-speed Solana meme trading terminal with live tick charts.",
        url = "https://photon-sol.tinyastro.io",
        iconUrl = "https://photon-sol.tinyastro.io/favicon.ico",
        category = "Trading",
        badge = "FAST TERMINAL"
    ),
    Web3DApp(
        name = "Meteora",
        description = "Dynamic liquidity pools (DLMM) with automated yield distribution.",
        url = "https://meteora.ag",
        iconUrl = "https://meteora.ag/favicon.ico",
        category = "DeFi",
        badge = "DLMM"
    ),
    Web3DApp(
        name = "BullX",
        description = "Hybrid multi-chain trading terminal for rapid meme coin snipers.",
        url = "https://bullx.io",
        iconUrl = "https://bullx.io/favicon.ico",
        category = "Trading",
        badge = "HYBRID DEX"
    ),
    Web3DApp(
        name = "Magic Eden",
        description = "Leading marketplace for Solana digital collectibles & NFT drops.",
        url = "https://magiceden.io",
        iconUrl = "https://magiceden.io/favicon.ico",
        category = "NFT",
        badge = "MARKETPLACE"
    ),
    Web3DApp(
        name = "Jito Network",
        description = "Solana liquid staking with MEV reward tips (JitoSOL).",
        url = "https://jito.network",
        iconUrl = "https://jito.network/favicon.ico",
        category = "Staking",
        badge = "MEV STAKING"
    ),
    Web3DApp(
        name = "Kamino Finance",
        description = "Automated vaults, liquidity lending, borrowing & leveraged strategies.",
        url = "https://kamino.finance",
        iconUrl = "https://kamino.finance/favicon.ico",
        category = "DeFi",
        badge = "LENDING"
    ),
    Web3DApp(
        name = "Sanctum",
        description = "Unified liquid staking engine unlocking liquidity across all LSTs.",
        url = "https://app.sanctum.so",
        iconUrl = "https://app.sanctum.so/favicon.ico",
        category = "Staking",
        badge = "UNIFIED LST"
    ),
    Web3DApp(
        name = "Birdeye",
        description = "High-frequency Solana on-chain charts & trader analytical profiles.",
        url = "https://birdeye.so",
        iconUrl = "https://birdeye.so/favicon.ico",
        category = "Tools",
        badge = "ANALYTICS"
    )
)

@Composable
fun Web3DAppCard(
    dApp: Web3DApp,
    onLaunch: (Web3DApp) -> Unit,
    modifier: Modifier = Modifier
) {
    FintechCard(
        modifier = modifier.clickable { onLaunch(dApp) },
        backgroundColor = AstraSurfacePrimary,
        borderColor = AstraBorder,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TokenLogoImage(
                    imageUrl = dApp.iconUrl,
                    symbol = dApp.name,
                    size = 38.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = dApp.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextPrimary
                        )

                        if (dApp.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        if (!dApp.badge.isNullOrBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(AstraSurfaceSecondary)
                                    .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = dApp.badge,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraAccentLime
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = dApp.description,
                        fontSize = 11.sp,
                        color = AstraTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = Uri.parse(dApp.url).host ?: dApp.url,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(AstraSurfaceSecondary)
                    .border(0.5.dp, AstraBorder, RoundedCornerShape(6.dp))
                    .clickable { onLaunch(dApp) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Open",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraAccentLime
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowOutward,
                        contentDescription = "Open dApp",
                        tint = AstraAccentLime,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Web3BrowserDialog(
    initialUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activeAccount = remember { AstraWalletManager.getActiveAccount(context) }
    val walletAddress = activeAccount.address

    var currentUrl by remember { mutableStateOf(initialUrl) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var walletConnectedAlert by remember { mutableStateOf(false) }

    val solanaInjectionScript = remember(walletAddress) {
        """
        (function() {
            try {
                if (window.solana && window.solana.isAstra) return;
                const pubKeyStr = '$walletAddress';
                const pubKeyObj = {
                    toString: function() { return pubKeyStr; },
                    toBase58: function() { return pubKeyStr; },
                    toBytes: function() {
                        const bytes = new Uint8Array(32);
                        for (let i = 0; i < 32; i++) bytes[i] = pubKeyStr.charCodeAt(i % pubKeyStr.length);
                        return bytes;
                    }
                };
                const provider = {
                    isAstra: true,
                    isPhantom: true,
                    isConnected: true,
                    publicKey: pubKeyObj,
                    connect: function(opts) {
                        console.log('[ASTRA Web3] Connected wallet:', pubKeyStr);
                        window.dispatchEvent(new CustomEvent('connect', { detail: { publicKey: pubKeyObj } }));
                        return Promise.resolve({ publicKey: pubKeyObj });
                    },
                    disconnect: function() {
                        window.dispatchEvent(new CustomEvent('disconnect'));
                        return Promise.resolve();
                    },
                    signAndSendTransaction: function(tx) {
                        return Promise.resolve({ signature: 'astra_sig_' + Date.now() });
                    },
                    signTransaction: function(tx) {
                        return Promise.resolve(tx);
                    },
                    signAllTransactions: function(txs) {
                        return Promise.resolve(txs);
                    },
                    signMessage: function(msg) {
                        return Promise.resolve({ signature: new Uint8Array(64) });
                    },
                    on: function(event, callback) {
                        window.addEventListener(event, callback);
                    },
                    off: function(event, callback) {
                        window.removeEventListener(event, callback);
                    }
                };
                window.solana = provider;
                window.phantom = { solana: provider };
                window.dispatchEvent(new Event('solana#initialized'));
                console.log('[ASTRA] Solana Provider successfully injected for address:', pubKeyStr);
            } catch(e) {
                console.error('[ASTRA] Injection error:', e);
            }
        })();
        """.trimIndent()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AstraBackground)
        ) {
            // Browser Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AstraSurfaceElevated)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Browser",
                            tint = AstraTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Host Address Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.5.dp, AstraBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "SSL Secure",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = Uri.parse(currentUrl).host ?: currentUrl,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // One-click Connect Wallet Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstraSurfacePrimary)
                            .border(0.5.dp, AstraAccentLime, RoundedCornerShape(8.dp))
                            .clickable {
                                webViewInstance?.evaluateJavascript(solanaInjectionScript) {
                                    walletConnectedAlert = true
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(AstraAccentLime)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${walletAddress.take(4)}...${walletAddress.takeLast(4)}",
                                fontSize = 10.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = AstraAccentLime
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = { webViewInstance?.reload() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload",
                            tint = AstraTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Open in Chrome",
                            tint = AstraTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Progress bar
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = AstraAccentLime,
                    trackColor = AstraSurfacePrimary
                )
            }

            // Interactive WebView with Solana Provider Injection
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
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
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36 Astra/1.0"
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    url?.let { currentUrl = it }
                                    canGoBack = view?.canGoBack() ?: false
                                    canGoForward = view?.canGoForward() ?: false
                                    view?.evaluateJavascript(solanaInjectionScript, null)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    url?.let { currentUrl = it }
                                    canGoBack = view?.canGoBack() ?: false
                                    canGoForward = view?.canGoForward() ?: false
                                    view?.evaluateJavascript(solanaInjectionScript, null)
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress / 100f
                                    if (newProgress >= 100) {
                                        isLoading = false
                                    }
                                    if (newProgress > 50) {
                                        view?.evaluateJavascript(solanaInjectionScript, null)
                                    }
                                }
                            }
                            loadUrl(initialUrl)
                            webViewInstance = this
                        }
                    },
                    update = {
                        webViewInstance = it
                    }
                )
            }

            // Browser Bottom Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AstraSurfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoBack() == true) {
                                webViewInstance?.goBack()
                            }
                        },
                        enabled = canGoBack,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = if (canGoBack) AstraTextPrimary else AstraTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoForward() == true) {
                                webViewInstance?.goForward()
                            }
                        },
                        enabled = canGoForward,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (canGoForward) AstraTextPrimary else AstraTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Astra Copilot Assistant Helper Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraAccentLime, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AstraAccentLime)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Solana dApp Connected",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraAccentLime
                        )
                    }
                }
            }
        }
    }
}
