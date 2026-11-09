package com.astra.agent.data

import android.content.Context
import com.astra.agent.AstraApplication
import com.astra.agent.device.commands.CommandExecutionResult
import com.astra.agent.device.commands.DeviceCommandExecutor
import com.astra.agent.domain.model.AgentCommand
import com.astra.agent.domain.model.ConnectionStatus
import com.astra.agent.domain.model.Telemetry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class DeviceWebSocketClient(
    private val context: Context? = null,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .pingInterval(10, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null
    private var isManualDisconnect = false

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _telemetry = MutableStateFlow(Telemetry())
    val telemetry: StateFlow<Telemetry> = _telemetry.asStateFlow()

    private val _commandEvents = MutableSharedFlow<AgentCommand>(extraBufferCapacity = 64)
    val commandEvents: SharedFlow<AgentCommand> = _commandEvents.asSharedFlow()

    private var currentBackendUrl: String? = null
    private var currentAccessToken: String? = null
    private var telemetryProvider: (() -> Telemetry)? = null
    private var reconnectBackoffMs = 1000L

    fun connect(
        backendUrl: String,
        accessToken: String,
        telemetrySupplier: () -> Telemetry
    ) {
        currentBackendUrl = backendUrl
        currentAccessToken = accessToken
        telemetryProvider = telemetrySupplier
        isManualDisconnect = false

        establishConnection()
    }

    private fun establishConnection() {
        val url = currentBackendUrl ?: return
        val token = currentAccessToken ?: return

        val wsUrl = url.trimEnd('/')
            .replace("http://", "ws://")
            .replace("https://", "wss://") + "/ws/device?token=$token"

        _connectionStatus.value = ConnectionStatus.CONNECTING

        val request = Request.Builder()
            .url(wsUrl)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reconnectBackoffMs = 1000L
                _connectionStatus.value = ConnectionStatus.CONNECTED
                startHeartbeat()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleIncomingMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                stopHeartbeat()
                if (!isManualDisconnect) {
                    scheduleReconnect()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _connectionStatus.value = ConnectionStatus.ERROR
                stopHeartbeat()
                if (!isManualDisconnect) {
                    scheduleReconnect()
                }
            }
        })
    }

    private fun handleIncomingMessage(text: String) {
        try {
            val json = JSONObject(text)
            val type = json.optString("type", "").uppercase()

            when (type) {
                "CONNECTION_ACK" -> {
                    _connectionStatus.value = ConnectionStatus.CONNECTED
                    sendHeartbeat()
                }
                "HEARTBEAT_ACK" -> {
                    val serverTime = json.optLong("server_time", 0)
                    val now = System.currentTimeMillis()
                    val latency = if (serverTime > 0) (now - serverTime).coerceAtLeast(1) else 12L
                    _telemetry.value = _telemetry.value.copy(
                        latencyMs = latency,
                        lastPingTime = now
                    )
                }
                "COMMAND_REQUEST" -> {
                    val commandId = json.getString("command_id")
                    val action = json.optString("action", "ECHO")
                    val payload = json.optJSONObject("payload") ?: JSONObject()

                    scope.launch {
                        val executionResult = executeDeviceCommand(action, payload)

                        // Dispatch correlated response
                        val responseJson = JSONObject().apply {
                            put("type", "COMMAND_RESPONSE")
                            put("correlation_id", commandId)
                            put("status", executionResult.status)
                            put("result", executionResult.result)
                            if (executionResult.error != null) {
                                put("error", executionResult.error)
                            }
                            put("timestamp", System.currentTimeMillis())
                        }
                        webSocket?.send(responseJson.toString())

                        // Notify local observers
                        val command = AgentCommand(
                            commandId = commandId,
                            action = action,
                            payloadJson = payload.toString(),
                            status = executionResult.status,
                            receivedAtMs = System.currentTimeMillis(),
                            resultJson = executionResult.result.toString()
                        )
                        _commandEvents.tryEmit(command)
                    }
                }
            }
        } catch (e: Exception) {
            // Log malformed message
        }
    }

    private suspend fun executeDeviceCommand(action: String, payload: JSONObject): CommandExecutionResult {
        val targetContext = context ?: runCatching { AstraApplication.instance }.getOrNull()
        return if (targetContext != null) {
            DeviceCommandExecutor.executeCommand(targetContext, action, payload)
        } else {
            // Fallback for isolated test environments without Application context
            when (action.uppercase()) {
                "ECHO" -> CommandExecutionResult(
                    status = "SUCCESS",
                    result = JSONObject().apply {
                        put("echo", payload.optString("message", payload.toString()))
                        put("received_timestamp", System.currentTimeMillis())
                    }
                )
                else -> CommandExecutionResult(
                    status = "FAILED",
                    error = "CONTEXT_UNAVAILABLE: Application context not available for device execution"
                )
            }
        }
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(15_000)
                sendHeartbeat()
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    private fun sendHeartbeat() {
        val tel = telemetryProvider?.invoke() ?: _telemetry.value
        val json = JSONObject().apply {
            put("type", "HEARTBEAT")
            put("timestamp", System.currentTimeMillis())
            put("telemetry", JSONObject().apply {
                put("battery_pct", tel.batteryPct)
                put("memory_free_mb", tel.memoryFreeMb)
                put("network_type", tel.networkType)
                put("latency_ms", tel.latencyMs)
                put("timestamp", System.currentTimeMillis())
            })
        }
        webSocket?.send(json.toString())
    }

    private fun scheduleReconnect() {
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(reconnectBackoffMs)
            reconnectBackoffMs = (reconnectBackoffMs * 2).coerceAtMost(16_000L)
            if (!isManualDisconnect && _connectionStatus.value != ConnectionStatus.CONNECTED) {
                establishConnection()
            }
        }
    }

    fun disconnect() {
        isManualDisconnect = true
        stopHeartbeat()
        reconnectJob?.cancel()
        webSocket?.close(1000, "User requested disconnect")
        webSocket = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }
}
