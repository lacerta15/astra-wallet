package com.astra.agent.device.launcher

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

data class AppLaunchResult(
    val success: Boolean,
    val packageName: String,
    val message: String
)

object AppLauncher {

    private val APP_ALIASES = mapOf(
        "settings" to "com.android.settings",
        "whatsapp" to "com.whatsapp",
        "wa" to "com.whatsapp",
        "whatsapp business" to "com.whatsapp.w4b",
        "telegram" to "org.telegram.messenger",
        "chrome" to "com.android.chrome",
        "phantom" to "app.phantom",
        "solflare" to "com.solflare.mobile",
        "x" to "com.twitter.android",
        "twitter" to "com.twitter.android",
        "youtube" to "com.google.android.youtube",
        "calculator" to "com.google.android.calculator",
        "camera" to "com.android.camera"
    )

    fun resolvePackage(target: String): String {
        val trimmed = target.trim().lowercase()
        return APP_ALIASES[trimmed] ?: target.trim()
    }

    fun launchApp(context: Context, target: String): AppLaunchResult {
        val packageName = resolvePackage(target)
        if (packageName.isBlank()) {
            return AppLaunchResult(
                success = false,
                packageName = "",
                message = "Target package name or alias cannot be empty"
            )
        }

        val packageManager = context.packageManager
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent == null) {
            return AppLaunchResult(
                success = false,
                packageName = packageName,
                message = "Target application '$packageName' is not installed or has no launchable Activity"
            )
        }

        return try {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            AppLaunchResult(
                success = true,
                packageName = packageName,
                message = "Application '$packageName' launched successfully"
            )
        } catch (e: ActivityNotFoundException) {
            AppLaunchResult(
                success = false,
                packageName = packageName,
                message = "Activity not found for package '$packageName': ${e.localizedMessage}"
            )
        } catch (e: SecurityException) {
            AppLaunchResult(
                success = false,
                packageName = packageName,
                message = "Permission denied while launching '$packageName': ${e.localizedMessage}"
            )
        } catch (e: Exception) {
            AppLaunchResult(
                success = false,
                packageName = packageName,
                message = "Failed to launch '$packageName': ${e.localizedMessage}"
            )
        }
    }

    fun isAppInstalled(context: Context, target: String): Boolean {
        val packageName = resolvePackage(target)
        return context.packageManager.getLaunchIntentForPackage(packageName) != null
    }

    /**
     * Dedicated WhatsApp Agent Execution:
     * Supports direct phone chat, pre-filled message, or launching WhatsApp app.
     */
    fun launchWhatsAppChat(
        context: Context,
        targetPhoneOrContact: String? = null,
        message: String? = null
    ): AppLaunchResult {
        return try {
            val cleanPhone = targetPhoneOrContact?.replace(Regex("[^0-9+]"), "")?.trim() ?: ""
            val encodedMsg = if (!message.isNullOrBlank()) {
                URLEncoder.encode(message.trim(), "UTF-8")
            } else ""

            val targetIntent: Intent? = when {
                cleanPhone.isNotEmpty() -> {
                    val phoneWithCountry = if (cleanPhone.startsWith("+")) {
                        cleanPhone.substring(1)
                    } else if (cleanPhone.startsWith("08")) {
                        "62" + cleanPhone.substring(1)
                    } else {
                        cleanPhone
                    }
                    val url = if (encodedMsg.isNotEmpty()) {
                        "https://api.whatsapp.com/send?phone=$phoneWithCountry&text=$encodedMsg"
                    } else {
                        "https://api.whatsapp.com/send?phone=$phoneWithCountry"
                    }
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        setPackage("com.whatsapp")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                !message.isNullOrBlank() -> {
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, message.trim())
                        setPackage("com.whatsapp")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                else -> {
                    context.packageManager.getLaunchIntentForPackage("com.whatsapp")?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    } ?: context.packageManager.getLaunchIntentForPackage("com.whatsapp.w4b")?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
            }

            if (targetIntent == null) {
                return AppLaunchResult(
                    success = false,
                    packageName = "com.whatsapp",
                    message = "WhatsApp is not installed on this device"
                )
            }

            context.startActivity(targetIntent)
            AppLaunchResult(
                success = true,
                packageName = "com.whatsapp",
                message = if (cleanPhone.isNotEmpty()) {
                    "WhatsApp chat opened for $cleanPhone"
                } else if (!message.isNullOrBlank()) {
                    "WhatsApp opened with prepared message: \"${message.take(30)}...\""
                } else {
                    "WhatsApp application launched"
                }
            )
        } catch (e: ActivityNotFoundException) {
            AppLaunchResult(
                success = false,
                packageName = "com.whatsapp",
                message = "WhatsApp activity not found: ${e.localizedMessage}"
            )
        } catch (e: Exception) {
            AppLaunchResult(
                success = false,
                packageName = "com.whatsapp",
                message = "Failed to open WhatsApp: ${e.localizedMessage}"
            )
        }
    }

    fun getRegisteredAliases(): Map<String, String> = APP_ALIASES
}
