package com.astra.agent

import android.app.Application
import coil.Coil
import coil.ImageLoader
import com.astra.agent.core.i18n.LanguageManager
import com.astra.agent.data.AstraApiClient
import com.astra.agent.data.DeviceWebSocketClient
import com.astra.agent.data.SessionManager

class AstraApplication : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var apiClient: AstraApiClient
        private set

    lateinit var webSocketClient: DeviceWebSocketClient
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        sessionManager = SessionManager(this)
        LanguageManager.init(this)
        apiClient = AstraApiClient()
        webSocketClient = DeviceWebSocketClient(this)

        val imageLoader = ImageLoader.Builder(this)
            .okHttpClient(apiClient.client)
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
        Coil.setImageLoader(imageLoader)
    }

    companion object {
        lateinit var instance: AstraApplication
            private set
    }
}
