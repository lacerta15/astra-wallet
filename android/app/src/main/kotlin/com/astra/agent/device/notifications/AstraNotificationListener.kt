package com.astra.agent.device.notifications

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.concurrent.ConcurrentLinkedDeque
import java.util.regex.Pattern

data class FilteredNotification(
    val id: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val isRedacted: Boolean
)

class AstraNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (instance == this) {
            instance = null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val notification = sbn.notification ?: return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""

        val rawBody = if (bigText.isNotEmpty()) bigText else text
        if (title.isEmpty() && rawBody.isEmpty()) return

        val (filteredText, isRedacted) = applyPrivacyFilter("$title $rawBody", rawBody)

        val record = FilteredNotification(
            id = "${sbn.packageName}_${sbn.id}_${sbn.postTime}",
            packageName = sbn.packageName,
            title = filterTextSnippet(title),
            text = filteredText,
            timestamp = sbn.postTime,
            isRedacted = isRedacted
        )

        recentNotifications.addFirst(record)
        while (recentNotifications.size > MAX_BUFFER_SIZE) {
            recentNotifications.removeLast()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Handled if necessary for real-time tracking
    }

    companion object {
        private const val MAX_BUFFER_SIZE = 30
        private val recentNotifications = ConcurrentLinkedDeque<FilteredNotification>()

        var instance: AstraNotificationListener? = null
            private set

        fun isConnected(): Boolean = instance != null

        // Security Patterns
        private val OTP_TRIGGER_PATTERN = Pattern.compile(
            "(?i)\\b(otp|code|kode|pin|verification|verifikasi|auth|login|password|sandi)\\b"
        )
        private val CODE_NUMBER_PATTERN = Pattern.compile("\\b\\d{4,8}\\b")
        private val SEED_PHRASE_PATTERN = Pattern.compile(
            "(?i)\\b(seed phrase|recovery phrase|secret key|private key|mnemonic|frasa pemulihan)\\b.*"
        )

        /**
         * Strict privacy filter:
         * 1. Redacts any OTP / verification codes.
         * 2. Redacts private keys, recovery phrases, or mnemonics.
         * 3. Prevents leakage of financial credentials into agent observation loops.
         */
        fun applyPrivacyFilter(fullContent: String, body: String): Pair<String, Boolean> {
            var filtered = body
            var redacted = false

            // Check for seed phrases or private keys
            if (SEED_PHRASE_PATTERN.matcher(fullContent).find()) {
                filtered = "[PROTECTED: CREDENTIAL_REDACTED]"
                return Pair(filtered, true)
            }

            // Check for OTP triggers
            if (OTP_TRIGGER_PATTERN.matcher(fullContent).find()) {
                val matcher = CODE_NUMBER_PATTERN.matcher(filtered)
                if (matcher.find()) {
                    filtered = matcher.replaceAll("[PROTECTED_OTP_CODE]")
                    redacted = true
                }
            }

            return Pair(filtered, redacted)
        }

        private fun filterTextSnippet(title: String): String {
            if (SEED_PHRASE_PATTERN.matcher(title).find()) {
                return "[PROTECTED_TITLE]"
            }
            return title
        }

        fun getRecentNotifications(
            filterPackage: String? = null,
            limit: Int = 10
        ): List<FilteredNotification> {
            val list = recentNotifications.toList()
            val filtered = if (!filterPackage.isNullOrEmpty()) {
                list.filter { it.packageName.contains(filterPackage, ignoreCase = true) }
            } else {
                list
            }
            return filtered.take(limit.coerceIn(1, MAX_BUFFER_SIZE))
        }

        fun clearNotifications() {
            recentNotifications.clear()
        }

        // For testing/mocking injection
        fun recordForTesting(notification: FilteredNotification) {
            recentNotifications.addFirst(notification)
        }
    }
}
