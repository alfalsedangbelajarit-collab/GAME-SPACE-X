package com.fall.gamespacex.data.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.view.Choreographer
import android.view.Display
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

data class SystemTelemetry(
    val totalRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val usedRamMb: Long = 0L,
    val ramUsagePercent: Int = 0,
    val isLowMemory: Boolean = false,
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val readableCpuFreqMhz: Int? = null,
    val thermalStatusLabel: String = "Nominal",
    val thermalHeadroom: Float? = null,
    val displayRefreshRateHz: Int = 60,
    val measuredAppFps: Int = 60,
    val batteryPercent: Int = 100,
    val batteryTempC: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val isCharging: Boolean = false,
    val networkTransport: String = "Offline",
    val rxKbps: Long = 0L,
    val txKbps: Long = 0L,
    val wifiRssiDbm: Int? = null,
    val lastPingMs: Int? = null
)

class SystemMonitorRepository(private val context: Context) {
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    @Volatile
    private var latestMeasuredFps: Int = 60
    @Volatile
    private var lastPingMs: Int? = null

    private var frameCount = 0
    private var lastFrameWindowNs = 0L
    private var choreographerRunning = false

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!choreographerRunning) return
            if (lastFrameWindowNs == 0L) {
                lastFrameWindowNs = frameTimeNanos
            }
            frameCount++
            val elapsedNs = frameTimeNanos - lastFrameWindowNs
            if (elapsedNs >= 1_000_000_000L) {
                val fps = ((frameCount * 1_000_000_000.0) / elapsedNs).toInt().coerceAtLeast(1)
                latestMeasuredFps = fps
                frameCount = 0
                lastFrameWindowNs = frameTimeNanos
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun startFpsSampling() {
        if (choreographerRunning) return
        choreographerRunning = true
        frameCount = 0
        lastFrameWindowNs = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stopFpsSampling() {
        choreographerRunning = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    fun observeTelemetry(intervalMs: Long = 1000L): Flow<SystemTelemetry> = flow {
        var prevRxBytes = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        var prevTxBytes = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        var prevTimestampMs = System.currentTimeMillis()

        while (currentCoroutineContext().isActive) {
            val nowMs = System.currentTimeMillis()
            val curRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            val curTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            val elapsedSec = ((nowMs - prevTimestampMs).coerceAtLeast(100L)) / 1000.0

            val rxKbps = (((curRx - prevRxBytes).coerceAtLeast(0L)) / 1024.0 / elapsedSec).toLong()
            val txKbps = (((curTx - prevTxBytes).coerceAtLeast(0L)) / 1024.0 / elapsedSec).toLong()

            prevRxBytes = curRx
            prevTxBytes = curTx
            prevTimestampMs = nowMs

            emit(captureSnapshot(rxKbps = rxKbps, txKbps = txKbps))
            delay(intervalMs)
        }
    }.flowOn(Dispatchers.IO)

    fun captureSnapshot(rxKbps: Long = 0L, txKbps: Long = 0L): SystemTelemetry {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = if (totalMb > 0L) ((usedMb * 100L) / totalMb).toInt() else 0

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10f
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val refreshHz = displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate?.toInt() ?: 60

        val thermalLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (powerManager.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Nominal"
                PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                else -> "Unknown"
            }
        } else {
            "API 29+ Required"
        }

        val thermalHeadroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                powerManager.getThermalHeadroom(10).takeIf { !it.isNaN() }
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }

        val (transport, rssi) = readNetworkTransport()

        return SystemTelemetry(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            usedRamMb = usedMb,
            ramUsagePercent = ramPct,
            isLowMemory = memInfo.lowMemory,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            readableCpuFreqMhz = readCpu0ScalingFreqMhz(),
            thermalStatusLabel = thermalLabel,
            thermalHeadroom = thermalHeadroom,
            displayRefreshRateHz = refreshHz,
            measuredAppFps = latestMeasuredFps.coerceAtMost(refreshHz),
            batteryPercent = pct,
            batteryTempC = tempC,
            batteryVoltageMv = voltageMv,
            isCharging = isCharging,
            networkTransport = transport,
            rxKbps = rxKbps,
            txKbps = txKbps,
            wifiRssiDbm = rssi,
            lastPingMs = lastPingMs
        )
    }

    private fun readCpu0ScalingFreqMhz(): Int? {
        return try {
            val file = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
            if (file.canRead()) {
                val khz = file.readText().trim().toIntOrNull()
                khz?.div(1000)
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun readNetworkTransport(): Pair<String, Int?> {
        val activeNetwork = connectivityManager.activeNetwork ?: return "Offline" to null
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return "Offline" to null
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                val rssi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    (caps.transportInfo as? android.net.wifi.WifiInfo)?.rssi
                } else {
                    @Suppress("DEPRECATION")
                    wifiManager?.connectionInfo?.rssi
                }
                "Wi-Fi" to rssi
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular" to null
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet" to null
            else -> "Connected" to null
        }
    }

    /**
     * Measures real TCP socket RTT latency to [host] on port 443 or 53.
     * Returns RTT in milliseconds, or null if unreachable.
     */
    suspend fun measureSocketPing(host: String, port: Int = 443, timeoutMs: Int = 2500): Int? =
        withContext(Dispatchers.IO) {
            val startNs = System.nanoTime()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), timeoutMs)
                }
                val rtt = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
                lastPingMs = rtt
                rtt
            } catch (_: Throwable) {
                lastPingMs = null
                null
            }
        }
}
