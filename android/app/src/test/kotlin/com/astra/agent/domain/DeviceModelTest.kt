package com.astra.agent.domain

import com.astra.agent.domain.model.AgentCommand
import com.astra.agent.domain.model.ConnectionStatus
import com.astra.agent.domain.model.DevicePairing
import com.astra.agent.domain.model.Telemetry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceModelTest {

    @Test
    fun telemetry_defaults_areSensible() {
        val tel = Telemetry()
        assertEquals(100, tel.batteryPct)
        assertEquals(4096, tel.memoryFreeMb)
        assertEquals("5G", tel.networkType)
        assertEquals(0L, tel.latencyMs)
    }

    @Test
    fun devicePairing_isPairedCheck() {
        val unpaired = DevicePairing(
            deviceId = "dev_01",
            deviceName = "POCO X6 Pro 5G",
            backendUrl = "http://localhost:8000",
            accessToken = null,
            refreshToken = null,
            isPaired = false
        )
        assertFalse(unpaired.isPaired)

        val paired = unpaired.copy(
            accessToken = "token_abc",
            refreshToken = "refresh_xyz",
            isPaired = true
        )
        assertTrue(paired.isPaired)
    }

    @Test
    fun agentCommand_creationAndProperties() {
        val cmd = AgentCommand(
            commandId = "cmd_12345",
            action = "ECHO",
            payloadJson = "{\"msg\":\"ping\"}",
            status = "SUCCESS",
            receivedAtMs = 1730641800000L,
            resultJson = "{\"echo\":\"ping\"}"
        )
        assertEquals("cmd_12345", cmd.commandId)
        assertEquals("ECHO", cmd.action)
        assertEquals("SUCCESS", cmd.status)
        assertEquals(1730641800000L, cmd.receivedAtMs)
    }

    @Test
    fun connectionStatus_enumCoverage() {
        val statuses = ConnectionStatus.values()
        assertTrue(statuses.contains(ConnectionStatus.DISCONNECTED))
        assertTrue(statuses.contains(ConnectionStatus.CONNECTING))
        assertTrue(statuses.contains(ConnectionStatus.CONNECTED))
        assertTrue(statuses.contains(ConnectionStatus.ERROR))
    }
}

