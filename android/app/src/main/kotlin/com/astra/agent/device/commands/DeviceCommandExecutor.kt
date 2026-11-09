package com.astra.agent.device.commands

import android.content.Context
import com.astra.agent.device.accessibility.AstraAccessibilityService
import com.astra.agent.device.launcher.AppLauncher
import com.astra.agent.device.notifications.AstraNotificationListener
import com.astra.agent.device.permissions.PermissionManager
import com.astra.agent.device.screen.ScreenCaptureManager
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume

data class CommandExecutionResult(
    val status: String,
    val result: JSONObject = JSONObject(),
    val error: String? = null
)

object DeviceCommandExecutor {

    suspend fun executeCommand(
        context: Context? = null,
        action: String,
        payload: JSONObject
    ): CommandExecutionResult {
        return when (action.uppercase()) {
            "ECHO" -> executeEcho(payload)
            "STATUS_REFRESH" -> executeStatusRefresh(context)
            "LATENCY_PROBE" -> executeLatencyProbe()
            "OPEN_APP" -> executeOpenApp(context, payload)
            "READ_SCREEN" -> executeReadScreen(context, payload)
            "TAP_ELEMENT" -> executeTapElement(context, payload)
            "TYPE_TEXT" -> executeTypeText(context, payload)
            "SWIPE" -> executeSwipe(context, payload)
            "READ_NOTIFICATIONS" -> executeReadNotifications(context, payload)
            "CAPTURE_SCREEN" -> executeCaptureScreen(payload)
            "SEND_WHATSAPP" -> executeSendWhatsApp(context, payload)
            else -> CommandExecutionResult(
                status = "FAILED",
                error = "UNKNOWN_ACTION: Unsupported device action '$action'"
            )
        }
    }

    private fun executeEcho(payload: JSONObject): CommandExecutionResult {
        val result = JSONObject().apply {
            put("echo", payload.optString("message", payload.toString()))
            put("received_timestamp", System.currentTimeMillis())
        }
        return CommandExecutionResult(status = "SUCCESS", result = result)
    }

    private fun executeStatusRefresh(context: Context?): CommandExecutionResult {
        val accessibilityActive = AstraAccessibilityService.isConnected()
        val notificationsActive = context?.let { PermissionManager.isNotificationListenerGranted(it) } ?: false
        val screenCaptureConsent = ScreenCaptureManager.hasConsent()

        val result = JSONObject().apply {
            put("accessibility_connected", accessibilityActive)
            put("notification_listener_granted", notificationsActive)
            put("screen_capture_consent", screenCaptureConsent)
            put("status", "HEALTHY")
            put("timestamp", System.currentTimeMillis())
        }
        return CommandExecutionResult(status = "SUCCESS", result = result)
    }

    private fun executeLatencyProbe(): CommandExecutionResult {
        val result = JSONObject().apply {
            put("probe_received_at", System.currentTimeMillis())
        }
        return CommandExecutionResult(status = "SUCCESS", result = result)
    }

    private fun executeOpenApp(context: Context?, payload: JSONObject): CommandExecutionResult {
        if (context == null) {
            return CommandExecutionResult(
                status = "FAILED",
                error = "CONTEXT_UNAVAILABLE: Context required to launch applications"
            )
        }
        val target = payload.optString("package_name").takeIf { it.isNotBlank() }
            ?: payload.optString("app").takeIf { it.isNotBlank() }
            ?: payload.optString("target").takeIf { it.isNotBlank() }
            ?: ""

        if (target.isBlank()) {
            return CommandExecutionResult(
                status = "FAILED",
                error = "INVALID_ARGUMENT: Target package name or app alias is required"
            )
        }

        val launchResult = AppLauncher.launchApp(context, target)
        val result = JSONObject().apply {
            put("package_name", launchResult.packageName)
            put("message", launchResult.message)
            put("success", launchResult.success)
        }

        return if (launchResult.success) {
            CommandExecutionResult(status = "SUCCESS", result = result)
        } else {
            CommandExecutionResult(
                status = "FAILED",
                error = launchResult.message,
                result = result
            )
        }
    }

