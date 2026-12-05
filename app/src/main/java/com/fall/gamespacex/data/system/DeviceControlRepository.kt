package com.fall.gamespacex.data.system

import android.app.GameManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.fall.gamespacex.data.model.PerformanceProfile

data class PermissionStatus(
    val canDrawOverlays: Boolean,
    val canWriteSettings: Boolean,
    val hasDndPolicyAccess: Boolean
)

data class BoostExecutionReport(
    val profileApplied: PerformanceProfile,
    val dndActivated: Boolean,
    val brightnessAdjusted: Boolean,
    val gameManagerHint: String,
    val availableRamMbAfter: Long
)

class DeviceControlRepository(
    private val context: Context,
    private val monitorRepository: SystemMonitorRepository
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun getPermissionStatus(): PermissionStatus = PermissionStatus(
        canDrawOverlays = Settings.canDrawOverlays(context),
        canWriteSettings = Settings.System.canWrite(context),
        hasDndPolicyAccess = notificationManager.isNotificationPolicyAccessGranted
    )

    fun isDndEnabled(): Boolean {
        val filter = notificationManager.currentInterruptionFilter
        return filter != NotificationManager.INTERRUPTION_FILTER_ALL
    }

    fun setDndEnabled(enabled: Boolean): Boolean {
        if (!notificationManager.isNotificationPolicyAccessGranted) return false
        notificationManager.setInterruptionFilter(
            if (enabled) NotificationManager.INTERRUPTION_FILTER_PRIORITY
            else NotificationManager.INTERRUPTION_FILTER_ALL
        )
        return true
    }

    fun getBrightnessPercent(): Int {
        val raw = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (_: Settings.SettingNotFoundException) {
            180
        }
        return ((raw * 100) / 255).coerceIn(0, 100)
    }

    fun setBrightnessPercent(percent: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        val clamped = percent.coerceIn(5, 100)
        val rawValue = ((clamped / 100f) * 255f).toInt().coerceIn(10, 255)
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            rawValue
        )
        return true
    }

    fun getMediaVolumePercent(): Int {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return ((current * 100) / max).coerceIn(0, 100)
    }

    fun setMediaVolumePercent(percent: Int) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    /**
     * Executes genuine Android-permitted optimizations:
     * 1. Clears internal app cache & suggests GC
     * 2. Applies DND if policy permission granted and profile/flag requests it
     * 3. Adjusts screen brightness if WRITE_SETTINGS granted
     * 4. Reads Android 12+ GameManager mode status (setting game mode requires system/game-owned APIs)
     */
    fun runOneTapBoost(profile: PerformanceProfile, forceDnd: Boolean = false): BoostExecutionReport {
        context.cacheDir?.deleteRecursively()
        System.gc()

        val dndResult = if (profile.enableDndByDefault || forceDnd) {
            setDndEnabled(true)
        } else {
            false
        }

        val brightnessResult = setBrightnessPercent(profile.targetBrightnessPercent)

        val gameManagerHint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val gm = context.getSystemService(GameManager::class.java)
            when (gm?.gameMode) {
                GameManager.GAME_MODE_PERFORMANCE -> "GameManager: Performance"
                GameManager.GAME_MODE_BATTERY -> "GameManager: Battery"
                GameManager.GAME_MODE_STANDARD -> "GameManager: Standard"
                else -> "GameManager: System Managed"
            }
        } else {
            "Profile Policy Active (API < 31)"
        }

        val ramAfter = monitorRepository.captureSnapshot().availableRamMb
        return BoostExecutionReport(
            profileApplied = profile,
            dndActivated = dndResult,
            brightnessAdjusted = brightnessResult,
            gameManagerHint = gameManagerHint,
            availableRamMbAfter = ramAfter
        )
    }

    fun createOverlayPermissionIntent(): Intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun createWriteSettingsIntent(): Intent = Intent(
        Settings.ACTION_MANAGE_WRITE_SETTINGS,
        Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun createDndPolicyIntent(): Intent = Intent(
        Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
