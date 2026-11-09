package com.astra.agent.device.screen

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager

object ScreenCaptureManager {

    private var activeMediaProjection: MediaProjection? = null
    private var lastResultCode: Int? = null
    private var lastResultData: Intent? = null

    fun hasConsent(): Boolean {
        return activeMediaProjection != null || (lastResultCode == Activity.RESULT_OK && lastResultData != null)
    }

    fun createConsentIntent(context: Context): Intent {
        val projectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        return projectionManager.createScreenCaptureIntent()
    }

    fun onConsentResult(resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK && data != null) {
            lastResultCode = resultCode
            lastResultData = data
        } else {
            lastResultCode = null
            lastResultData = null
            activeMediaProjection?.stop()
            activeMediaProjection = null
        }
    }

    fun setMediaProjection(projection: MediaProjection?) {
        activeMediaProjection?.stop()
        activeMediaProjection = projection
    }

    fun getActiveMediaProjection(): MediaProjection? = activeMediaProjection

    fun clearConsent() {
        activeMediaProjection?.stop()
        activeMediaProjection = null
        lastResultCode = null
        lastResultData = null
    }
}