    private fun executeReadScreen(context: Context?, payload: JSONObject): CommandExecutionResult {
        val service = AstraAccessibilityService.instance
        if (service == null) {
            val result = JSONObject().apply {
                put("blocked", true)
                put("permission", "ACCESSIBILITY")
                put("reason", "Accessibility service must be enabled in Android Settings to observe screen")
            }
            return CommandExecutionResult(
                status = "BLOCKED",
                error = "PERMISSION_REQUIRED: ACCESSIBILITY",
                result = result
            )
        }

        val filterText = payload.optString("filter", "").takeIf { it.isNotEmpty() }
        val screenJson = service.readScreenHierarchy(filterText)
        return CommandExecutionResult(status = "SUCCESS", result = screenJson)
    }

    private suspend fun executeTapElement(context: Context?, payload: JSONObject): CommandExecutionResult {
        val service = AstraAccessibilityService.instance
        if (service == null) {
            val result = JSONObject().apply {
                put("blocked", true)
                put("permission", "ACCESSIBILITY")
                put("reason", "Accessibility service must be enabled in Android Settings to perform tap")
            }
            return CommandExecutionResult(
                status = "BLOCKED",
                error = "PERMISSION_REQUIRED: ACCESSIBILITY",
                result = result
            )
        }

        val targetText = payload.optString("text", "").takeIf { it.isNotEmpty() }
        val targetId = payload.optString("view_id", "").takeIf { it.isNotEmpty() }
        val x = if (payload.has("x")) payload.getDouble("x").toFloat() else null
        val y = if (payload.has("y")) payload.getDouble("y").toFloat() else null

        if (targetText == null && targetId == null && (x == null || y == null)) {
            return CommandExecutionResult(
                status = "FAILED",
                error = "INVALID_ARGUMENT: Must supply either 'text', 'view_id', or ('x', 'y') coordinates"
            )
        }

        val tapOutcome: Pair<Boolean, String?> = withTimeoutOrNull(4000L) {
            suspendCancellableCoroutine<Pair<Boolean, String?>> { continuation ->
                service.tapElement(targetText, targetId, x, y) { success, message ->
                    if (continuation.isActive) {
                        continuation.resume(Pair(success, message))
                    }
                }
            }
        } ?: Pair(false, "Tap gesture timed out")

        val (success, message) = tapOutcome
        val result = JSONObject().apply {
            put("message", message)
            put("success", success)
        }

        return if (success) {
            CommandExecutionResult(status = "SUCCESS", result = result)
        } else {
            val isBlocked = message?.contains("Action blocked", ignoreCase = true) == true
            CommandExecutionResult(
                status = if (isBlocked) "BLOCKED" else "FAILED",
                error = message,
                result = result
            )
        }
    }

    private fun executeTypeText(context: Context?, payload: JSONObject): CommandExecutionResult {
        val service = AstraAccessibilityService.instance
        if (service == null) {
            val result = JSONObject().apply {
                put("blocked", true)
                put("permission", "ACCESSIBILITY")
                put("reason", "Accessibility service must be enabled in Android Settings to enter text")
            }
            return CommandExecutionResult(
                status = "BLOCKED",
                error = "PERMISSION_REQUIRED: ACCESSIBILITY",
                result = result
            )
        }

        val targetId = payload.optString("view_id", "").takeIf { it.isNotEmpty() }
        val text = payload.optString("text", "")
        if (text.isEmpty()) {
            return CommandExecutionResult(
                status = "FAILED",
                error = "INVALID_ARGUMENT: 'text' parameter cannot be empty"
            )
        }

        val (success, message) = service.typeText(targetId, text)
        val result = JSONObject().apply {
            put("message", message)
            put("success", success)
        }

        return if (success) {
            CommandExecutionResult(status = "SUCCESS", result = result)
        } else {
            val isBlocked = message?.contains("Action blocked", ignoreCase = true) == true
            CommandExecutionResult(
                status = if (isBlocked) "BLOCKED" else "FAILED",
                error = message,
                result = result
            )
        }
    }

