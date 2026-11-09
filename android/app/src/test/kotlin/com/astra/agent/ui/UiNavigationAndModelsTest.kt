package com.astra.agent.ui

import com.astra.agent.data.AgentStepData
import com.astra.agent.ui.chat.MessageSender
import com.astra.agent.ui.chat.UiChatMessage
import com.astra.agent.ui.discover.MemeTokenItem
import com.astra.agent.ui.navigation.AstraDestination
import com.astra.agent.ui.security.PendingApprovalItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiNavigationAndModelsTest {

    @Test
    fun astraDestination_coversAllFiveCoreScreens() {
        val destinations = AstraDestination.values()
        assertEquals(5, destinations.size)
        assertTrue(destinations.contains(AstraDestination.HOME))
        assertTrue(destinations.contains(AstraDestination.TRADE))
        assertTrue(destinations.contains(AstraDestination.DISCOVER))
        assertTrue(destinations.contains(AstraDestination.AGENT))
        assertTrue(destinations.contains(AstraDestination.WALLET))

        assertEquals("Home", AstraDestination.HOME.defaultTitle)
        assertEquals("Trade", AstraDestination.TRADE.defaultTitle)
        assertEquals("Discover", AstraDestination.DISCOVER.defaultTitle)
        assertEquals("Agent", AstraDestination.AGENT.defaultTitle)
        assertEquals("Wallet", AstraDestination.WALLET.defaultTitle)
    }

    @Test
    fun memeTokenItem_attributesAreValid() {
        val token = MemeTokenItem(
            ticker = "BONK",
            name = "Bonk",
            mint = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
            priceUsd = "$0.00003412",
            change24h = "+14.82%",
            isPositive = true,
            mcap = "$2.41B",
            volume24h = "$184.2M",
            liquidity = "$48.2M",
            ageText = "2y ago",
            mintRevoked = true,
            freezeRevoked = true,
            top10Pct = "12.4%",
            deployPlatform = "Raydium AMM"
        )

        assertEquals("BONK", token.ticker)
        assertTrue(token.mintRevoked)
        assertTrue(token.freezeRevoked)
        assertTrue(token.isPositive)
        assertEquals("12.4%", token.top10Pct)
    }

    @Test
    fun uiChatMessage_withAgentToolSteps_holdsCorrectTelemetry() {
        val step1 = AgentStepData(
            iteration = 1,
            toolName = "crypto.get_price",
            toolArguments = "{\"mint\":\"DezX...\"}",
            policyAllowed = true,
            policyReason = null,
            skillResult = "{\"priceUsd\":0.00003412}"
        )

        val msg = UiChatMessage(
            sender = MessageSender.ASTRA,
            text = "BONK price is $0.00003412 (+14.82% in 24h).",
            steps = listOf(step1),
            latencyMs = 184.5,
            totalTokens = 340,
            model = "gemini-1.5-pro",
            provider = "gemini"
        )

        assertEquals(MessageSender.ASTRA, msg.sender)
        assertEquals(1, msg.steps.size)
        assertEquals("crypto.get_price", msg.steps[0].toolName)
        assertTrue(msg.steps[0].policyAllowed)
        assertEquals("gemini-1.5-pro", msg.model)
        assertNotNull(msg.id)
    }

    @Test
    fun pendingApprovalItem_defaultsAndFields() {
        val item = PendingApprovalItem(
            actionType = "JUPITER_V2_SWAP",
            title = "Swap 0.50 SOL for BONK",
            inputAmount = "0.50 SOL",
            outputAmount = "14,650,200 BONK",
            route = "SOL -> Raydium -> BONK",
            slippageBps = 50,
            estimatedFeeSol = "0.000005 SOL",
            riskSummary = "AUDITED: Mint Renounced, Freeze Revoked",
        )

        assertEquals("JUPITER_V2_SWAP", item.actionType)
        assertEquals(50, item.slippageBps)
        assertFalse(item.title.isEmpty())
        assertNotNull(item.id)
    }

    @Test
    fun smartMoneyActivityItem_creationAndProperties() {
        val event = com.astra.agent.ui.discover.SmartMoneyActivityItem(
            signature = "5mN9kX4pQz8v...bonk1",
            walletLabel = "Alpha Sniper #1",
            tier = "SNIPER",
            type = "BUY",
            tokenTicker = "BONK",
            tokenName = "Bonk",
            tokenMint = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
            amountSol = "15.0 SOL",
            tokenAmount = "439.5M BONK",
            timeAgo = "12m ago"
        )

        assertEquals("SNIPER", event.tier)
        assertEquals("BUY", event.type)
        assertEquals("BONK", event.tokenTicker)
        assertEquals("15.0 SOL", event.amountSol)
    }

    @Test
    fun automationRuleData_fieldsAreValid() {
        val rule = com.astra.agent.data.AutomationRuleData(
            ruleId = "rule_123",
            name = "BONK Surge Alert",
            tokenMint = "DezX...",
            tokenSymbol = "BONK",
            triggerType = "PRICE_ABOVE",
            thresholdValue = 0.000045,
            actionType = "NOTIFY_USER",
            status = "ACTIVE"
        )

        assertEquals("rule_123", rule.ruleId)
        assertEquals("PRICE_ABOVE", rule.triggerType)
        assertEquals("ACTIVE", rule.status)
        assertEquals(0.000045, rule.thresholdValue, 0.000001)
    }

    @Test
    fun externalWalletSigningModes_coverage() {
        val modes = com.astra.agent.device.wallet.SigningMode.values()
        assertEquals(3, modes.size)
        assertTrue(modes.contains(com.astra.agent.device.wallet.SigningMode.HARDWARE_KEYSTORE))
        assertTrue(modes.contains(com.astra.agent.device.wallet.SigningMode.PHANTOM))
        assertTrue(modes.contains(com.astra.agent.device.wallet.SigningMode.SOLFLARE))

        assertTrue(com.astra.agent.device.wallet.SigningMode.HARDWARE_KEYSTORE.isInternal)
        assertFalse(com.astra.agent.device.wallet.SigningMode.PHANTOM.isInternal)
        assertFalse(com.astra.agent.device.wallet.SigningMode.SOLFLARE.isInternal)

        assertEquals("app.phantom", com.astra.agent.device.wallet.ExternalWalletManager.PACKAGE_PHANTOM)
        assertEquals("com.solflare.mobile", com.astra.agent.device.wallet.ExternalWalletManager.PACKAGE_SOLFLARE)
    }
}

