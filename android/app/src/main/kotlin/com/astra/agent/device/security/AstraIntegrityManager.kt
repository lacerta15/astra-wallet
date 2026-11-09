package com.astra.agent.device.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.io.File

data class IntegrityCheckResult(
    val isSecure: Boolean,
    val isRooted: Boolean,
    val isDebuggerAttached: Boolean,
    val isEmulator: Boolean,
    val warnings: List<String>
)

/**
 * OWASP MASVS-RESILIENCE-1 & RESILIENCE-3: Device & Runtime Integrity Manager.
 * Checks for:
 * 1. Root / Superuser binaries & packages (Magisk, Superuser, Xposed)
 * 2. Unofficial / test-keys ROM builds
 * 3. Actively attached debuggers (anti-debugging)
 * 4. Android emulator environments
 */
object AstraIntegrityManager {

    private val ROOT_PATHS = arrayOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su",
        "/su/bin/su"
    )

    private val DANGEROUS_PACKAGES = arrayOf(
        "com.topjohnwu.magisk",
        "de.robv.android.xposed.installer",
        "com.noshufou.android.su",
        "com.thirdparty.superuser",
        "eu.chainfire.supersu",
        "com.koushikdutta.superuser"
    )

    fun checkIntegrity(context: Context): IntegrityCheckResult {
        val warnings = mutableListOf<String>()

        val isRooted = checkRootBinaries() || checkBuildTags() || checkDangerousPackages(context)
        if (isRooted) {
            warnings.add("PERINGATAN: Perangkat terdeteksi memiliki akses ROOT. Kunci pribadi rentan terhadap penyadapan memori.")
        }

        val isDebugger = checkDebugger()
        if (isDebugger) {
            warnings.add("PERINGATAN: Debugger aktif terhubung ke proses aplikasi.")
        }

        val isEmulator = checkEmulator()
        if (isEmulator) {
            warnings.add("INFO: Aplikasi berjalan di lingkungan Android Emulator.")
        }

        val isSecure = !isRooted && !isDebugger

        return IntegrityCheckResult(
            isSecure = isSecure,
            isRooted = isRooted,
            isDebuggerAttached = isDebugger,
            isEmulator = isEmulator,
            warnings = warnings
        )
    }

    private fun checkRootBinaries(): Boolean {
        for (path in ROOT_PATHS) {
            try {
                if (File(path).exists()) return true
            } catch (_: Exception) {}
        }
        return false
    }

    private fun checkBuildTags(): Boolean {
        val tags = Build.TAGS
        return tags != null && tags.contains("test-keys")
    }

    private fun checkDangerousPackages(context: Context): Boolean {
        val pm = context.packageManager
        for (pkg in DANGEROUS_PACKAGES) {
            try {
                pm.getPackageInfo(pkg, 0)
                return true
            } catch (_: PackageManager.NameNotFoundException) {
                // Not found, continue
            } catch (_: Exception) {}
        }
        return false
    }

    private fun checkDebugger(): Boolean {
        return Debug.isDebuggerConnected() || Debug.waitingForDebugger()
    }

    private fun checkEmulator(): Boolean {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
                Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.HARDWARE.contains("ranchu") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                Build.PRODUCT.contains("sdk_google") ||
                Build.PRODUCT.contains("google_sdk") ||
                Build.PRODUCT.contains("sdk") ||
                Build.PRODUCT.contains("sdk_x86") ||
                Build.PRODUCT.contains("vbox86p") ||
                Build.PRODUCT.contains("emulator") ||
                Build.PRODUCT.contains("simulator")
    }
}

