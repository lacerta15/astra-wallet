package com.astra.agent.device

import com.astra.agent.device.commands.DeviceCommandExecutor
import com.astra.agent.device.launcher.AppLauncher
import com.astra.agent.device.notifications.AstraNotificationListener
import com.astra.agent.device.screen.ScreenCaptureManager
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeviceAgentTest {

    @Before
    fun setUp() {
        ScreenCaptureManager.clearConsent()
        AstraNotificationListener.clearNotifications()
    }

    @Test
    fun appLauncher_resolvesAliasesCorrectly() {
        assertEquals("org.telegram.messenger", AppLauncher.resolvePackage("telegram"))
        assertEquals("com.android.settings", AppLauncher.resolvePackage("settings"))
        assertEquals("app.phantom", AppLauncher.resolvePackage("phantom"))
        assertEquals("com.solflare.mobile", AppLauncher.resolvePackage("solflare"))
        assertEquals("com.twitter.android", AppLauncher.resolvePackage("x"))
        assertEquals("com.twitter.android", AppLauncher.resolvePackage("twitter"))
        assertEquals("custom.package.name", AppLauncher.resolvePackage("custom.package.name"))
    }

    @Test
    fun notificationListener_redactsOtpCodes() {
        val input = "Your login verification code is 482910. Do not share this with anyone."
        val (filtered, isRedacted) = AstraNotificationListener.applyPrivacyFilter(input, input)

        assertTrue(isRedacted)
        assertFalse(filtered.contains("482910"))
        assertTrue(filtered.contains("[PROTECTED_OTP_CODE]"))
    }

    @Test
    fun notificationListener_redactsSeedPhrasesAndPrivateKeys() {
        val input = "Backup your recovery phrase: apple banana orange cherry tree sun dog cat moon star lake river"
        val (filtered, isRedacted) = AstraNotificationListener.applyPrivacyFilter(input, input)

        assertTrue(isRedacted)
        assertEquals("[PROTECTED: CREDENTIAL_REDACTED]", filtered)
    }

    @Test
    fun notificationListener_preservesBenignNotifications() {
        val input = "Solana token SOL surged +15% in the last 24 hours."
        val (filtered, isRedacted) = AstraNotificationListener.applyPrivacyFilter(input, input)

        assertFalse(isRedacted)
        assertEquals(input, filtered)
    }

    @Test
    fun screenCaptureManager_consentLifecycle() {
        assertFalse(ScreenCaptureManager.hasConsent())
        ScreenCaptureManager.clearConsent()
        assertFalse(ScreenCaptureManager.hasConsent())
    }

    @Test
    fun deviceCommandExecutor_echoAction_succeeds() = runTest {
        val payload = JSONObject().apply {
            put("message", "hello_astra_agent")
        }

        val result = DeviceCommandExecutor.executeCommand(null, "ECHO", payload)

        assertEquals("SUCCESS", result.status)
        assertEquals("hello_astra_agent", result.result.getString("echo"))
        assertTrue(result.result.has("received_timestamp"))
    }

    @Test
    fun deviceCommandExecutor_unknownAction_fails() = runTest {
        val result = DeviceCommandExecutor.executeCommand(null, "NON_EXISTENT_ACTION", JSONObject())

        assertEquals("FAILED", result.status)
        assertNotNull(result.error)
        assertTrue(result.error!!.contains("UNKNOWN_ACTION"))
    }

    @Test
    fun deviceCommandExecutor_readScreenWithoutAccessibility_isBlocked() = runTest {
        val result = DeviceCommandExecutor.executeCommand(null, "READ_SCREEN", JSONObject())

        assertEquals("BLOCKED", result.status)
        assertEquals("PERMISSION_REQUIRED: ACCESSIBILITY", result.error)
        assertTrue(result.result.getBoolean("blocked"))
    }

    @Test
    fun deviceCommandExecutor_captureScreenWithoutConsent_isBlocked() = runTest {
        val result = DeviceCommandExecutor.executeCommand(null, "CAPTURE_SCREEN", JSONObject())

        assertEquals("BLOCKED", result.status)
        assertEquals("PERMISSION_REQUIRED: SCREEN_CAPTURE_CONSENT", result.error)
        assertTrue(result.result.getBoolean("blocked"))
    }

    @Test
    fun deviceCommandExecutor_readNotificationsWithoutPermission_isBlocked() = runTest {
        val result = DeviceCommandExecutor.executeCommand(null, "READ_NOTIFICATIONS", JSONObject())

        assertEquals("BLOCKED", result.status)
        assertEquals("PERMISSION_REQUIRED: NOTIFICATION_LISTENER", result.error)
        assertTrue(result.result.getBoolean("blocked"))
    }
}