    private suspend fun executeSwipe(context: Context?, payload: JSONObject): CommandExecutionResult {
        val service = AstraAccessibilityService.instance
        if (service == null) {
            val result = JSONObject().apply {
                put("blocked", true)
                put("permission", "ACCESSIBILITY")
                put("reason", "Accessibility service must be enabled in Android Settings to perform swipe")
            }
            return CommandExecutionResult(
                status = "BLOCKED",
                error = "PERMISSION_REQUIRED: ACCESSIBILITY",
                result = result
            )
        }

        if (!payload.has("start_x") || !payload.has("start_y") || !payload.has("end_x") || !payload.has("end_y")) {
            return CommandExecutionResult(
                status = "FAILED",
                error = "INVALID_ARGUMENT: Swipe requires 'start_x', 'start_y', 'end_x', and 'end_y'"
            )
        }

        val startX = payload.getDouble("start_x").toFloat()
        val startY = payload.getDouble("start_y").toFloat()
        val endX = payload.getDouble("end_x").toFloat()
        val endY = payload.getDouble("end_y").toFloat()
        val durationMs = payload.optLong("duration_ms", 300L)

        val swipeOutcome: Pair<Boolean, String?> = withTimeoutOrNull(4000L) {
            suspendCancellableCoroutine<Pair<Boolean, String?>> { continuation ->
                service.performSwipe(startX, startY, endX, endY, durationMs) { success, message ->
                    if (continuation.isActive) {
                        continuation.resume(Pair(success, message))
                    }
                }
            }
        } ?: Pair(false, "Swipe gesture timed out")

        val (success, message) = swipeOutcome
        val result = JSONObject().apply {
            put("message", message)
            put("success", success)
        }

        return if (success) {
            CommandExecutionResult(status = "SUCCESS", result = result)
        } else {
            CommandExecutionResult(status = "FAILED", error = message, result = result)
        }
    }

    private fun executeReadNotifications(context: Context?, payload: JSONObject): CommandExecutionResult {
        val isGranted = context?.let { PermissionManager.isNotificationListenerGranted(it) } ?: false
        if (!isGranted) {
            val result = JSONObject().apply {
                put("blocked", true)
                put("permission", "NOTIFICATION_LISTENER")
                put("reason", "Notification access must be granted in Android Settings to read notifications")
            }
            return CommandExecutionResult(
                status = "BLOCKED",
                error = "PERMISSION_REQUIRED: NOTIFICATION_LISTENER",
                result = result
            )
        }

        val filterPackage = payload.optString("package", "").takeIf { it.isNotEmpty() }
        val limit = payload.optInt("limit", 10).coerceIn(1, 30)

        val notifications = AstraNotificationListener.getRecentNotifications(filterPackage, limit)
        val array = JSONArray()
        for (item in notifications) {
            val itemJson = JSONObject().apply {
                put("id", item.id)
                put("package", item.packageName)
                put("title", item.title)
                put("text", item.text)
                put("timestamp", item.timestamp)
                put("is_redacted", item.isRedacted)
            }
            array.put(itemJson)
        }

        val result = JSONObject().apply {
            put("count", array.length())
            put("notifications", array)
        }
        return CommandExecutionResult(status = "SUCCESS", result = result)
    }

    private fun executeCaptureScreen(payload: JSONObject): CommandExecutionResult {
        val hasConsent = ScreenCaptureManager.hasConsent()
        if (!hasConsent) {
            val result = JSONObject().apply {
                put("blocked", true)
                put("permission", "SCREEN_CAPTURE_CONSENT")
                put("reason", "Screen capture requires explicit one-time user consent via system prompt")
            }
            return CommandExecutionResult(
                status = "BLOCKED",
                error = "PERMISSION_REQUIRED: SCREEN_CAPTURE_CONSENT",
                result = result
            )
        }

        val result = JSONObject().apply {
            put("consent_active", true)
            put("message", "MediaProjection consent active and ready for capture")
        }
        return CommandExecutionResult(status = "SUCCESS", result = result)
    }

    private fun executeSendWhatsApp(context: Context?, payload: JSONObject): CommandExecutionResult {
        if (context == null) {
            return CommandExecutionResult(
                status = "FAILED",
                error = "CONTEXT_UNAVAILABLE: Context required to execute WhatsApp command"
            )
        }
        val targetPhone = payload.optString("phone").takeIf { it.isNotBlank() }
            ?: payload.optString("contact").takeIf { it.isNotBlank() }
            ?: payload.optString("target").takeIf { it.isNotBlank() }
        val message = payload.optString("message").takeIf { it.isNotBlank() }
            ?: payload.optString("text").takeIf { it.isNotBlank() }

        val launchResult = AppLauncher.launchWhatsAppChat(context, targetPhone, message)
        val result = JSONObject().apply {
            put("package_name", launchResult.packageName)
            put("message", launchResult.message)
            put("success", launchResult.success)
            put("target", targetPhone ?: "DEFAULT")
        }

        return if (launchResult.success) {
            CommandExecutionResult(status = "SUCCESS", result = result)
        } else {
            CommandExecutionResult(
                status = "FAILED",
                error = launchResult.message,
                result = result
            )
        }
    }
}
