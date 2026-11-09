package com.astra.agent.ui.security

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.SessionManager
import com.astra.agent.device.accessibility.AstraAccessibilityService
import com.astra.agent.device.permissions.PermissionManager
import com.astra.agent.device.security.AstraIntegrityManager
import com.astra.agent.device.security.IntegrityCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PendingApprovalItem(
    val id: String = UUID.randomUUID().toString(),
    val actionType: String,
    val title: String,
    val inputAmount: String,
    val outputAmount: String,
    val route: String,
    val slippageBps: Int,
    val estimatedFeeSol: String,
    val riskSummary: String,
    val timestamp: Long = System.currentTimeMillis(),
)

data class SecurityUiState(
    val isKillSwitchEngaged: Boolean = false,
    val isTogglingKillSwitch: Boolean = false,
    val tradingServiceHealth: String = "ACTIVE",
    val walletPublicKey: String? = "ASTRA...KEYPAIR",
    val isWalletRevoked: Boolean = false,
    val isAccessibilityActive: Boolean = false,
    val isNotificationActive: Boolean = false,
    val maxPerTradeSol: Double = 1.0,
    val dailyLimitSol: Double = 5.0,
    val dailyUsedSol: Double = 0.5,
    val maxSlippageBps: Int = 300,
    val biometricThresholdSol: Double = 0.5,
    val pendingApprovals: List<PendingApprovalItem> = emptyList(),
    val lastActionMessage: String? = null,
    val integrityResult: IntegrityCheckResult? = null,
)

class SecurityViewModel(
    private val sessionManager: SessionManager,
    private val apiClient: AstraApiClient = AstraApiClient(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SecurityUiState(
            pendingApprovals = listOf(
                PendingApprovalItem(
                    actionType = "ASTRA_DEX_SWAP",
                    title = "Swap 0.50 SOL for BONK",
                    inputAmount = "0.50 SOL (~$94.10)",
                    outputAmount = "14,650,200 BONK",
                    route = "SOL -> Raydium CPMM -> BONK",
                    slippageBps = 50,
                    estimatedFeeSol = "0.000005 SOL",
                    riskSummary = "AUDITED: Mint Renounced, Freeze Revoked, Liq $48.2M",
                )
            )
        )
    )
    val uiState: StateFlow<SecurityUiState> = _uiState.asStateFlow()

    fun refreshStatus(context: Context) {
        val a11y = PermissionManager.isAccessibilityGranted(
            context,
            AstraAccessibilityService::class.java
        ) || AstraAccessibilityService.isConnected()
        val notif = PermissionManager.isNotificationListenerGranted(context)

        // Load persisted risk limits
        val prefs = context.getSharedPreferences("astra_risk_limits", Context.MODE_PRIVATE)
        val maxTrade = prefs.getString("max_per_trade", "1.0")?.toDoubleOrNull() ?: 1.0
        val dailyLimit = prefs.getString("daily_limit", "5.0")?.toDoubleOrNull() ?: 5.0
        val slippage = prefs.getInt("max_slippage_bps", 300)
        val bioThresh = prefs.getString("biometric_threshold", "0.5")?.toDoubleOrNull() ?: 0.5
        val integrity = AstraIntegrityManager.checkIntegrity(context)

        _uiState.update { it.copy(
            isAccessibilityActive = a11y,
            isNotificationActive = notif,
            maxPerTradeSol = maxTrade,
            dailyLimitSol = dailyLimit,
            maxSlippageBps = slippage,
            biometricThresholdSol = bioThresh,
            integrityResult = integrity,
        ) }

        // Fetch trading status
        val backendUrl = sessionManager.getBackendUrl()
        viewModelScope.launch {
            val result = apiClient.getTradingStatus(backendUrl)
            result.onSuccess { data ->
                _uiState.update { it.copy(
                    tradingServiceHealth = data.status,
                    isKillSwitchEngaged = data.killSwitchActive,
                    isWalletRevoked = data.walletRevoked,
                    walletPublicKey = data.walletPublicKey ?: it.walletPublicKey
                ) }
            }
        }
    }

    fun updateRiskLimits(
        context: Context,
        maxPerTradeSol: Double,
        dailyLimitSol: Double,
        maxSlippageBps: Int,
        biometricThresholdSol: Double
    ) {
        val prefs = context.getSharedPreferences("astra_risk_limits", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("max_per_trade", maxPerTradeSol.toString())
            .putString("daily_limit", dailyLimitSol.toString())
            .putInt("max_slippage_bps", maxSlippageBps)
            .putString("biometric_threshold", biometricThresholdSol.toString())
            .apply()

        _uiState.update { it.copy(
            maxPerTradeSol = maxPerTradeSol,
            dailyLimitSol = dailyLimitSol,
            maxSlippageBps = maxSlippageBps,
            biometricThresholdSol = biometricThresholdSol,
            lastActionMessage = "RISK_LIMITS_UPDATED"
        ) }
    }

    fun toggleKillSwitch(engage: Boolean) {
        _uiState.update { it.copy(isTogglingKillSwitch = true) }
        val backendUrl = sessionManager.getBackendUrl()

        viewModelScope.launch {
            val result = apiClient.setKillSwitch(backendUrl, engage)
            result.fold(
                onSuccess = { activeState ->
                    _uiState.update { it.copy(
                        isKillSwitchEngaged = activeState,
                        isWalletRevoked = activeState,
                        isTogglingKillSwitch = false,
                        lastActionMessage = if (activeState) "EMERGENCY_KILL_SWITCH_ENGAGED" else "SYSTEM_DISENGAGED_NORMAL_OPS"
                    ) }
                },
                onFailure = { err ->
                    // Fallback to local state if backend unreachable
                    _uiState.update { it.copy(
                        isKillSwitchEngaged = engage,
                        isWalletRevoked = engage,
                        isTogglingKillSwitch = false,
                        lastActionMessage = "Toggled locally (${err.message})"
                    ) }
                }
            )
        }
    }

    fun approveTransaction(approvalId: String) {
        _uiState.update { state ->
            val updated = state.pendingApprovals.filterNot { it.id == approvalId }
            state.copy(
                pendingApprovals = updated,
                lastActionMessage = "TRANSACTION_APPROVED_AND_EXECUTED"
            )
        }
    }

    fun rejectTransaction(approvalId: String) {
        _uiState.update { state ->
            val updated = state.pendingApprovals.filterNot { it.id == approvalId }
            state.copy(
                pendingApprovals = updated,
                lastActionMessage = "TRANSACTION_REJECTED_BY_USER"
            )
        }
    }
}
