package com.astra.agent.domain.model

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

data class DevicePairing(
    val deviceId: String,
    val deviceName: String,
    val backendUrl: String,
    val accessToken: String?,
    val refreshToken: String?,
    val isPaired: Boolean = false,
)

data class Telemetry(
    val batteryPct: Int = 100,
    val memoryFreeMb: Int = 4096,
    val networkType: String = "5G",
    val latencyMs: Long = 0,
    val lastPingTime: Long = 0,
)

data class AgentCommand(
    val commandId: String,
    val action: String,
    val payloadJson: String,
    val status: String,
    val receivedAtMs: Long,
    val resultJson: String? = null,
)

