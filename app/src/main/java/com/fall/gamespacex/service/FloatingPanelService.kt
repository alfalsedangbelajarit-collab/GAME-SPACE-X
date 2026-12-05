package com.fall.gamespacex.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.fall.gamespacex.GameSpaceXApplication
import com.fall.gamespacex.MainActivity
import com.fall.gamespacex.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FloatingPanelService : Service() {
    companion object {
        private const val NOTIFICATION_ID = 2001
        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private var rootView: LinearLayout? = null
    private var isExpanded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        _isRunning.value = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(NOTIFICATION_ID, buildNotification())
        attachOverlayView()
    }

    private fun attachOverlayView() {
        val app = application as GameSpaceXApplication
        val monitor = app.container.systemMonitorRepository
        val controls = app.container.deviceControlRepository
        monitor.startFpsSampling()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 180
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 18, 24, 18)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#EE0B0D12"))
                cornerRadius = 28f
                setStroke(2, Color.parseColor("#FFFF6A00"))
            }
        }

        val headerText = TextView(this).apply {
            text = "GSX · 60 FPS"
            setTextColor(Color.parseColor("#FFFFB800"))
            textSize = 13f
        }

        val telemetryText = TextView(this).apply {
            setTextColor(Color.parseColor("#FFE4E7EC"))
            textSize = 11f
            visibility = View.GONE
        }

        val controlsColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }

        val boostBtn = Button(this).apply {
            text = getString(R.string.one_tap_boost)
            setOnClickListener {
                serviceScope.launch {
                    val prefs = app.container.preferencesRepository
                    prefs.preferences.collect { p ->
                        controls.runOneTapBoost(p.activeProfile)
                        return@collect
                    }
                }
            }
        }

        val dndBtn = Button(this).apply {
            text = getString(R.string.dnd_control)
            setOnClickListener {
                controls.setDndEnabled(!controls.isDndEnabled())
            }
        }

        val screenshotBtn = Button(this).apply {
            text = getString(R.string.take_screenshot)
            setOnClickListener {
                startActivity(
                    MediaProjectionConsentActivity.createIntent(
                        this@FloatingPanelService,
                        MediaProjectionConsentActivity.MODE_SCREENSHOT
                    )
                )
            }
        }

        val recordBtn = Button(this).apply {
            text = getString(R.string.record_screen)
            setOnClickListener {
                if (ScreenCaptureService.isRecording.value) {
                    startService(
                        Intent(this@FloatingPanelService, ScreenCaptureService::class.java).apply {
                            action = ScreenCaptureService.ACTION_STOP_RECORDING
                        }
                    )
                } else {
                    startActivity(
                        MediaProjectionConsentActivity.createIntent(
                            this@FloatingPanelService,
                            MediaProjectionConsentActivity.MODE_RECORD
                        )
                    )
                }
            }
        }

        val brightnessBar = SeekBar(this).apply {
            max = 100
            progress = controls.getBrightnessPercent()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) controls.setBrightnessPercent(value)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val closeBtn = Button(this).apply {
            text = getString(R.string.close)
            setOnClickListener { stopSelf() }
        }

        controlsColumn.addView(telemetryText)
        controlsColumn.addView(boostBtn)
        controlsColumn.addView(dndBtn)
        controlsColumn.addView(screenshotBtn)
        controlsColumn.addView(recordBtn)
        controlsColumn.addView(brightnessBar)
        controlsColumn.addView(closeBtn)

        container.addView(headerText)
        container.addView(controlsColumn)

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        headerText.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(container, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val moved = kotlin.math.abs(event.rawX - initialTouchX) > 12 ||
                        kotlin.math.abs(event.rawY - initialTouchY) > 12
                    if (!moved) {
                        isExpanded = !isExpanded
                        val vis = if (isExpanded) View.VISIBLE else View.GONE
                        telemetryText.visibility = vis
                        controlsColumn.visibility = vis
                    }
                    true
                }
                else -> false
            }
        }

        rootView = container
        windowManager.addView(container, params)

        serviceScope.launch {
            monitor.observeTelemetry(1000L).collect { t ->
                headerText.text = "GSX · ${t.measuredAppFps} FPS · ${t.batteryTempC}°C"
                telemetryText.text = "RAM ${t.ramUsagePercent}% · ${t.networkTransport} ↓${t.rxKbps}KB/s"
            }
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, GameSpaceXApplication.CHANNEL_OVERLAY)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_desc))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        _isRunning.value = false
        (application as GameSpaceXApplication).container.systemMonitorRepository.stopFpsSampling()
        rootView?.let { windowManager.removeView(it) }
        rootView = null
        serviceScope.cancel()
        super.onDestroy()
    }
}
