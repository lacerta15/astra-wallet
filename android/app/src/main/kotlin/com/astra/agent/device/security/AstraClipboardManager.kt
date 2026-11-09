package com.astra.agent.device.security

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * OWASP MASVS-PRIVACY-2: Sensitive Clipboard Manager.
 * 1. Attaches ClipDescription.EXTRA_IS_SENSITIVE on Android 13+ (API 33+) to suppress plaintext toast previews.
 * 2. Automatically purges private keys / recovery phrases from system clipboard after a safety timeout (default 60s).
 */
object AstraClipboardManager {
    private var clearJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    fun copySensitiveText(
        context: Context,
        label: String,
        text: String,
        autoClearSeconds: Int = 60,
        onCopied: (() -> Unit)? = null
    ) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = ClipData.newPlainText(label, text).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
        }
        clipboard.setPrimaryClip(clip)
        onCopied?.invoke()

        // Cancel previous timer if any
        clearJob?.cancel()
        clearJob = scope.launch {
            delay(autoClearSeconds * 1000L)
            clearIfMatching(clipboard, text)
        }
    }

    fun copyPublicAddress(
        context: Context,
        label: String = "Solana Address",
        address: String,
        onCopied: (() -> Unit)? = null
    ) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = ClipData.newPlainText(label, address)
        clipboard.setPrimaryClip(clip)
        onCopied?.invoke()
    }

    private fun clearIfMatching(clipboard: ClipboardManager, originalText: String) {
        try {
            val primaryClip = clipboard.primaryClip
            if (primaryClip != null && primaryClip.itemCount > 0) {
                val currentText = primaryClip.getItemAt(0)?.text?.toString()
                if (currentText == originalText) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        clipboard.clearPrimaryClip()
                    } else {
                        clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore clipboard access exceptions if app is in background
        }
    }
}

