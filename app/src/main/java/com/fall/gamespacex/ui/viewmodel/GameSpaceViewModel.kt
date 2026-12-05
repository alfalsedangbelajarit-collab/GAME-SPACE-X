package com.fall.gamespacex.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fall.gamespacex.GameSpaceXApplication
import com.fall.gamespacex.data.local.GameEntity
import com.fall.gamespacex.data.local.GameSessionEntity
import com.fall.gamespacex.data.model.GameCategory
import com.fall.gamespacex.data.model.KnownGamesCatalog
import com.fall.gamespacex.data.model.PerformanceProfile
import com.fall.gamespacex.data.preferences.UserPreferences
import com.fall.gamespacex.data.system.BoostExecutionReport
import com.fall.gamespacex.data.system.InstalledAppInfo
import com.fall.gamespacex.data.system.PermissionStatus
import com.fall.gamespacex.data.system.SystemTelemetry
import com.fall.gamespacex.service.FloatingPanelService
import com.fall.gamespacex.service.MediaProjectionConsentActivity
import com.fall.gamespacex.service.ScreenCaptureService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveSessionTracker(
    val packageName: String,
    val title: String,
    val profile: PerformanceProfile,
    val startedAt: Long,
    val peakTempC: Float,
    val lastPingMs: Int
)

data class GameSpaceUiState(
    val games: List<GameEntity> = emptyList(),
    val sessions: List<GameSessionEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val permissions: PermissionStatus = PermissionStatus(false, false, false),
    val searchQuery: String = "",
    val selectedCategory: GameCategory = GameCategory.ALL,
    val favoritesOnly: Boolean = false,
    val isScanning: Boolean = false,
    val isBoosting: Boolean = false,
    val lastBoostReport: BoostExecutionReport? = null,
    val isPinging: Boolean = false,
    val isOverlayRunning: Boolean = false,
    val isRecording: Boolean = false,
    val dndEnabled: Boolean = false,
    val brightnessPercent: Int = 70,
    val mediaVolumePercent: Int = 60,
    val launchableApps: List<InstalledAppInfo> = emptyList(),
    val activeSession: ActiveSessionTracker? = null
)

class GameSpaceViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as GameSpaceXApplication).container
    private val dao = container.gameDao
    private val prefsRepo = container.preferencesRepository
    private val scanner = container.gameScannerRepository
    private val monitor = container.systemMonitorRepository
    private val controls = container.deviceControlRepository

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(GameCategory.ALL)
    private val favoritesOnly = MutableStateFlow(false)
    private val isScanning = MutableStateFlow(false)
    private val isBoosting = MutableStateFlow(false)
    private val lastBoostReport = MutableStateFlow<BoostExecutionReport?>(null)
    private val isPinging = MutableStateFlow(false)
    private val launchableApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val activeSession = MutableStateFlow<ActiveSessionTracker?>(null)
    private val dndEnabled = MutableStateFlow(controls.isDndEnabled())
    private val brightnessPercent = MutableStateFlow(controls.getBrightnessPercent())
    private val mediaVolumePercent = MutableStateFlow(controls.getMediaVolumePercent())
    private val permissions = MutableStateFlow(controls.getPermissionStatus())

    private val coreDataFlow = combine(
        dao.observeAllGames(),
        dao.observeRecentSessions(),
        prefsRepo.preferences,
        monitor.observeTelemetry(1000L),
        permissions
    ) { games, sessions, prefs, telemetry, perms ->
        activeSession.value?.let { current ->
            if (telemetry.batteryTempC > current.peakTempC) {
                activeSession.value = current.copy(peakTempC = telemetry.batteryTempC)
            }
        }
        CoreSnapshot(games, sessions, prefs, telemetry, perms)
    }

    private data class CoreSnapshot(
        val games: List<GameEntity>,
        val sessions: List<GameSessionEntity>,
        val prefs: UserPreferences,
        val telemetry: SystemTelemetry,
        val perms: PermissionStatus
    )

    val uiState: StateFlow<GameSpaceUiState> = combine(
        coreDataFlow,
        combine(searchQuery, selectedCategory, favoritesOnly, isScanning, isBoosting) { q, cat, fav, scan, boost ->
            FilterFlags(q, cat, fav, scan, boost)
        },
        combine(lastBoostReport, isPinging, FloatingPanelService.isRunning, ScreenCaptureService.isRecording, activeSession) { boostRep, ping, overlay, rec, session ->
            RuntimeFlags(boostRep, ping, overlay, rec, session)
        },
        combine(dndEnabled, brightnessPercent, mediaVolumePercent, launchableApps) { dnd, bright, vol, apps ->
            ControlFlags(dnd, bright, vol, apps)
        }
    ) { core, filters, runtime, ctrl ->
        GameSpaceUiState(
            games = core.games,
            sessions = core.sessions,
            preferences = core.prefs,
            telemetry = core.telemetry,
            permissions = core.perms,
            searchQuery = filters.query,
            selectedCategory = filters.category,
            favoritesOnly = filters.favoritesOnly,
            isScanning = filters.isScanning,
            isBoosting = filters.isBoosting,
            lastBoostReport = runtime.boostReport,
            isPinging = runtime.isPinging,
            isOverlayRunning = runtime.overlayRunning,
            isRecording = runtime.recording,
            dndEnabled = ctrl.dnd,
            brightnessPercent = ctrl.brightness,
            mediaVolumePercent = ctrl.volume,
            launchableApps = ctrl.apps,
            activeSession = runtime.session
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameSpaceUiState())

    private data class FilterFlags(
        val query: String,
        val category: GameCategory,
        val favoritesOnly: Boolean,
        val isScanning: Boolean,
        val isBoosting: Boolean
    )

    private data class RuntimeFlags(
        val boostReport: BoostExecutionReport?,
        val isPinging: Boolean,
        val overlayRunning: Boolean,
        val recording: Boolean,
        val session: ActiveSessionTracker?
    )

    private data class ControlFlags(
        val dnd: Boolean,
        val brightness: Int,
        val volume: Int,
        val apps: List<InstalledAppInfo>
    )

    init {
        monitor.startFpsSampling()
        scanInstalledGames()
    }

    override fun onCleared() {
        monitor.stopFpsSampling()
        super.onCleared()
    }

    fun refreshHardwareAndPermissions() {
        permissions.value = controls.getPermissionStatus()
        dndEnabled.value = controls.isDndEnabled()
        brightnessPercent.value = controls.getBrightnessPercent()
        mediaVolumePercent.value = controls.getMediaVolumePercent()
        finalizeActiveSessionIfReturned()
    }

    fun scanInstalledGames() {
        viewModelScope.launch {
            isScanning.value = true
            try {
                val detected = scanner.scanInstalledGames()
                dao.insertIfAbsent(detected)
            } finally {
                isScanning.value = false
            }
        }
    }

    fun loadAllLaunchableApps() {
        viewModelScope.launch {
            launchableApps.value = scanner.listAllLaunchableApps()
        }
    }

    fun addManualApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            val category = KnownGamesCatalog.inferCategory(app.packageName, app.title)
            dao.upsertGame(
                GameEntity(
                    packageName = app.packageName,
                    title = app.title,
                    category = category.id,
                    addedManually = true
                )
            )
        }
    }

    fun removeGame(packageName: String) {
        viewModelScope.launch {
            dao.deleteGame(packageName)
        }
    }

    fun toggleFavorite(game: GameEntity) {
        viewModelScope.launch {
            dao.setFavorite(game.packageName, !game.isFavorite)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: GameCategory) {
        selectedCategory.value = category
    }

    fun toggleFavoritesFilter() {
        favoritesOnly.value = !favoritesOnly.value
    }

    fun selectProfile(profile: PerformanceProfile) {
        viewModelScope.launch {
            prefsRepo.setActiveProfile(profile)
        }
    }

    fun runOneTapBoost() {
        viewModelScope.launch {
            isBoosting.value = true
            try {
                val prefs = uiState.value.preferences
                val report = controls.runOneTapBoost(prefs.activeProfile, prefs.autoDndOnLaunch)
                lastBoostReport.value = report
                dndEnabled.value = controls.isDndEnabled()
                brightnessPercent.value = controls.getBrightnessPercent()
            } finally {
                isBoosting.value = false
            }
        }
    }

    fun launchGame(game: GameEntity) {
        val ctx = getApplication<Application>()
        val launchIntent = scanner.buildLaunchIntent(game.packageName) ?: return
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            val profile = PerformanceProfile.fromId(game.preferredProfile)
            if (prefs.autoBoostOnLaunch) {
                controls.runOneTapBoost(profile, prefs.autoDndOnLaunch)
            } else if (prefs.autoDndOnLaunch) {
                controls.setDndEnabled(true)
            }
            val now = System.currentTimeMillis()
            dao.recordLaunch(game.packageName, now)
            val snap = monitor.captureSnapshot()
            activeSession.value = ActiveSessionTracker(
                packageName = game.packageName,
                title = game.title,
                profile = profile,
                startedAt = now,
                peakTempC = snap.batteryTempC,
                lastPingMs = snap.lastPingMs ?: 0
            )
            if (controls.getPermissionStatus().canDrawOverlays && !FloatingPanelService.isRunning.value) {
                ctx.startForegroundService(Intent(ctx, FloatingPanelService::class.java))
            }
            ctx.startActivity(launchIntent)
        }
    }

    private fun finalizeActiveSessionIfReturned() {
        val current = activeSession.value ?: return
        val now = System.currentTimeMillis()
        val duration = (now - current.startedAt).coerceAtLeast(1000L)
        activeSession.value = null
        viewModelScope.launch {
            dao.addPlayTime(current.packageName, duration)
            dao.insertSession(
                GameSessionEntity(
                    packageName = current.packageName,
                    gameTitle = current.title,
                    profileUsed = current.profile.id,
                    startedAt = current.startedAt,
                    endedAt = now,
                    durationMs = duration,
                    peakBatteryTempC = current.peakTempC,
                    avgPingMs = current.lastPingMs
                )
            )
        }
    }

    fun toggleDnd(enabled: Boolean) {
        if (!controls.getPermissionStatus().hasDndPolicyAccess) {
            getApplication<Application>().startActivity(controls.createDndPolicyIntent())
            return
        }
        controls.setDndEnabled(enabled)
        dndEnabled.value = controls.isDndEnabled()
    }

    fun setBrightness(percent: Int) {
        if (!controls.getPermissionStatus().canWriteSettings) {
            getApplication<Application>().startActivity(controls.createWriteSettingsIntent())
            return
        }
        controls.setBrightnessPercent(percent)
        brightnessPercent.value = controls.getBrightnessPercent()
    }

    fun setMediaVolume(percent: Int) {
        controls.setMediaVolumePercent(percent)
        mediaVolumePercent.value = controls.getMediaVolumePercent()
    }

    fun toggleFloatingPanel() {
        val ctx = getApplication<Application>()
        if (!controls.getPermissionStatus().canDrawOverlays) {
            ctx.startActivity(controls.createOverlayPermissionIntent())
            return
        }
        val intent = Intent(ctx, FloatingPanelService::class.java)
        if (FloatingPanelService.isRunning.value) {
            ctx.stopService(intent)
        } else {
            ctx.startForegroundService(intent)
        }
    }

    fun triggerScreenshot() {
        val ctx = getApplication<Application>()
        ctx.startActivity(
            MediaProjectionConsentActivity.createIntent(
                ctx,
                MediaProjectionConsentActivity.MODE_SCREENSHOT
            )
        )
    }

    fun toggleScreenRecording() {
        val ctx = getApplication<Application>()
        if (ScreenCaptureService.isRecording.value) {
            ctx.startService(
                Intent(ctx, ScreenCaptureService::class.java).apply {
                    action = ScreenCaptureService.ACTION_STOP_RECORDING
                }
            )
        } else {
            ctx.startActivity(
                MediaProjectionConsentActivity.createIntent(
                    ctx,
                    MediaProjectionConsentActivity.MODE_RECORD
                )
            )
        }
    }

    fun runSocketPingTest() {
        viewModelScope.launch {
            isPinging.value = true
            try {
                monitor.measureSocketPing(uiState.value.preferences.pingHost)
            } finally {
                isPinging.value = false
            }
        }
    }

    fun setLanguage(tag: String) {
        viewModelScope.launch {
            prefsRepo.setLanguageTag(tag)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }
    }

    fun setAutoBoost(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoBoostOnLaunch(enabled) }
    }

    fun setAutoDnd(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoDndOnLaunch(enabled) }
    }

    fun setOverlayOpacity(opacity: Float) {
        viewModelScope.launch { prefsRepo.setOverlayOpacity(opacity) }
    }

    fun setPingHost(host: String) {
        viewModelScope.launch { prefsRepo.setPingHost(host) }
    }

    fun clearSessions() {
        viewModelScope.launch { dao.clearAllSessions() }
    }

    fun openOverlaySettings() = getApplication<Application>().startActivity(controls.createOverlayPermissionIntent())
    fun openWriteSettings() = getApplication<Application>().startActivity(controls.createWriteSettingsIntent())
    fun openDndSettings() = getApplication<Application>().startActivity(controls.createDndPolicyIntent())
}
