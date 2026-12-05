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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fall.gamespacex.R
import com.fall.gamespacex.ui.theme.GoldYellow
import com.fall.gamespacex.ui.theme.NeonOrange
import com.fall.gamespacex.ui.theme.ObsidianBorder
import com.fall.gamespacex.ui.theme.ObsidianSurface
import com.fall.gamespacex.ui.theme.TextPrimary
import com.fall.gamespacex.ui.theme.TextSecondary
import com.fall.gamespacex.ui.viewmodel.GameSpaceUiState
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun StatsScreen(
    uiState: GameSpaceUiState,
    viewModel: GameSpaceViewModel
) {
    val totalDurationMs = uiState.sessions.sumOf { it.durationMs }
    val totalMinutes = totalDurationMs / 60_000L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            if (uiState.sessions.isNotEmpty()) {
                OutlinedButton(
                    onClick = viewModel::clearSessions,
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Text(stringResource(R.string.clear_stats), color = GoldYellow)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(stringResource(R.string.total_playtime), color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("${totalMinutes} min", color = NeonOrange, style = MaterialTheme.typography.titleLarge)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(stringResource(R.string.total_sessions), color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("${uiState.sessions.size}", color = GoldYellow, style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        Text(stringResource(R.string.recent_sessions), style = MaterialTheme.typography.titleLarge, color = TextPrimary)

        if (uiState.sessions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Text(
                    text = stringResource(R.string.no_stats_yet),
                    modifier = Modifier.padding(16.dp),
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.sessions, key = { it.id }) { session ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(session.gameTitle, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${session.durationMs / 1000L}s · ${session.profileUsed} · Peak ${session.peakBatteryTempC}°C",
                                color = GoldYellow,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = DateFormat.getDateTimeInstance().format(Date(session.startedAt)),
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
