package com.fall.gamespacex

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.fall.gamespacex.data.local.GameSpaceDatabase
import com.fall.gamespacex.data.preferences.UserPreferencesRepository
import com.fall.gamespacex.data.system.DeviceControlRepository
import com.fall.gamespacex.data.system.GameScannerRepository
import com.fall.gamespacex.data.system.SystemMonitorRepository

class AppContainer(application: Application) {
    val database: GameSpaceDatabase by lazy { GameSpaceDatabase.getInstance(application) }
    val gameDao by lazy { database.gameDao() }
    val preferencesRepository by lazy { UserPreferencesRepository(application) }
    val gameScannerRepository by lazy { GameScannerRepository(application) }
    val systemMonitorRepository by lazy { SystemMonitorRepository(application) }
    val deviceControlRepository by lazy { DeviceControlRepository(application, systemMonitorRepository) }
}

class GameSpaceXApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val overlayChannel = NotificationChannel(
            CHANNEL_OVERLAY,
            getString(R.string.channel_overlay_name),
            NotificationManager.IMPORTANCE_LOW
        )
        val captureChannel = NotificationChannel(
            CHANNEL_CAPTURE,
            getString(R.string.channel_capture_name),
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(overlayChannel)
        manager.createNotificationChannel(captureChannel)
    }

    companion object {
        const val CHANNEL_OVERLAY = "gamespacex_overlay"
        const val CHANNEL_CAPTURE = "gamespacex_capture"
    }
}
