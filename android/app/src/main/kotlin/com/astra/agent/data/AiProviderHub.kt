package com.astra.agent.data

import android.content.Context
import android.content.SharedPreferences
import com.astra.agent.device.wallet.AstraKeystoreVault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

enum class AiModelCategory {
    FAST,
    REASONING,
    DEFI,
    GENERAL
}

data class AiModelOption(
    val id: String,
    val displayName: String,
    val providerId: String,
    val providerName: String,
    val category: AiModelCategory,
    val defaultBaseUrl: String,
    val supportsOAuth: Boolean = false,
)

data class ConnectedAiAccount(
    val providerId: String,
    val providerName: String,
    val authMethod: String, // "OAUTH", "API_KEY", "GATEWAY"
    val accountLabel: String,
    val tokenOrKey: String,
    val customBaseUrl: String? = null,
    val connectedAt: Long = System.currentTimeMillis(),
)

object AiCatalog {
    val AVAILABLE_MODELS = listOf(
        // 9Router Gateway
        AiModelOption(
            id = "DSI",
            displayName = "9Router DSI Engine",
            providerId = "9router",
            providerName = "9Router Private Gateway",
            category = AiModelCategory.DEFI,
            defaultBaseUrl = "http://localhost:11434/v1",
            supportsOAuth = false
        ),
        AiModelOption(
            id = "deepseek-chat",
            displayName = "DeepSeek V3 (9Router)",
            providerId = "9router",
            providerName = "9Router Private Gateway",
            category = AiModelCategory.DEFI,
            defaultBaseUrl = "http://localhost:11434/v1",
            supportsOAuth = false
        ),

        // Google Gemini
        AiModelOption(
            id = "gemini-1.5-flash",
            displayName = "Gemini 1.5 Flash",
            providerId = "gemini",
            providerName = "Google Gemini",
            category = AiModelCategory.FAST,
            defaultBaseUrl = "https://generativelanguage.googleapis.com",
            supportsOAuth = true
        ),
        AiModelOption(
            id = "gemini-1.5-pro",
            displayName = "Gemini 1.5 Pro",
            providerId = "gemini",
            providerName = "Google Gemini",
            category = AiModelCategory.REASONING,
            defaultBaseUrl = "https://generativelanguage.googleapis.com",
            supportsOAuth = true
        ),

        // OpenAI ChatGPT
        AiModelOption(
            id = "gpt-4o",
            displayName = "ChatGPT (GPT-4o)",
            providerId = "openai",
            providerName = "OpenAI Official",
            category = AiModelCategory.GENERAL,
            defaultBaseUrl = "https://api.openai.com/v1",
            supportsOAuth = false
        ),
        AiModelOption(
            id = "gpt-4o-mini",
            displayName = "ChatGPT (GPT-4o Mini)",
            providerId = "openai",
            providerName = "OpenAI Official",
            category = AiModelCategory.FAST,
            defaultBaseUrl = "https://api.openai.com/v1",
            supportsOAuth = false
        ),

        // Anthropic Claude
        AiModelOption(
            id = "claude-3-5-sonnet-20241022",
            displayName = "Claude 3.5 Sonnet",
            providerId = "anthropic",
            providerName = "Anthropic Claude",
            category = AiModelCategory.REASONING,
            defaultBaseUrl = "https://api.anthropic.com/v1",
            supportsOAuth = false
        ),
        AiModelOption(
            id = "claude-3-5-haiku-20241022",
            displayName = "Claude 3.5 Haiku",
            providerId = "anthropic",
            providerName = "Anthropic Claude",
            category = AiModelCategory.FAST,
            defaultBaseUrl = "https://api.anthropic.com/v1",
            supportsOAuth = false
        ),

        // OpenRouter Multi-Model
        AiModelOption(
            id = "anthropic/claude-3.5-sonnet",
            displayName = "Claude 3.5 Sonnet (OpenRouter)",
            providerId = "openrouter",
            providerName = "OpenRouter Multi-Model",
            category = AiModelCategory.REASONING,
            defaultBaseUrl = "https://openrouter.ai/api/v1",
            supportsOAuth = true
        ),
        AiModelOption(
            id = "openai/gpt-4o",
            displayName = "GPT-4o (OpenRouter)",
            providerId = "openrouter",
            providerName = "OpenRouter Multi-Model",
            category = AiModelCategory.GENERAL,
            defaultBaseUrl = "https://openrouter.ai/api/v1",
            supportsOAuth = true
        ),
        AiModelOption(
            id = "deepseek/deepseek-chat",
            displayName = "DeepSeek V3 (OpenRouter)",
            providerId = "openrouter",
            providerName = "OpenRouter Multi-Model",
            category = AiModelCategory.DEFI,
            defaultBaseUrl = "https://openrouter.ai/api/v1",
            supportsOAuth = true
        ),

        // On-Device Mock
        AiModelOption(
            id = "mock-astra-v1",
            displayName = "On-Device Simulator",
            providerId = "mock",
            providerName = "ASTRA Embedded Engine",
            category = AiModelCategory.FAST,
            defaultBaseUrl = "",
            supportsOAuth = false
        )
    )

