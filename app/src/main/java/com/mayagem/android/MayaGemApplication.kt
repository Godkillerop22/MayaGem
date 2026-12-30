package com.mayagem.android

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class MayaGemApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val coreChannel = NotificationChannel(
                CHANNEL_CORE,
                "MayaGem Core Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background event triggers, voice engine, and assistant service"
            }
            val alertChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "MayaGem Announcements",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Proactive announcements, reminders, and SOS alerts"
            }
            manager.createNotificationChannel(coreChannel)
            manager.createNotificationChannel(alertChannel)
        }
    }

    companion object {
        const val CHANNEL_CORE = "mayagem_core"
        const val CHANNEL_ALERTS = "mayagem_alerts"
    }
}
