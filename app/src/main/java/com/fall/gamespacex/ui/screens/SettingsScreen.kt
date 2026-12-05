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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fall.gamespacex.R
import com.fall.gamespacex.ui.theme.GoldYellow
import com.fall.gamespacex.ui.theme.NeonOrange
import com.fall.gamespacex.ui.theme.ObsidianBlack
import com.fall.gamespacex.ui.theme.ObsidianBorder
import com.fall.gamespacex.ui.theme.ObsidianSurface
import com.fall.gamespacex.ui.theme.StatusNominal
import com.fall.gamespacex.ui.theme.TextPrimary
import com.fall.gamespacex.ui.theme.TextSecondary
import com.fall.gamespacex.ui.viewmodel.GameSpaceUiState
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel

@Composable
fun SettingsScreen(
    uiState: GameSpaceUiState,
    viewModel: GameSpaceViewModel
) {
    var pingHostInput by remember(uiState.preferences.pingHost) {
        mutableStateOf(uiState.preferences.pingHost)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        // Language Selection
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.language_label), color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val isEn = uiState.preferences.languageTag == "en"
                    Button(
                        onClick = { viewModel.setLanguage("en") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEn) NeonOrange else ObsidianBorder
                        )
                    ) {
                        Text(stringResource(R.string.lang_en), color = if (isEn) ObsidianBlack else TextPrimary)
                    }
                    Button(
                        onClick = { viewModel.setLanguage("in") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isEn) NeonOrange else ObsidianBorder
                        )
                    ) {
                        Text(stringResource(R.string.lang_id), color = if (!isEn) ObsidianBlack else TextPrimary)
                    }
                }
            }
        }

        // Preferences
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
                    Text(stringResource(R.string.auto_boost_launch), color = TextPrimary, modifier = Modifier.weight(1f))
                    Switch(
                        checked = uiState.preferences.autoBoostOnLaunch,
                        onCheckedChange = viewModel::setAutoBoost,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = NeonOrange)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.auto_dnd_launch), color = TextPrimary, modifier = Modifier.weight(1f))
                    Switch(
                        checked = uiState.preferences.autoDndOnLaunch,
                        onCheckedChange = viewModel::setAutoDnd,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = NeonOrange)
                    )
                }
                Column {
                    Text(
                        text = "${stringResource(R.string.overlay_opacity)}: ${(uiState.preferences.overlayOpacity * 100).toInt()}%",
                        color = TextPrimary
                    )
                    Slider(
                        value = uiState.preferences.overlayOpacity,
                        onValueChange = viewModel::setOverlayOpacity,
                        valueRange = 0.4f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = GoldYellow, activeTrackColor = NeonOrange)
                    )
                }
                OutlinedTextField(
                    value = pingHostInput,
                    onValueChange = {
                        pingHostInput = it
                        viewModel.setPingHost(it)
                    },
                    label = { Text(stringResource(R.string.ping_host_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Permissions Center
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.permissions_center), color = GoldYellow, style = MaterialTheme.typography.titleMedium)
                PermissionRow("Overlay (SYSTEM_ALERT_WINDOW)", uiState.permissions.canDrawOverlays, viewModel::openOverlaySettings)
                PermissionRow("Write Settings (Brightness)", uiState.permissions.canWriteSettings, viewModel::openWriteSettings)
                PermissionRow("Do Not Disturb Policy", uiState.permissions.hasDndPolicyAccess, viewModel::openDndSettings)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("GAME SPACE X", color = NeonOrange, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.about_brand), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PermissionRow(label: String, granted: Boolean, onRequest: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (granted) "Granted" else "Not Granted",
                color = if (granted) StatusNominal else GoldYellow,
                style = MaterialTheme.typography.labelMedium
            )
        }
        OutlinedButton(onClick = onRequest, border = BorderStroke(1.dp, ObsidianBorder)) {
            Text("Open", color = TextPrimary)
        }
    }
}