    fun getModelById(id: String): AiModelOption =
        AVAILABLE_MODELS.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AVAILABLE_MODELS[0]
}

class AiProviderManager(val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("astra_ai_provider_hub", Context.MODE_PRIVATE)

    private val _activeModelFlow = MutableStateFlow(getDefaultActiveModel())
    val activeModelFlow: StateFlow<AiModelOption> = _activeModelFlow.asStateFlow()

    fun getDefaultActiveModel(): AiModelOption {
        val savedModelId = prefs.getString("global_active_model_id", "DSI") ?: "DSI"
        return AiCatalog.getModelById(savedModelId)
    }

    fun getActiveModelForWallet(walletAddress: String): AiModelOption {
        val key = "active_model_${walletAddress.take(8)}"
        val savedModelId = prefs.getString(key, null) ?: prefs.getString("global_active_model_id", "DSI") ?: "DSI"
        val model = AiCatalog.getModelById(savedModelId)
        _activeModelFlow.value = model
        return model
    }

    fun setActiveModelForWallet(walletAddress: String, model: AiModelOption) {
        val key = "active_model_${walletAddress.take(8)}"
        prefs.edit()
            .putString(key, model.id)
            .putString("global_active_model_id", model.id)
            .apply()
        _activeModelFlow.value = model
    }

    fun getConnectedAccountsForWallet(walletAddress: String): List<ConnectedAiAccount> {
        val key = "connected_accounts_${walletAddress.take(8)}"
        val rawJson = prefs.getString(key, null)
        val list = mutableListOf<ConnectedAiAccount>()

        if (!rawJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(rawJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val encToken = obj.optString("tokenOrKey")
                    val decToken = AstraKeystoreVault.decrypt(encToken) ?: encToken
                    list.add(
                        ConnectedAiAccount(
                            providerId = obj.optString("providerId"),
                            providerName = obj.optString("providerName"),
                            authMethod = obj.optString("authMethod"),
                            accountLabel = obj.optString("accountLabel"),
                            tokenOrKey = decToken,
                            customBaseUrl = if (obj.has("customBaseUrl")) obj.optString("customBaseUrl") else null,
                            connectedAt = obj.optLong("connectedAt", System.currentTimeMillis())
                        )
                    )
                }
            } catch (_: Exception) {
                // Return default presets if parsing fails
            }
        }

        // Always include 9Router default if not yet present
        if (list.none { it.providerId == "9router" }) {
            list.add(
                ConnectedAiAccount(
                    providerId = "9router",
                    providerName = "9Router Private Gateway",
                    authMethod = "GATEWAY",
                    accountLabel = "http://localhost:20128",
                    tokenOrKey = "sk-your-openai-or-compatible-api-key-here",
                    customBaseUrl = "http://localhost:11434/v1"
                )
            )
        }

        return list
    }

    fun saveConnectedAccount(walletAddress: String, account: ConnectedAiAccount) {
        val existing = getConnectedAccountsForWallet(walletAddress).toMutableList()
        existing.removeAll { it.providerId == account.providerId }
        existing.add(account)

        val arr = JSONArray()
        for (item in existing) {
            val encToken = AstraKeystoreVault.encrypt(item.tokenOrKey)
            val obj = JSONObject().apply {
                put("providerId", item.providerId)
                put("providerName", item.providerName)
                put("authMethod", item.authMethod)
                put("accountLabel", item.accountLabel)
                put("tokenOrKey", encToken)
                if (item.customBaseUrl != null) {
                    put("customBaseUrl", item.customBaseUrl)
                }
                put("connectedAt", item.connectedAt)
            }
            arr.put(obj)
        }

        val key = "connected_accounts_${walletAddress.take(8)}"
        prefs.edit().putString(key, arr.toString()).apply()
    }

    fun removeConnectedAccount(walletAddress: String, providerId: String) {
        val existing = getConnectedAccountsForWallet(walletAddress).toMutableList()
        existing.removeAll { it.providerId == providerId }

        val arr = JSONArray()
        for (item in existing) {
            val encToken = AstraKeystoreVault.encrypt(item.tokenOrKey)
            val obj = JSONObject().apply {
                put("providerId", item.providerId)
                put("providerName", item.providerName)
                put("authMethod", item.authMethod)
                put("accountLabel", item.accountLabel)
                put("tokenOrKey", encToken)
                if (item.customBaseUrl != null) {
                    put("customBaseUrl", item.customBaseUrl)
                }
                put("connectedAt", item.connectedAt)
            }
            arr.put(obj)
        }

        val key = "connected_accounts_${walletAddress.take(8)}"
        prefs.edit().putString(key, arr.toString()).apply()
    }
}

