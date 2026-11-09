package com.astra.agent.core.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flag: String
) {
    EN("en", "English", "English", "🇺🇸"),
    ZH("zh", "Chinese", "中文", "🇨🇳"),
    ID("id", "Indonesian", "Bahasa Indonesia", "🇮🇩");

    companion object {
        fun fromCode(code: String): AppLanguage =
            values().firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

interface AstraStrings {
    // Navigation
    val navWallet: String
    val navMarkets: String
    val navTrade: String
    val navCopilot: String
    val navSecurity: String

    // General
    val confirm: String
    val cancel: String
    val close: String
    val copy: String
    val copied: String
    val liveStatus: String
    val pausedStatus: String
    val refresh: String
    val search: String

    // Home / Wallet
    val totalBalance: String
    val availableSol: String
    val quickSend: String
    val quickReceive: String
    val quickSwap: String
    val quickBuy: String
    val tabAssets: String
    val tabActivity: String
    val noRecentActivity: String
    val hardwareVault: String
    val phantomMobile: String
    val todayChange: String

    // Market / Discover
    val marketScannerTitle: String
    val marketScannerSubtitle: String
    val web3DirectoryTitle: String
    val web3DirectorySubtitle: String
    val searchTokenPlaceholder: String
    val filterTrending: String
    val filterNewPairs: String
    val filterVolumeSpike: String
    val filterPumpFun: String
    val filterSmartMoney: String
    val colToken: String
    val colPrice24h: String
    val copyTrade: String
    val auditContract: String
    val solscanExplorer: String
    val winRate: String
    val pnl7d: String
    val smartMoneyFeedSubtitle: String

    // Web3 Directory & Browser
    val searchDAppPlaceholder: String
    val openDApp: String
    val verifiedBadge: String
    val launchButton: String
    val sslSecure: String
    val web3CopilotReady: String

    // Trade Terminal
    val tradeTerminalTitle: String
    val payLabel: String
    val receiveLabel: String
    val slippageTolerance: String
    val priceImpact: String
    val networkFee: String
    val executeSwap: String
    val estimatedOutput: String
    val insufficientBalance: String

    // Copilot / Agent
    val agentTerminalTitle: String
    val agentSubtitle: String
    val agentPlaceholder: String
    val promptAuditToken: String
    val promptSwapSol: String
    val promptScanSpike: String
    val promptWhaleTrack: String
    val promptOpenWhatsapp: String
    val agentReadyMessage: String
    val modeCopilotChat: String
    val modeAutonomousAgent: String
    val autonomousStatusRunning: String
    val autonomousStatusIdle: String
    val autonomousPromptLabel: String
    val autonomousPromptPlaceholder: String
    val btnStartAgent: String
    val btnStopAgent: String
    val activePositionsTitle: String
    val agentLiveLogsTitle: String
    val closePositionNow: String
    val presetSniperLabel: String
    val presetWhaleLabel: String
    val presetDipLabel: String

    // Security & Settings
    val securityTitle: String
    val securitySubtitle: String
    val emergencyKillSwitch: String
    val killSwitchNormalDesc: String
    val killSwitchFrozenDesc: String
    val financialLimits: String
    val connectedWallets: String
    val automationRules: String
    val osPermissions: String
    val languageConfigTitle: String
    val languageConfigSubtitle: String
    val singleOrderLimit: String
    val dailyCumulativeCap: String
    val maxSlippageCeiling: String
    val biometricAuthRequired: String
    val embeddedVaultSubtitle: String
    val mobileWalletSubtitle: String
    val solflareWatcherSubtitle: String
    val statusActive: String
    val statusStandby: String
    val statusDisconnected: String
    val activeCountSuffix: String
    val rule1Name: String
    val rule1Condition: String
    val rule1Action: String
    val rule2Name: String
    val rule2Condition: String
    val rule2Action: String
    val accessibilityServiceTitle: String
    val accessibilityServiceDesc: String
    val notificationListenerTitle: String
    val notificationListenerDesc: String
    val btnEnable: String
    val receiveSolanaTitle: String
    val yourSolanaAddress: String
    val sendSolanaTitle: String
    val recipientAddressLabel: String
    val amountSolLabel: String
    val routingPriceImpact: String
    val mintAuthority: String
    val freezeAuthority: String
    val top10Holders: String
    val liquidityStatus: String
    val revokedSafe: String
    val liquidityBurnedLocked: String
    val triggerPrefix: String
    val actionPrefix: String
    val modePrefix: String
    val requiredForThreshold: String
    val manualApproval: String
    val autonomousMonitor: String
    val statusArmed: String
    val statusScanning: String
    val copyCa: String
    val txApprovalTitle: String
    val txConfirmedMsg: String
    val onChainSecurityTitle: String
    val priceActionTitle: String
    val buys24hLabel: String
    val sells24hLabel: String
    val availableBalanceLabel: String
    val btnConfig: String
    val configRiskLimitsTitle: String
    val configRiskLimitsSubtitle: String
    val saveChanges: String
    val biometricRequiredPrefix: String
    val onboardingWelcomeTitle: String
    val onboardingWelcomeSubtitle: String
    val btnCreateWallet: String
    val btnCreateWalletDesc: String
    val btnImportWallet: String
    val btnImportWalletDesc: String
    val recoveryPhraseTitle: String
    val recoveryPhraseWarning: String
    val btnCopyPhrase: String
    val phraseCopied: String
    val checkboxSavedPhrase: String
    val btnCompleteSetup: String
    val tabMnemonic: String
    val tabPrivateKey: String
    val inputPhrasePlaceholder: String
    val inputKeyPlaceholder: String
    val btnRestoreWallet: String
    val invalidMnemonicError: String
    val invalidKeyError: String
    val demoQuickstart: String

    // AI Provider Hub & Multi-Model
    val aiModelActive: String
    val aiSwitchModel: String
    val aiProviderHubTitle: String
    val aiProviderHubSubtitle: String
    val aiConnected: String
    val aiNotConnected: String
    val aiConnectOAuth: String
    val aiConnectApiKey: String
    val aiConnect9Router: String
    val aiConnectOpenRouter: String
    val aiSelectActiveModel: String
    val aiProviderGoogle: String
    val aiProviderOpenAI: String
    val aiProviderClaude: String
    val aiProvider9Router: String
    val aiProviderOpenRouter: String
    val aiModelFastDesc: String
    val aiModelReasoningDesc: String
    val aiModelDeFiDesc: String
    val aiModelGeneralDesc: String
    val aiOAuthNotice: String
    val aiSavedSuccess: String
}

object EnglishStrings : AstraStrings {
    override val navWallet = "Wallet"
    override val navMarkets = "Markets"
    override val navTrade = "Trade"
    override val navCopilot = "AI Agent"
    override val navSecurity = "Security"

    override val confirm = "Confirm"
    override val cancel = "Cancel"
    override val close = "Close"
    override val copy = "Copy"
    override val copied = "Copied to clipboard"
    override val liveStatus = "LIVE 7s"
    override val pausedStatus = "PAUSED"
    override val refresh = "Refresh"
    override val search = "Search"

    override val totalBalance = "PORTFOLIO BALANCE"
    override val availableSol = "Available SOL"
    override val quickSend = "Send"
    override val quickReceive = "Receive"
    override val quickSwap = "Swap"
    override val quickBuy = "Buy"
    override val tabAssets = "Tokens & Assets"
    override val tabActivity = "Recent Activity"
    override val noRecentActivity = "No recent transactions found"
    override val hardwareVault = "StrongBox TEE Hardware Key"
    override val phantomMobile = "Mobile Wallet Adapter (MWA)"
    override val todayChange = "Today"

    override val marketScannerTitle = "MARKET SCANNER"
    override val marketScannerSubtitle = "Solana Meme Tokens • DexScreener Live"
    override val web3DirectoryTitle = "WEB3 DIRECTORY"
    override val web3DirectorySubtitle = "Curated Solana Ecosystem & Browser"
    override val searchTokenPlaceholder = "Search token or paste Solana mint CA..."
    override val filterTrending = "Trending"
    override val filterNewPairs = "New Pairs"
    override val filterVolumeSpike = "Volume Spike"
    override val filterPumpFun = "Pump.fun"
    override val filterSmartMoney = "Smart Money"
    override val colToken = "TOKEN"
    override val colPrice24h = "PRICE / 24H"
    override val copyTrade = "Copy Trade"
    override val auditContract = "Audit CA"
    override val solscanExplorer = "Solscan"
    override val winRate = "WR"
    override val pnl7d = "7D PnL"
    override val smartMoneyFeedSubtitle = "Top Solana Whale & KOL On-Chain Inflow"

    override val searchDAppPlaceholder = "Enter URL (e.g. jup.ag, pump.fun) or search..."
    override val openDApp = "Open"
    override val verifiedBadge = "VERIFIED"
    override val launchButton = "GO"
    override val sslSecure = "SSL Secure"
    override val web3CopilotReady = "ASTRA Web3 Copilot Ready"

    override val tradeTerminalTitle = "SOLANA TRADE TERMINAL"
    override val payLabel = "YOU PAY"
    override val receiveLabel = "YOU RECEIVE (EST)"
    override val slippageTolerance = "Slippage Tolerance"
    override val priceImpact = "Price Impact"
    override val networkFee = "Network Fee"
    override val executeSwap = "EXECUTE SWAP"
    override val estimatedOutput = "Est. Output"
    override val insufficientBalance = "Insufficient SOL Balance"

    override val agentTerminalTitle = "AGENT TERMINAL"
    override val agentSubtitle = "DSI Engine • Autonomous Financial Copilot"
    override val agentPlaceholder = "Enter prompt (e.g. 'Audit Token CA', 'Swap 0.5 SOL')..."
    override val promptAuditToken = "Audit Token CA"
    override val promptSwapSol = "Swap 0.5 SOL"
    override val promptScanSpike = "Scan Meme Spike"
    override val promptWhaleTrack = "Track Whales"
    override val promptOpenWhatsapp = "Buka WhatsApp"
    override val agentReadyMessage = "ASTRA Autonomous Agent initialized with DSI model. Ready to execute Solana trades, scan market liquidity, and run automated commands without manual clicking."
    override val modeCopilotChat = "Copilot (Chat)"
    override val modeAutonomousAgent = "Autonomous Agent"
    override val autonomousStatusRunning = "AUTONOMOUS TRADING LOOP ACTIVE"
    override val autonomousStatusIdle = "AUTONOMOUS TRADING LOOP IDLE"
    override val autonomousPromptLabel = "SINGLE-PROMPT TRADING GOAL"
    override val autonomousPromptPlaceholder = "e.g. Scan DexScreener meme tokens with Liquidity > $20k, buy 0.2 SOL, TP +30%, SL -10%..."
    override val btnStartAgent = "LAUNCH AUTONOMOUS LOOP"
    override val btnStopAgent = "STOP AGENT"
    override val activePositionsTitle = "ACTIVE TRACKED POSITIONS"
    override val agentLiveLogsTitle = "LIVE DECISION ENGINE LOGS"
    override val closePositionNow = "Close"
    override val presetSniperLabel = "Meme Sniper (TP +30% / SL -10%)"
    override val presetWhaleLabel = "Whale Mirror Trader"
    override val presetDipLabel = "SOL Dip Accumulator"

    override val securityTitle = "SECURITY & RISK GOVERNANCE"
    override val securitySubtitle = "Policy Enforcement & Hardware Key Management"
    override val emergencyKillSwitch = "EMERGENCY KILL SWITCH"
    override val killSwitchNormalDesc = "Immediately halt all automated orders, DEX swaps, and signers."
    override val killSwitchFrozenDesc = "All trading and automated signatures are completely frozen."
    override val financialLimits = "ON-CHAIN FINANCIAL LIMITS"
    override val connectedWallets = "CONNECTED WALLET ENCLAVES"
    override val automationRules = "ACTIVE AUTOMATION RULES"
    override val osPermissions = "ANDROID OS PERMISSION GOVERNANCE"
    override val languageConfigTitle = "LANGUAGE CONFIGURATION"
    override val languageConfigSubtitle = "Select preferred UI and Agent response language"
    override val singleOrderLimit = "Single Order Max Size"
    override val dailyCumulativeCap = "24h Cumulative Cap"
    override val maxSlippageCeiling = "Maximum Slippage Ceiling"
    override val biometricAuthRequired = "Biometric / PIN Re-auth"
    override val embeddedVaultSubtitle = "StrongBox TEE Hardware Keystore"
    override val mobileWalletSubtitle = "Mobile Wallet Adapter (MWA)"
    override val solflareWatcherSubtitle = "External Watcher"
    override val statusActive = "Active"
    override val statusStandby = "Standby"
    override val statusDisconnected = "Disconnected"
    override val activeCountSuffix = "Active"
    override val rule1Name = "Stop-Loss Protection (BONK)"
    override val rule1Condition = "Price drops > 15.0% in 1h"
    override val rule1Action = "Market Swap to USDC"
    override val rule2Name = "Meme Volume Spike Detector"
    override val rule2Condition = "Volume spike > 50% in 5m"
    override val rule2Action = "Send Alert & Audit CA"
    override val accessibilityServiceTitle = "Accessibility Service"
    override val accessibilityServiceDesc = "Permits AI copilot to inspect screen and automate actions"
    override val notificationListenerTitle = "Notification Listener"
    override val notificationListenerDesc = "Permits AI to read sanitized incoming alerts (OTP protected)"
    override val btnEnable = "Enable"
    override val receiveSolanaTitle = "RECEIVE SOLANA"
    override val yourSolanaAddress = "Your Solana Address:"
    override val sendSolanaTitle = "SEND SOLANA"
    override val recipientAddressLabel = "Recipient Address (Solana Base58)"
    override val amountSolLabel = "Amount (SOL)"
    override val routingPriceImpact = "Routing / Price Impact"
    override val mintAuthority = "Mint Authority"
    override val freezeAuthority = "Freeze Authority"
    override val top10Holders = "Top 10 Holders"
    override val liquidityStatus = "Liquidity Status"
    override val revokedSafe = "REVOKED (SAFE)"
    override val liquidityBurnedLocked = "100% BURNED / LOCKED"
    override val triggerPrefix = "Trigger: "
    override val actionPrefix = "Action: "
    override val modePrefix = "Mode: "
    override val requiredForThreshold = "Required for > 0.50 SOL"
    override val manualApproval = "Manual Approval"
    override val autonomousMonitor = "Autonomous Monitor"
    override val statusArmed = "ARMED"
    override val statusScanning = "SCANNING"
    override val copyCa = "COPY CA"
    override val txApprovalTitle = "AUTHORIZE TRANSACTION"
    override val txConfirmedMsg = "Transaction confirmed & broadcasted! Signature: 4sL9...8kMz"
    override val onChainSecurityTitle = "ON-CHAIN SECURITY METRICS (GMGN)"
    override val priceActionTitle = "PRICE ACTION & DEPTH"
    override val buys24hLabel = "24h Buys: "
    override val sells24hLabel = "24h Sells: "
    override val availableBalanceLabel = "Available: "
    override val btnConfig = "CONFIGURE"
    override val configRiskLimitsTitle = "CONFIGURE RISK LIMITS"
    override val configRiskLimitsSubtitle = "Set autonomous trading ceilings & hardware vault safeguards"
    override val saveChanges = "SAVE CHANGES"
    override val biometricRequiredPrefix = "Required for"
    override val onboardingWelcomeTitle = "ASTRA SOLANA VAULT"
    override val onboardingWelcomeSubtitle = "Autonomous AI Trading Agent & Non-Custodial Vault"
    override val btnCreateWallet = "CREATE NEW WALLET"
    override val btnCreateWalletDesc = "Generate a fresh 12-word recovery phrase secured by StrongBox TEE."
    override val btnImportWallet = "IMPORT EXISTING WALLET"
    override val btnImportWalletDesc = "Restore using 12/24-word secret recovery phrase or private key."
    override val recoveryPhraseTitle = "SECRET RECOVERY PHRASE"
    override val recoveryPhraseWarning = "Write down these 12 words in order. Never share them with anyone, including ASTRA."
    override val btnCopyPhrase = "COPY 12 WORDS"
    override val phraseCopied = "Copied to clipboard"
    override val checkboxSavedPhrase = "I have safely backed up my 12 recovery words"
    override val btnCompleteSetup = "LAUNCH TRADING TERMINAL"
    override val tabMnemonic = "Recovery Phrase"
    override val tabPrivateKey = "Private Key (Base58)"
    override val inputPhrasePlaceholder = "Enter 12 or 24 words separated by space..."
    override val inputKeyPlaceholder = "Paste Solana private key (Base58 string)..."
    override val btnRestoreWallet = "RESTORE WALLET"
    override val invalidMnemonicError = "Please enter a valid 12 or 24-word phrase"
    override val invalidKeyError = "Invalid Solana private key length or format"
    override val demoQuickstart = "Explore in Demo Mode (Preview)"

    // AI Provider Hub & Multi-Model
    override val aiModelActive = "Active Model"
    override val aiSwitchModel = "Switch Model"
    override val aiProviderHubTitle = "AI Agent Provider Hub"
    override val aiProviderHubSubtitle = "Connect Google, ChatGPT, Claude & 9Router per wallet"
    override val aiConnected = "Connected"
    override val aiNotConnected = "Not Connected"
    override val aiConnectOAuth = "Sign in with Google (OAuth)"
    override val aiConnectApiKey = "Connect API Key"
    override val aiConnect9Router = "Connect 9Router Gateway"
    override val aiConnectOpenRouter = "Connect OpenRouter (OAuth)"
    override val aiSelectActiveModel = "Select Model for this Wallet"
    override val aiProviderGoogle = "Google Gemini"
    override val aiProviderOpenAI = "OpenAI (ChatGPT)"
    override val aiProviderClaude = "Anthropic Claude"
    override val aiProvider9Router = "9Router Private Gateway"
    override val aiProviderOpenRouter = "OpenRouter Multi-Model"
    override val aiModelFastDesc = "Ultra-fast response for market scanning"
    override val aiModelReasoningDesc = "Deep reasoning & smart contract audit"
    override val aiModelDeFiDesc = "Specialized DeFi & on-chain trading signals"
    override val aiModelGeneralDesc = "Balanced intelligence for general copilot tasks"
    override val aiOAuthNotice = "OAuth tokens & API keys are encrypted in StrongBox hardware keystore."
    override val aiSavedSuccess = "AI configuration saved successfully."
}

object ChineseStrings : AstraStrings {
    override val navWallet = "钱包"
    override val navMarkets = "行情"
    override val navTrade = "交易"
    override val navCopilot = "AI 智能体"
    override val navSecurity = "安全"

    override val confirm = "确认"
    override val cancel = "取消"
    override val close = "关闭"
    override val copy = "复制"
    override val copied = "已复制到剪贴板"
    override val liveStatus = "实时 7秒"
    override val pausedStatus = "已暂停"
    override val refresh = "刷新"
    override val search = "搜索"

    override val totalBalance = "资产净值"
    override val availableSol = "可用 SOL 余额"
    override val quickSend = "发送"
    override val quickReceive = "接收"
    override val quickSwap = "兑换"
    override val quickBuy = "购买"
    override val tabAssets = "代币与资产"
    override val tabActivity = "近期交易"
    override val noRecentActivity = "暂无近期交易记录"
    override val hardwareVault = "StrongBox TEE 硬件密钥"
    override val phantomMobile = "移动钱包适配器 (MWA)"
    override val todayChange = "今日"

    override val marketScannerTitle = "行情雷达"
    override val marketScannerSubtitle = "Solana 热门代币 • DexScreener 实时行情"
    override val web3DirectoryTitle = "Web3 导航生态"
    override val web3DirectorySubtitle = "精选 Solana 生态与内置浏览器"
    override val searchTokenPlaceholder = "搜索代币名称或粘贴 Solana 合约地址 (CA)..."
    override val filterTrending = "热门榜"
    override val filterNewPairs = "最新上架"
    override val filterVolumeSpike = "量能激增"
    override val filterPumpFun = "Pump.fun"
    override val filterSmartMoney = "巨鲸动向"
    override val colToken = "代币"
    override val colPrice24h = "价格 / 24小时"
    override val copyTrade = "跟单"
    override val auditContract = "审计"
    override val solscanExplorer = "区块浏览器"
    override val winRate = "胜率"
    override val pnl7d = "7日收益"
    override val smartMoneyFeedSubtitle = "Solana 顶级巨鲸与 KOL 实时链上建仓监测"

    override val searchDAppPlaceholder = "输入网址 (如 jup.ag, pump.fun) 或搜索..."
    override val openDApp = "打开"
    override val verifiedBadge = "官方验证"
    override val launchButton = "进入"
    override val sslSecure = "SSL 加密安全"
    override val web3CopilotReady = "ASTRA Web3 智能助手就绪"

    override val tradeTerminalTitle = "SOLANA 极速交易终端"
    override val payLabel = "支付代币"
    override val receiveLabel = "预估获得"
    override val slippageTolerance = "滑点限制"
    override val priceImpact = "价格影响"
    override val networkFee = "网络手续费"
    override val executeSwap = "立即兑换"
    override val estimatedOutput = "预估产出"
    override val insufficientBalance = "SOL 余额不足"

    override val agentTerminalTitle = "智能体控制台"
    override val agentSubtitle = "DSI 深度智能引擎 • 自主金融交易助手"
    override val agentPlaceholder = "输入指令 (例如：'检查合约', '兑换 0.5 SOL')..."
    override val promptAuditToken = "审计代币合约"
    override val promptSwapSol = "兑换 0.5 SOL"
    override val promptScanSpike = "扫描异动代币"
    override val promptWhaleTrack = "追踪巨鲸动向"
    override val promptOpenWhatsapp = "打开 WhatsApp"
    override val agentReadyMessage = "ASTRA 智能助手已就绪，搭载 DSI 大模型。随时可执行 Solana 链上交易、扫描市场深度，以及执行手机自动化操作。"
    override val modeCopilotChat = "副驾问答 (Copilot)"
    override val modeAutonomousAgent = "自主交易智能体"
    override val autonomousStatusRunning = "自主交易循环运行中"
    override val autonomousStatusIdle = "自主交易循环已暂停"
    override val autonomousPromptLabel = "单提示目标指令 (1 PROMPT)"
    override val autonomousPromptPlaceholder = "例如: 扫描DexScreener流动性>$20k的Meme币，单次买入0.2 SOL，止盈+30%，止损-10%..."
    override val btnStartAgent = "启动自主交易循环"
    override val btnStopAgent = "紧急停止智能体"
    override val activePositionsTitle = "当前智能体监控持仓"
    override val agentLiveLogsTitle = "实时决策引擎日志"
    override val closePositionNow = "平仓"
    override val presetSniperLabel = "Meme币狙击 (止盈+30% / 止损-10%)"
    override val presetWhaleLabel = "巨鲸镜像跟单"
    override val presetDipLabel = "SOL 回调抄底"

    override val securityTitle = "安全风控治理中心"
    override val securitySubtitle = "策略强制执行与硬件密钥管理"
    override val emergencyKillSwitch = "紧急制动开关 (KILL SWITCH)"
    override val killSwitchNormalDesc = "立即中止所有自动化挂单、DEX 兑换及签名服务。"
    override val killSwitchFrozenDesc = "所有链上交易与自动签名权限已全部紧急冻结。"
    override val financialLimits = "链上资金风控限额"
    override val connectedWallets = "已连接硬件密钥隔离区"
    override val automationRules = "运行中的自动化策略"
    override val osPermissions = "安卓系统权限治理"
    override val languageConfigTitle = "语言与本地化配置"
    override val languageConfigSubtitle = "切换界面语言及 AI 智能助手首选交互语言"
    override val singleOrderLimit = "单笔订单限额"
    override val dailyCumulativeCap = "24小时累计限额"
    override val maxSlippageCeiling = "最大滑点上限"
    override val biometricAuthRequired = "生物识别 / PIN 再次验证"
    override val embeddedVaultSubtitle = "StrongBox TEE 硬件级安全密钥库"
    override val mobileWalletSubtitle = "移动钱包适配器 (MWA)"
    override val solflareWatcherSubtitle = "外部观察钱包"
    override val statusActive = "已激活"
    override val statusStandby = "待命"
    override val statusDisconnected = "未连接"
    override val activeCountSuffix = "运行中"
    override val rule1Name = "止损保护策略 (BONK)"
    override val rule1Condition = "1小时内价格下跌 > 15.0%"
    override val rule1Action = "市价兑换为 USDC"
    override val rule2Name = "Meme 交易量激增检测器"
    override val rule2Condition = "5分钟内量能激增 > 50%"
    override val rule2Action = "发送预警并审计合约"
    override val accessibilityServiceTitle = "无障碍辅助服务"
    override val accessibilityServiceDesc = "允许 AI 智能体根据指令读取屏幕并执行自动化点击"
    override val notificationListenerTitle = "系统通知监听器"
    override val notificationListenerDesc = "允许 AI 接收并解析交易通知与验证码提醒"
    override val btnEnable = "开启"
    override val receiveSolanaTitle = "接收 SOLANA"
    override val yourSolanaAddress = "您的 Solana 钱包地址:"
    override val sendSolanaTitle = "发送 SOLANA"
    override val recipientAddressLabel = "接收方地址 (Solana Base58)"
    override val amountSolLabel = "发送数量 (SOL)"
    override val routingPriceImpact = "路由路径 / 价格影响"
    override val mintAuthority = "铸造权限"
    override val freezeAuthority = "冻结权限"
    override val top10Holders = "前10大持仓占比"
    override val liquidityStatus = "流动性状态"
    override val revokedSafe = "已丢弃 (安全)"
    override val liquidityBurnedLocked = "100% 销毁 / 永久锁定"
    override val triggerPrefix = "触发条件: "
    override val actionPrefix = "执行动作: "
    override val modePrefix = "执行模式: "
    override val requiredForThreshold = "> 0.50 SOL 强制验证"
    override val manualApproval = "需手动确认"
    override val autonomousMonitor = "自主监控"
    override val statusArmed = "已布防"
    override val statusScanning = "扫描中"
    override val copyCa = "复制合约"
    override val txApprovalTitle = "交易授权确认"
    override val txConfirmedMsg = "交易已签名并成功广播至 Solana 网络！哈希: 4sL9...8kMz"
    override val onChainSecurityTitle = "链上安全指标与合约审计 (GMGN)"
    override val priceActionTitle = "价格走势与买卖深度"
    override val buys24hLabel = "24小时买单: "
    override val sells24hLabel = "24小时卖单: "
    override val availableBalanceLabel = "可用余额: "
    override val btnConfig = "修改限额"
    override val configRiskLimitsTitle = "配置资金风控限额"
    override val configRiskLimitsSubtitle = "设置自主交易单笔与累计上限及硬件防护阈值"
    override val saveChanges = "保存配置"
    override val biometricRequiredPrefix = "强制验证阈值"
    override val onboardingWelcomeTitle = "ASTRA SOLANA 钱包金库"
    override val onboardingWelcomeSubtitle = "自主 AI 交易智能体与非托管硬件隔离区"
    override val btnCreateWallet = "创建新钱包"
    override val btnCreateWalletDesc = "生成全新的 12 位助记词，受 StrongBox TEE 硬件密钥保护。"
    override val btnImportWallet = "导入已有钱包"
    override val btnImportWalletDesc = "使用 12/24 位助记词或 Base58 格式私钥恢复钱包。"
    override val recoveryPhraseTitle = "助记词安全备份"
    override val recoveryPhraseWarning = "请务必妥善记录以下 12 个助记词。切勿向任何人透露，包括 ASTRA 官方。"
    override val btnCopyPhrase = "复制 12 位助记词"
    override val phraseCopied = "助记词已成功复制到剪贴板"
    override val checkboxSavedPhrase = "我已将 12 个助记词安全离线备份"
    override val btnCompleteSetup = "进入交易控制台"
    override val tabMnemonic = "助记词导入"
    override val tabPrivateKey = "私钥导入 (Base58)"
    override val inputPhrasePlaceholder = "请输入以空格隔开的 12 或 24 个助记词..."
    override val inputKeyPlaceholder = "粘贴 Solana Base58 私钥字符串..."
    override val btnRestoreWallet = "确认恢复钱包"
    override val invalidMnemonicError = "助记词格式错误，请输入 12 或 24 个有效英文单词"
    override val invalidKeyError = "Solana 私钥长度或 Base58 格式不正确"
    override val demoQuickstart = "以演示模式体验 (预览)"

    // AI Provider Hub & Multi-Model
    override val aiModelActive = "当前模型"
    override val aiSwitchModel = "切换模型"
    override val aiProviderHubTitle = "AI Agent 模型与认证中心"
    override val aiProviderHubSubtitle = "为每个钱包独立连接 Google、ChatGPT、Claude 和 9Router"
    override val aiConnected = "已连接"
    override val aiNotConnected = "未连接"
    override val aiConnectOAuth = "使用 Google 登录 (OAuth)"
    override val aiConnectApiKey = "配置 API Key 连接"
    override val aiConnect9Router = "连接 9Router 专用网关"
    override val aiConnectOpenRouter = "连接 OpenRouter (OAuth)"
    override val aiSelectActiveModel = "为当前钱包选择活动模型"
    override val aiProviderGoogle = "Google Gemini"
    override val aiProviderOpenAI = "OpenAI (ChatGPT)"
    override val aiProviderClaude = "Anthropic Claude"
    override val aiProvider9Router = "9Router 专用网关"
    override val aiProviderOpenRouter = "OpenRouter 多模型中心"
    override val aiModelFastDesc = "极速响应，适合高频行情监控与速扫"
    override val aiModelReasoningDesc = "深度推理，适合合约逻辑与安全审计"
    override val aiModelDeFiDesc = "专业 DeFi 交易信号与流动性分析"
    override val aiModelGeneralDesc = "全能均衡助手，应对日常交易咨询"
    override val aiOAuthNotice = "所有 OAuth 令牌与 API 密钥均保存在硬件级 StrongBox 安全密钥库中。"
    override val aiSavedSuccess = "AI 模型配置已成功生效。"
}

object IndonesianStrings : AstraStrings {
    override val navWallet = "Dompet"
    override val navMarkets = "Pasar"
    override val navTrade = "Trading"
    override val navCopilot = "AI Agent"
    override val navSecurity = "Keamanan"

    override val confirm = "Konfirmasi"
    override val cancel = "Batal"
    override val close = "Tutup"
    override val copy = "Salin"
    override val copied = "Disalin ke papan klip"
    override val liveStatus = "LIVE 7d"
    override val pausedStatus = "JEDA"
    override val refresh = "Segarkan"
    override val search = "Cari"

    override val totalBalance = "TOTAL SALDO PORTOFOLIO"
    override val availableSol = "SOL Tersedia"
    override val quickSend = "Kirim"
    override val quickReceive = "Terima"
    override val quickSwap = "Swap"
    override val quickBuy = "Beli"
    override val tabAssets = "Daftar Aset"
    override val tabActivity = "Aktivitas Terkini"
    override val noRecentActivity = "Belum ada transaksi terbaru"
    override val hardwareVault = "Kunci Perangkat Keras StrongBox TEE"
    override val phantomMobile = "Adaptor Dompet Seluler (MWA)"
    override val todayChange = "Hari Ini"

    override val marketScannerTitle = "RADAR PASAR"
    override val marketScannerSubtitle = "Token Meme Solana • DexScreener Live"
    override val web3DirectoryTitle = "DIREKTORI WEB3"
    override val web3DirectorySubtitle = "Ekosistem Terkurasi Solana & Peramban"
    override val searchTokenPlaceholder = "Cari token atau tempel Solana CA (Contract Address)..."
    override val filterTrending = "Trending"
    override val filterNewPairs = "Pasangan Baru"
    override val filterVolumeSpike = "Lonjakan Volume"
    override val filterPumpFun = "Pump.fun"
    override val filterSmartMoney = "Smart Money"
    override val colToken = "TOKEN"
    override val colPrice24h = "HARGA / 24J"
    override val copyTrade = "Copy Trade"
    override val auditContract = "Audit CA"
    override val solscanExplorer = "Solscan"
    override val winRate = "WR"
    override val pnl7d = "PnL 7H"
    override val smartMoneyFeedSubtitle = "Aliran On-Chain Akumulasi Paus & KOL Solana"

    override val searchDAppPlaceholder = "Ketik URL (misal: jup.ag, pump.fun) atau cari..."
    override val openDApp = "Buka"
    override val verifiedBadge = "TERVERIFIKASI"
    override val launchButton = "BUKA"
    override val sslSecure = "Koneksi Aman SSL"
    override val web3CopilotReady = "ASTRA Web3 Copilot Siap"

    override val tradeTerminalTitle = "TERMINAL TRADING SOLANA"
    override val payLabel = "ANDA BAYAR"
    override val receiveLabel = "ANDA TERIMA (EST)"
    override val slippageTolerance = "Toleransi Slippage"
    override val priceImpact = "Dampak Harga"
    override val networkFee = "Biaya Jaringan"
    override val executeSwap = "EKSEKUSI SWAP"
    override val estimatedOutput = "Estimasi Hasil"
    override val insufficientBalance = "Saldo SOL Tidak Mencukupi"

    override val agentTerminalTitle = "TERMINAL AGENT AI"
    override val agentSubtitle = "Mesin DSI • Copilot Keuangan & Trading Mandiri"
    override val agentPlaceholder = "Ketik perintah (contoh: 'Audit Token CA', 'Swap 0.5 SOL')..."
    override val promptAuditToken = "Audit Token CA"
    override val promptSwapSol = "Swap 0.5 SOL"
    override val promptScanSpike = "Pindai Lonjakan Meme"
    override val promptWhaleTrack = "Lacak Paus Solana"
    override val promptOpenWhatsapp = "Buka WhatsApp"
    override val agentReadyMessage = "ASTRA Autonomous Agent siap dengan model DSI. Siap mengeksekusi trade Solana, audit likuiditas DEX, dan menjalankan otomasi HP tanpa klik manual."
    override val modeCopilotChat = "Copilot (Tanya)"
    override val modeAutonomousAgent = "AI Agent Otonom"
    override val autonomousStatusRunning = "LOOP TRADING OTONOM AKTIF"
    override val autonomousStatusIdle = "LOOP TRADING OTONOM NON-AKTIF"
    override val autonomousPromptLabel = "TARGET TRADING OTONOM (1 PROMPT)"
    override val autonomousPromptPlaceholder = "Contoh: Scan token meme di DexScreener, likuiditas > $20k, beli 0.2 SOL, TP +30%, SL -10%..."
    override val btnStartAgent = "JALANKAN LOOP OTONOM"
    override val btnStopAgent = "HENTIKAN AGENT"
    override val activePositionsTitle = "POSISI TRADING AKTIF"
    override val agentLiveLogsTitle = "LOG KEPUTUSAN REAL-TIME"
    override val closePositionNow = "Tutup"
    override val presetSniperLabel = "Sniper Meme (TP +30% / SL -10%)"
    override val presetWhaleLabel = "Mirror Paus Solana"
    override val presetDipLabel = "Akumulator Dip SOL"

    override val securityTitle = "PUSAT KEAMANAN & MANAJEMEN RISIKO"
    override val securitySubtitle = "Penegakan Kebijakan & Manajemen Kunci Perangkat Keras"
    override val emergencyKillSwitch = "SAKLAR DARURAT (KILL SWITCH)"
    override val killSwitchNormalDesc = "Segera hentikan seluruh pesanan otomatis, DEX swap, dan penandatangan."
    override val killSwitchFrozenDesc = "Seluruh perdagangan dan izin penandatanganan otomatis dibekukan."
    override val financialLimits = "BATASAN KEUANGAN ON-CHAIN"
    override val connectedWallets = "DOMPET & HARDWARE ENCLAVE TERHUBUNG"
    override val automationRules = "ATURAN OTOMASI AKTIF"
    override val osPermissions = "TATA KELOLA IZIN OS ANDROID"
    override val languageConfigTitle = "KONFIGURASI BAHASA"
    override val languageConfigSubtitle = "Pilih bahasa antarmuka dan respons AI Agent"
    override val singleOrderLimit = "Batas Maksimal Order Tunggal"
    override val dailyCumulativeCap = "Batas Kumulatif 24 Jam"
    override val maxSlippageCeiling = "Batas Toleransi Slippage"
    override val biometricAuthRequired = "Autentikasi Ulang Biometrik / PIN"
    override val embeddedVaultSubtitle = "Keystore Perangkat Keras StrongBox TEE"
    override val mobileWalletSubtitle = "Adaptor Dompet Seluler (MWA)"
    override val solflareWatcherSubtitle = "Pemantau Eksternal"
    override val statusActive = "Aktif"
    override val statusStandby = "Standby"
    override val statusDisconnected = "Terputus"
    override val activeCountSuffix = "Aktif"
    override val rule1Name = "Proteksi Stop-Loss (BONK)"
    override val rule1Condition = "Harga turun > 15.0% dalam 1 jam"
    override val rule1Action = "Market Swap ke USDC"
    override val rule2Name = "Detektor Lonjakan Volume Meme"
    override val rule2Condition = "Lonjakan volume > 50% dalam 5 menit"
    override val rule2Action = "Kirim Notifikasi & Audit CA"
    override val accessibilityServiceTitle = "Layanan Aksesibilitas"
    override val accessibilityServiceDesc = "Izinkan AI copilot memeriksa layar dan menjalankan otomatisasi sesuai perintah"
    override val notificationListenerTitle = "Pendengar Notifikasi"
    override val notificationListenerDesc = "Izinkan AI membaca notifikasi dan peringatan on-chain secara aman"
    override val btnEnable = "Aktifkan"
    override val receiveSolanaTitle = "TERIMA SOLANA"
    override val yourSolanaAddress = "Alamat Solana Anda:"
    override val sendSolanaTitle = "KIRIM SOLANA"
    override val recipientAddressLabel = "Alamat Penerima (Solana Base58)"
    override val amountSolLabel = "Jumlah (SOL)"
    override val routingPriceImpact = "Rute / Dampak Harga"
    override val mintAuthority = "Otoritas Mint"
    override val freezeAuthority = "Otoritas Freeze"
    override val top10Holders = "Konsentrasi Top 10 Holder"
    override val liquidityStatus = "Status Likuiditas"
    override val revokedSafe = "REVOKED / AMAN"
    override val liquidityBurnedLocked = "100% DIBAKAR / TERKUNCI"
    override val triggerPrefix = "Pemicu: "
    override val actionPrefix = "Tindakan: "
    override val modePrefix = "Mode: "
    override val requiredForThreshold = "Wajib untuk > 0.50 SOL"
    override val manualApproval = "Persetujuan Manual"
    override val autonomousMonitor = "Monitoring Mandiri"
    override val statusArmed = "SIAGA"
    override val statusScanning = "MEMINDAI"
    override val copyCa = "SALIN CA"
    override val txApprovalTitle = "OTORISASI TRANSAKSI"
    override val txConfirmedMsg = "Transaksi dikonfirmasi & disiarkan ke Solana! Hash: 4sL9...8kMz"
    override val onChainSecurityTitle = "METRIK KEAMANAN ON-CHAIN (GMGN)"
    override val priceActionTitle = "AKSI HARGA & KEDALAMAN PASAR"
    override val buys24hLabel = "Beli 24j: "
    override val sells24hLabel = "Jual 24j: "
    override val availableBalanceLabel = "Tersedia: "
    override val btnConfig = "KONFIGURASI"
    override val configRiskLimitsTitle = "KONFIGURASI BATAS RISIKO ON-CHAIN"
    override val configRiskLimitsSubtitle = "Atur batas maksimal transaksi mandiri & perlindungan saldo"
    override val saveChanges = "SIMPAN PERUBAHAN"
    override val biometricRequiredPrefix = "Wajib untuk"
    override val onboardingWelcomeTitle = "ASTRA SOLANA VAULT"
    override val onboardingWelcomeSubtitle = "Agent AI Trading Otonom & Vault Non-Kustodian"
    override val btnCreateWallet = "BUAT DOMPET BARU"
    override val btnCreateWalletDesc = "Buat 12 kata frasa pemulihan rahasia yang dilindungi hardware StrongBox TEE."
    override val btnImportWallet = "IMPOR DOMPET LAMA"
    override val btnImportWalletDesc = "Pulihkan menggunakan 12/24 kata rahasia atau private key Base58."
    override val recoveryPhraseTitle = "FRASA PEMULIHAN RAHASIA"
    override val recoveryPhraseWarning = "Catat dan simpan 12 kata ini secara berurutan. Jangan pernah membagikannya kepada siapa pun, termasuk tim ASTRA."
    override val btnCopyPhrase = "SALIN 12 KATA"
    override val phraseCopied = "12 kata berhasil disalin ke papan klip"
    override val checkboxSavedPhrase = "Saya telah mencatat dan menyimpan 12 kata ini dengan aman"
    override val btnCompleteSetup = "MASUK KE TERMINAL TRADING"
    override val tabMnemonic = "Frasa Pemulihan"
    override val tabPrivateKey = "Private Key (Base58)"
    override val inputPhrasePlaceholder = "Ketik 12 atau 24 kata yang dipisahkan spasi..."
    override val inputKeyPlaceholder = "Tempel private key Solana (format string Base58)..."
    override val btnRestoreWallet = "PULIHKAN DOMPET"
    override val invalidMnemonicError = "Frasa tidak valid, masukkan 12 atau 24 kata yang benar"
    override val invalidKeyError = "Format atau panjang private key Solana tidak valid"
    override val demoQuickstart = "Jelajahi dalam Mode Demo (Pratinjau)"

    // AI Provider Hub & Multi-Model
    override val aiModelActive = "Model Aktif"
    override val aiSwitchModel = "Ganti Model"
    override val aiProviderHubTitle = "Hub Provider AI Agent"
    override val aiProviderHubSubtitle = "Hubungkan Google, ChatGPT, Claude & 9Router per dompet"
    override val aiConnected = "Terhubung"
    override val aiNotConnected = "Belum Terhubung"
    override val aiConnectOAuth = "Masuk dengan Google (OAuth)"
    override val aiConnectApiKey = "Hubungkan API Key"
    override val aiConnect9Router = "Hubungkan 9Router Gateway"
    override val aiConnectOpenRouter = "Hubungkan OpenRouter (OAuth)"
    override val aiSelectActiveModel = "Pilih Model untuk Dompet Ini"
    override val aiProviderGoogle = "Google Gemini"
    override val aiProviderOpenAI = "OpenAI (ChatGPT)"
    override val aiProviderClaude = "Anthropic Claude"
    override val aiProvider9Router = "9Router Private Gateway"
    override val aiProviderOpenRouter = "OpenRouter Multi-Model"
    override val aiModelFastDesc = "Respons super cepat untuk pemindaian pasar"
    override val aiModelReasoningDesc = "Penalaran mendalam & audit smart contract"
    override val aiModelDeFiDesc = "Khusus DeFi & sinyal trading on-chain"
    override val aiModelGeneralDesc = "Kecerdasan seimbang untuk tugas umum copilot"
    override val aiOAuthNotice = "Token OAuth & API key disimpan terenkripsi di StrongBox Hardware Keystore."
    override val aiSavedSuccess = "Konfigurasi AI berhasil disimpan."
}

object LanguageManager {
    private const val PREFS_NAME = "astra_i18n_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    private val _currentLanguage = MutableStateFlow(AppLanguage.EN)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _currentStrings = MutableStateFlow<AstraStrings>(EnglishStrings)
    val currentStrings: StateFlow<AstraStrings> = _currentStrings.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedCode = prefs.getString(KEY_LANGUAGE, null)
        val lang = if (savedCode != null) {
            AppLanguage.fromCode(savedCode)
        } else {
            // Auto detect from system default locale
            val systemLocale = java.util.Locale.getDefault().language.lowercase()
            when {
                systemLocale.startsWith("zh") -> AppLanguage.ZH
                systemLocale.startsWith("in") || systemLocale.startsWith("id") -> AppLanguage.ID
                else -> AppLanguage.EN
            }
        }
        setLanguage(context, lang)
    }

    fun setLanguage(context: Context, lang: AppLanguage) {
        _currentLanguage.value = lang
        _currentStrings.value = when (lang) {
            AppLanguage.EN -> EnglishStrings
            AppLanguage.ZH -> ChineseStrings
            AppLanguage.ID -> IndonesianStrings
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, lang.code)
            .apply()
    }

    fun getStrings(lang: AppLanguage): AstraStrings {
        return when (lang) {
            AppLanguage.EN -> EnglishStrings
            AppLanguage.ZH -> ChineseStrings
            AppLanguage.ID -> IndonesianStrings
        }
    }
}

val LocalAstraStrings = compositionLocalOf<AstraStrings> { EnglishStrings }
val LocalAstraLanguage = compositionLocalOf<AppLanguage> { AppLanguage.EN }
