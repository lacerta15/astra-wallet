package com.astra.agent.ui.home

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.DeviceWebSocketClient
import com.astra.agent.data.SessionManager
import com.astra.agent.device.accessibility.AstraAccessibilityService
import com.astra.agent.device.commands.DeviceCommandExecutor
import com.astra.agent.device.permissions.PermissionManager
import com.astra.agent.device.screen.ScreenCaptureManager
import com.astra.agent.domain.model.AgentCommand
import com.astra.agent.domain.model.ConnectionStatus
import com.astra.agent.domain.model.DevicePairing
import com.astra.agent.domain.model.Telemetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

data class HomeUiState(
    val pairing: DevicePairing,
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val telemetry: Telemetry = Telemetry(),
    val commandLog: List<AgentCommand> = emptyList(),
    val pairingCodeInput: String = "",
    val backendUrlInput: String = "http://192.168.90.123:28820",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAccessibilityGranted: Boolean = false,
    val isNotificationListenerGranted: Boolean = false,
    val hasScreenCaptureConsent: Boolean = false,
)

class HomeViewModel(
    private val sessionManager: SessionManager,
    private val apiClient: AstraApiClient = AstraApiClient(),
    private val wsClient: DeviceWebSocketClient = DeviceWebSocketClient(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            pairing = sessionManager.getPairing(),
            backendUrlInput = sessionManager.getBackendUrl()
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Collect WebSocket connection updates
        viewModelScope.launch {
            wsClient.connectionStatus.collect { status ->
                _uiState.update { it.copy(connectionStatus = status) }
            }
        }

        // Collect Telemetry updates
        viewModelScope.launch {
            wsClient.telemetry.collect { tel ->
                _uiState.update { it.copy(telemetry = tel) }
            }
        }

        // Collect incoming commands from backend
        viewModelScope.launch {
            wsClient.commandEvents.collect { command ->
                _uiState.update {
                    val updatedList = listOf(command) + it.commandLog.take(29)
                    it.copy(commandLog = updatedList)
                }
            }
        }

        // Auto-connect if already paired
        val pairing = sessionManager.getPairing()
        if (pairing.isPaired && !pairing.accessToken.isNullOrEmpty()) {
            connectWebSocket()
        }
    }

    fun refreshPermissions(context: Context) {
        val accessibility = PermissionManager.isAccessibilityGranted(
            context,
            AstraAccessibilityService::class.java
        ) || AstraAccessibilityService.isConnected()
        val notifications = PermissionManager.isNotificationListenerGranted(context)
        val screenCapture = ScreenCaptureManager.hasConsent()

        _uiState.update {
            it.copy(
                isAccessibilityGranted = accessibility,
                isNotificationListenerGranted = notifications,
                hasScreenCaptureConsent = screenCapture
            )
        }
    }

    fun openAccessibilitySettings(context: Context) {
        PermissionManager.openAccessibilitySettings(context)
    }

    fun openNotificationSettings(context: Context) {
        PermissionManager.openNotificationListenerSettings(context)
    }

    fun testLocalCommand(context: Context, action: String) {
        viewModelScope.launch {
            val payload = when (action) {
                "READ_SCREEN" -> JSONObject().apply { put("filter", "") }
                "READ_NOTIFICATIONS" -> JSONObject().apply { put("limit", 5) }
                "OPEN_APP" -> JSONObject().apply { put("target", "settings") }
                else -> JSONObject()
            }

            val execution = DeviceCommandExecutor.executeCommand(context, action, payload)
            val command = AgentCommand(
                commandId = "local_test_${System.currentTimeMillis()}",
                action = action,
                payloadJson = payload.toString(),
                status = execution.status,
                receivedAtMs = System.currentTimeMillis(),
                resultJson = execution.result.toString()
            )
            _uiState.update {
                val updatedList = listOf(command) + it.commandLog.take(29)
                it.copy(commandLog = updatedList)
            }
        }
    }

    fun onPairingCodeChanged(code: String) {
        if (code.length <= 6) {
            _uiState.update { it.copy(pairingCodeInput = code, errorMessage = null) }
        }
    }

    fun onBackendUrlChanged(url: String) {
        _uiState.update { it.copy(backendUrlInput = url, errorMessage = null) }
    }

    fun pairDevice() {
        val code = _uiState.value.pairingCodeInput.trim()
        val backendUrl = _uiState.value.backendUrlInput.trim()

        if (code.length != 6) {
            _uiState.update { it.copy(errorMessage = "Pairing code must be 6 digits") }
            return
        }

        if (backendUrl.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Backend URL cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val deviceId = sessionManager.getOrCreateDeviceId()
            val deviceName = sessionManager.getDeviceName()
            val model = Build.MODEL ?: "POCO X6 Pro 5G"
            val osVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

            val result = apiClient.pairDevice(
                backendUrl = backendUrl,
                pairingCode = code,
                deviceId = deviceId,
                deviceName = deviceName,
                model = model,
                osVersion = osVersion
            )

            result.fold(
                onSuccess = { pairResult ->
                    sessionManager.savePairing(
                        backendUrl = backendUrl,
                        accessToken = pairResult.accessToken,
                        refreshToken = pairResult.refreshToken
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pairing = sessionManager.getPairing(),
                            pairingCodeInput = "",
                            successMessage = "Device paired successfully!"
                        )
                    }
                    connectWebSocket()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to pair device"
                        )
                    }
                }
            )
        }
    }

    fun connectWebSocket() {
        val pairing = sessionManager.getPairing()
        val token = pairing.accessToken ?: return
        val url = pairing.backendUrl

        wsClient.connect(
            backendUrl = url,
            accessToken = token,
            telemetrySupplier = {
                val runtime = Runtime.getRuntime()
                val freeMemMb = ((runtime.maxMemory() - runtime.totalMemory() + runtime.freeMemory()) / (1024 * 1024)).toInt()
                Telemetry(
                    batteryPct = 95,
                    memoryFreeMb = freeMemMb,
                    networkType = "5G",
                    latencyMs = _uiState.value.telemetry.latencyMs
                )
            }
        )
    }

    fun disconnectWebSocket() {
        wsClient.disconnect()
    }

    fun unpairDevice() {
        wsClient.disconnect()
        sessionManager.clear()
        _uiState.update {
            it.copy(
                pairing = sessionManager.getPairing(),
                commandLog = emptyList(),
                successMessage = null
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
