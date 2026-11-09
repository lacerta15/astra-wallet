package com.astra.agent.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.astra.agent.device.wallet.AstraKeystoreVault
import com.astra.agent.domain.model.DevicePairing
import java.util.UUID

class SessionManager(val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("astra_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_DEVICE_NAME = "device_name"
        private const val KEY_BACKEND_URL = "backend_url"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_IS_PAIRED = "is_paired"
    }

    fun getOrCreateDeviceId(): String {
        var id = prefs.getString(KEY_DEVICE_ID, null)
        if (id == null) {
            val randomSuffix = UUID.randomUUID().toString().substring(0, 6)
            val modelName = Build.MODEL.replace(" ", "").lowercase()
            id = "device-$modelName-$randomSuffix"
            prefs.edit().putString(KEY_DEVICE_ID, id).apply()
        }
        return id
    }

    fun getDeviceName(): String {
        val defaultName = if (Build.MODEL.startsWith(Build.MANUFACTURER, ignoreCase = true)) {
            Build.MODEL.replaceFirstChar { it.uppercase() }
        } else {
            "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
        }
        return prefs.getString(KEY_DEVICE_NAME, null) ?: defaultName
    }

    fun getBackendUrl(): String {
        return prefs.getString(KEY_BACKEND_URL, "http://192.168.90.123:28820") ?: "http://192.168.90.123:28820"
    }

    fun savePairing(backendUrl: String, accessToken: String, refreshToken: String) {
        val encAccess = AstraKeystoreVault.encrypt(accessToken)
        val encRefresh = AstraKeystoreVault.encrypt(refreshToken)
        prefs.edit()
            .putString(KEY_BACKEND_URL, backendUrl)
            .putString(KEY_ACCESS_TOKEN, encAccess)
            .putString(KEY_REFRESH_TOKEN, encRefresh)
            .putBoolean(KEY_IS_PAIRED, true)
            .apply()
    }

    fun updateAccessToken(accessToken: String) {
        val encAccess = AstraKeystoreVault.encrypt(accessToken)
        prefs.edit().putString(KEY_ACCESS_TOKEN, encAccess).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun getPairing(): DevicePairing {
        val rawAccess = prefs.getString(KEY_ACCESS_TOKEN, null)
        val rawRefresh = prefs.getString(KEY_REFRESH_TOKEN, null)
        val decryptedAccess = rawAccess?.let { AstraKeystoreVault.decrypt(it) }
        val decryptedRefresh = rawRefresh?.let { AstraKeystoreVault.decrypt(it) }

        return DevicePairing(
            deviceId = getOrCreateDeviceId(),
            deviceName = getDeviceName(),
            backendUrl = getBackendUrl(),
            accessToken = decryptedAccess,
            refreshToken = decryptedRefresh,
            isPaired = prefs.getBoolean(KEY_IS_PAIRED, false)
        )
    }
}

