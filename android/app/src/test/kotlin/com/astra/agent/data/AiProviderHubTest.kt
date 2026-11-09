package com.astra.agent.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderHubTest {

    @Test
    fun aiCatalog_availableModels_containsAllMajorProviders() {
        val models = AiCatalog.AVAILABLE_MODELS
        assertTrue(models.isNotEmpty())

        val providerIds = models.map { it.providerId }.toSet()
        assertTrue("9router must be available", providerIds.contains("9router"))
        assertTrue("google gemini must be available", providerIds.contains("gemini"))
        assertTrue("openai must be available", providerIds.contains("openai"))
        assertTrue("anthropic must be available", providerIds.contains("anthropic"))
        assertTrue("openrouter must be available", providerIds.contains("openrouter"))
    }

    @Test
    fun aiCatalog_oauthSupport_isAccuratelyFlagged() {
        val geminiPro = AiCatalog.AVAILABLE_MODELS.first { it.id == "gemini-1.5-pro" }
        assertTrue("Gemini 1.5 Pro must support OAuth", geminiPro.supportsOAuth)

        val geminiFlash = AiCatalog.AVAILABLE_MODELS.first { it.id == "gemini-1.5-flash" }
        assertTrue("Gemini 1.5 Flash must support OAuth", geminiFlash.supportsOAuth)

        val openRouterModel = AiCatalog.AVAILABLE_MODELS.first { it.providerId == "openrouter" }
        assertTrue("OpenRouter models must support OAuth (PKCE)", openRouterModel.supportsOAuth)

        val nineRouterModel = AiCatalog.AVAILABLE_MODELS.first { it.id == "DSI" }
        assertFalse("9Router uses private LAN gateway tokens, not OAuth", nineRouterModel.supportsOAuth)
    }

    @Test
    fun connectedAiAccount_oauthProperties_areValid() {
        val googleOAuthAccount = ConnectedAiAccount(
            providerId = "gemini",
            providerName = "Google Gemini",
            authMethod = "OAUTH",
            accountLabel = "Google Workspace (Personal)",
            tokenOrKey = "ya29.a0AfH6SM_test_access_token",
            customBaseUrl = "https://generativelanguage.googleapis.com/v1beta"
        )

        assertEquals("gemini", googleOAuthAccount.providerId)
        assertEquals("OAUTH", googleOAuthAccount.authMethod)
        assertTrue(googleOAuthAccount.tokenOrKey.startsWith("ya29."))
        assertNotNull(googleOAuthAccount.customBaseUrl)
    }

    @Test
    fun aiModelCategory_coversCoreFintechUseCases() {
        val categories = AiModelCategory.values().toSet()
        assertTrue(categories.contains(AiModelCategory.DEFI))
        assertTrue(categories.contains(AiModelCategory.REASONING))
        assertTrue(categories.contains(AiModelCategory.FAST))
        assertTrue(categories.contains(AiModelCategory.GENERAL))
    }
}

