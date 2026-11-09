package com.astra.agent.device.wallet

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

enum class SigningMode(val label: String, val isInternal: Boolean) {
    HARDWARE_KEYSTORE("Android Hardware Keystore", true),
    PHANTOM("Phantom Mobile App", false),
    SOLFLARE("Solflare Mobile App", false),
}

data class SupportedWallet(
    val name: String,
    val packageName: String,
    val scheme: String,
    val iconEmoji: String,
    val isInstalled: Boolean,
)

object ExternalWalletManager {

    const val PACKAGE_PHANTOM = "app.phantom"
    const val PACKAGE_SOLFLARE = "com.solflare.mobile"

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun getDetectedWallets(context: Context): List<SupportedWallet> {
        val phantomInstalled = isPackageInstalled(context, PACKAGE_PHANTOM)
        val solflareInstalled = isPackageInstalled(context, PACKAGE_SOLFLARE)

        return listOf(
            SupportedWallet(
                name = "Phantom",
                packageName = PACKAGE_PHANTOM,
                scheme = "phantom://v1/",
                iconEmoji = "👻",
                isInstalled = phantomInstalled
            ),
            SupportedWallet(
                name = "Solflare",
                packageName = PACKAGE_SOLFLARE,
                scheme = "solflare://v1/",
                iconEmoji = "☀️",
                isInstalled = solflareInstalled
            )
        )
    }

    fun buildPhantomConnectIntent(
        appCluster: String = "mainnet-beta",
        appUrl: String = "https://astra.trade",
        redirectUrl: String = "astra://onConnect"
    ): Intent {
        val uri = Uri.parse("https://phantom.app/ul/v1/connect").buildUpon()
            .appendQueryParameter("app_url", appUrl)
            .appendQueryParameter("dapp_encryption_public_key", "ASTRA_DAPP_PUBKEY")
            .appendQueryParameter("redirect_link", redirectUrl)
            .appendQueryParameter("cluster", appCluster)
            .build()

        return Intent(Intent.ACTION_VIEW, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    fun buildSignTransactionIntent(
        walletScheme: String,
        transactionBase64: String,
        redirectUrl: String = "astra://onSign"
    ): Intent {
        val uri = Uri.parse(walletScheme).buildUpon()
            .appendPath("signAndSendTransaction")
            .appendQueryParameter("transaction", transactionBase64)
            .appendQueryParameter("redirect_link", redirectUrl)
            .build()

        return Intent(Intent.ACTION_VIEW, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    fun openPlayStoreForWallet(context: Context, packageName: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(webIntent)
        }
    }
}

