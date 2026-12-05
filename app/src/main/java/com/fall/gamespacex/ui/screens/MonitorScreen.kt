package com.fall.gamespacex.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fall.gamespacex.R
import com.fall.gamespacex.ui.theme.GoldYellow
import com.fall.gamespacex.ui.theme.NeonOrange
import com.fall.gamespacex.ui.theme.NeonRed
import com.fall.gamespacex.ui.theme.ObsidianBlack
import com.fall.gamespacex.ui.theme.ObsidianBorder
import com.fall.gamespacex.ui.theme.ObsidianSurface
import com.fall.gamespacex.ui.theme.TextPrimary
import com.fall.gamespacex.ui.theme.TextSecondary
import com.fall.gamespacex.ui.viewmodel.GameSpaceUiState
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel

@Composable
fun MonitorScreen(
    uiState: GameSpaceUiState,
    viewModel: GameSpaceViewModel
) {
    val t = uiState.telemetry
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.monitor_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        MetricCard(
            title = stringResource(R.string.ram_usage),
            primaryValue = "${t.ramUsagePercent}%",
            detail = "${t.usedRamMb} MB / ${t.totalRamMb} MB · Free ${t.availableRamMb} MB",
            progress = t.ramUsagePercent / 100f
        )

        MetricCard(
            title = stringResource(R.string.cpu_thermal),
            primaryValue = "${t.cpuCores} Cores · ${t.thermalStatusLabel}",
            detail = if (t.readableCpuFreqMhz != null) {
                "CPU0 Clock: ${t.readableCpuFreqMhz} MHz"
            } else {
                stringResource(R.string.thermal_restricted)
            },
            progress = t.thermalHeadroom?.coerceIn(0f, 1f)
        )

        MetricCard(
            title = stringResource(R.string.fps_display),
            primaryValue = "${t.measuredAppFps} FPS / ${t.displayRefreshRateHz} Hz",
            detail = "Measured via Android Choreographer.FrameCallback",
            progress = (t.measuredAppFps.toFloat() / t.displayRefreshRateHz.coerceAtLeast(1)).coerceIn(0f, 1f)
        )

        MetricCard(
            title = stringResource(R.string.battery_status),
            primaryValue = "${t.batteryPercent}% · ${t.batteryTempC}°C",
            detail = "${t.batteryVoltageMv} mV · ${if (t.isCharging) "Charging" else "Discharging"}",
            progress = t.batteryPercent / 100f
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.network_monitor), style = MaterialTheme.typography.titleMedium, color = GoldYellow)
                Text(
                    text = "${t.networkTransport}${t.wifiRssiDbm?.let { " ($it dBm)" } ?: ""}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "RX ↓ ${t.rxKbps} KB/s · TX ↑ ${t.txKbps} KB/s",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TCP RTT (${uiState.preferences.pingHost}): ${t.lastPingMs?.let { "$it ms" } ?: "—"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if ((t.lastPingMs ?: 0) > 120) NeonRed else GoldYellow
                    )
                    Button(
                        onClick = viewModel::runSocketPingTest,
                        enabled = !uiState.isPinging,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonOrange)
                    ) {
                        Text(
                            text = if (uiState.isPinging) stringResource(R.string.ping_measuring)
                            else stringResource(R.string.ping_test),
                            color = ObsidianBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    primaryValue: String,
    detail: String,
    progress: Float?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = GoldYellow)
            Text(primaryValue, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = NeonOrange,
                    trackColor = ObsidianBorder
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}
