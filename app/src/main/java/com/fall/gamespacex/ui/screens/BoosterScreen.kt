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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fall.gamespacex.R
import com.fall.gamespacex.data.model.PerformanceProfile
import com.fall.gamespacex.ui.theme.GoldYellow
import com.fall.gamespacex.ui.theme.NeonOrange
import com.fall.gamespacex.ui.theme.NeonRed
import com.fall.gamespacex.ui.theme.ObsidianBlack
import com.fall.gamespacex.ui.theme.ObsidianBorder
import com.fall.gamespacex.ui.theme.ObsidianSurface
import com.fall.gamespacex.ui.theme.StatusNominal
import com.fall.gamespacex.ui.theme.TextPrimary
import com.fall.gamespacex.ui.theme.TextSecondary
import com.fall.gamespacex.ui.viewmodel.GameSpaceUiState
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel

@Composable
fun BoosterScreen(
    uiState: GameSpaceUiState,
    viewModel: GameSpaceViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.booster_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, NeonOrange)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RAM ${uiState.telemetry.usedRamMb} / ${uiState.telemetry.totalRamMb} MB",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldYellow
                        )
                        Text(
                            text = "${uiState.telemetry.ramUsagePercent}% Used · ${uiState.telemetry.availableRamMb} MB Free",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = viewModel::runOneTapBoost,
                        enabled = !uiState.isBoosting,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonOrange)
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = ObsidianBlack)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (uiState.isBoosting) stringResource(R.string.boosting)
                            else stringResource(R.string.one_tap_boost),
                            color = ObsidianBlack
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.boost_honest_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                uiState.lastBoostReport?.let { report ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${stringResource(R.string.boost_complete)} · ${report.gameManagerHint} · Free ${report.availableRamMbAfter} MB",
                        style = MaterialTheme.typography.labelMedium,
                        color = StatusNominal
                    )
                }
            }
        }

        // Performance Profiles
        PerformanceProfile.entries.forEach { profile ->
            val selected = uiState.preferences.activeProfile == profile
            Card(
                onClick = { viewModel.selectProfile(profile) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, if (selected) NeonOrange else ObsidianBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profileTitle(profile),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) NeonOrange else TextPrimary
                        )
                        Text(
                            text = profileDesc(profile),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.quick_controls),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )

        // DND & Floating Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.dnd_control), color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (uiState.permissions.hasDndPolicyAccess) stringResource(R.string.dnd_granted)
                            else stringResource(R.string.dnd_permission_needed),
                            color = if (uiState.permissions.hasDndPolicyAccess) TextSecondary else GoldYellow,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Switch(
                        checked = uiState.dndEnabled,
                        onCheckedChange = viewModel::toggleDnd,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = NeonOrange)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.floating_panel_toggle), color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (uiState.permissions.canDrawOverlays) "SYSTEM_ALERT_WINDOW Active"
                            else stringResource(R.string.overlay_permission_needed),
                            color = if (uiState.permissions.canDrawOverlays) TextSecondary else GoldYellow,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Switch(
                        checked = uiState.isOverlayRunning,
                        onCheckedChange = { viewModel.toggleFloatingPanel() },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = NeonOrange)
                    )
                }

                // Brightness
                Column {
                    Text(
                        text = "${stringResource(R.string.brightness_control)}: ${uiState.brightnessPercent}%",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (!uiState.permissions.canWriteSettings) {
                        OutlinedButton(onClick = viewModel::openWriteSettings) {
                            Text(stringResource(R.string.write_settings_needed), color = GoldYellow)
                        }
                    } else {
                        Slider(
                            value = uiState.brightnessPercent.toFloat(),
                            onValueChange = { viewModel.setBrightness(it.toInt()) },
                            valueRange = 5f..100f,
                            colors = SliderDefaults.colors(thumbColor = GoldYellow, activeTrackColor = NeonOrange)
                        )
                    }
                }

                // Media Volume
                Column {
                    Text(
                        text = "${stringResource(R.string.volume_control)}: ${uiState.mediaVolumePercent}%",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Slider(
                        value = uiState.mediaVolumePercent.toFloat(),
                        onValueChange = { viewModel.setMediaVolume(it.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = NeonOrange, activeTrackColor = NeonRed)
                    )
                }

                // MediaProjection Capture Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::triggerScreenshot,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = GoldYellow)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.take_screenshot), color = TextPrimary)
                    }
                    Button(
                        onClick = viewModel::toggleScreenRecording,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.isRecording) NeonRed else NeonOrange
                        )
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = ObsidianBlack)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isRecording) stringResource(R.string.stop_recording)
                            else stringResource(R.string.record_screen),
                            color = ObsidianBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun profileTitle(profile: PerformanceProfile): String = when (profile) {
    PerformanceProfile.POWER_SAVING -> stringResource(R.string.profile_power_saving)
    PerformanceProfile.BALANCED -> stringResource(R.string.profile_balanced)
    PerformanceProfile.PERFORMANCE -> stringResource(R.string.profile_performance)
    PerformanceProfile.ULTRA_GAMING -> stringResource(R.string.profile_ultra)
}

@Composable
private fun profileDesc(profile: PerformanceProfile): String = when (profile) {
    PerformanceProfile.POWER_SAVING -> stringResource(R.string.profile_power_saving_desc)
    PerformanceProfile.BALANCED -> stringResource(R.string.profile_balanced_desc)
    PerformanceProfile.PERFORMANCE -> stringResource(R.string.profile_performance_desc)
    PerformanceProfile.ULTRA_GAMING -> stringResource(R.string.profile_ultra_desc)
}
