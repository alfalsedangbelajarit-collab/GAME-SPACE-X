package com.fall.gamespacex.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fall.gamespacex.R
import com.fall.gamespacex.data.local.GameEntity
import com.fall.gamespacex.data.model.GameCategory
import com.fall.gamespacex.ui.theme.GoldYellow
import com.fall.gamespacex.ui.theme.NeonOrange
import com.fall.gamespacex.ui.theme.NeonRed
import com.fall.gamespacex.ui.theme.ObsidianBlack
import com.fall.gamespacex.ui.theme.ObsidianBorder
import com.fall.gamespacex.ui.theme.ObsidianElevated
import com.fall.gamespacex.ui.theme.ObsidianSurface
import com.fall.gamespacex.ui.theme.TextPrimary
import com.fall.gamespacex.ui.theme.TextSecondary
import com.fall.gamespacex.ui.viewmodel.GameSpaceUiState
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: GameSpaceUiState,
    viewModel: GameSpaceViewModel
) {
    var showAddSheet by remember { mutableStateOf(false) }

    val filteredGames = remember(
        uiState.games,
        uiState.searchQuery,
        uiState.selectedCategory,
        uiState.favoritesOnly
    ) {
        uiState.games.filter { game ->
            val matchesSearch = uiState.searchQuery.isBlank() ||
                game.title.contains(uiState.searchQuery, ignoreCase = true) ||
                game.packageName.contains(uiState.searchQuery, ignoreCase = true)
            val matchesCategory = uiState.selectedCategory == GameCategory.ALL ||
                game.category == uiState.selectedCategory.id
            val matchesFav = !uiState.favoritesOnly || game.isFavorite
            matchesSearch && matchesCategory && matchesFav
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonOrange
                )
                Text(
                    text = stringResource(R.string.library_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.scanInstalledGames() },
                    enabled = !uiState.isScanning,
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = GoldYellow)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.scan_games), color = TextPrimary)
                }
                Button(
                    onClick = {
                        viewModel.loadAllLaunchableApps()
                        showAddSheet = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonOrange)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = ObsidianBlack)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.add_game), color = ObsidianBlack)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            placeholder = { Text(stringResource(R.string.search_games_hint), color = TextSecondary) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonOrange,
                unfocusedBorderColor = ObsidianBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = uiState.favoritesOnly,
                    onClick = viewModel::toggleFavoritesFilter,
                    label = { Text(stringResource(R.string.favorites_only)) },
                    leadingIcon = {
                        Icon(
                            if (uiState.favoritesOnly) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonRed.copy(alpha = 0.22f),
                        selectedLabelColor = GoldYellow
                    )
                )
            }
            items(GameCategory.entries) { category ->
                FilterChip(
                    selected = uiState.selectedCategory == category,
                    onClick = { viewModel.selectCategory(category) },
                    label = { Text(categoryLabel(category)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonOrange.copy(alpha = 0.2f),
                        selectedLabelColor = NeonOrange
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filteredGames.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.empty_library_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.empty_library_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredGames, key = { it.packageName }) { game ->
                    GameLibraryCard(
                        game = game,
                        onLaunch = { viewModel.launchGame(game) },
                        onToggleFavorite = { viewModel.toggleFavorite(game) },
                        onRemove = { viewModel.removeGame(game.packageName) }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = ObsidianElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.select_app_to_add),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.launchableApps, key = { it.packageName }) { app ->
                        Card(
                            onClick = {
                                viewModel.addManualApp(app)
                                showAddSheet = false
                            },
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, ObsidianBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(app.packageName, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                                }
                                Icon(Icons.Filled.Add, contentDescription = null, tint = NeonOrange)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GameLibraryCard(
    game: GameEntity,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${game.category} · ${game.preferredProfile} · ${game.launchCount}x",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (game.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.favorites_only),
                    tint = if (game.isFavorite) GoldYellow else TextSecondary
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.remove_game),
                    tint = TextSecondary
                )
            }
            Button(
                onClick = onLaunch,
                colors = ButtonDefaults.buttonColors(containerColor = NeonOrange)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ObsidianBlack)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.launch_game), color = ObsidianBlack, maxLines = 1)
            }
        }
    }
}

@Composable
private fun categoryLabel(category: GameCategory): String = when (category) {
    GameCategory.ALL -> stringResource(R.string.cat_all)
    GameCategory.MOBA -> stringResource(R.string.cat_moba)
    GameCategory.BATTLE_ROYALE -> stringResource(R.string.cat_battle_royale)
    GameCategory.ACTION_RPG -> stringResource(R.string.cat_action_rpg)
    GameCategory.FPS -> stringResource(R.string.cat_fps)
    GameCategory.SANDBOX -> stringResource(R.string.cat_sandbox)
    GameCategory.RACING -> stringResource(R.string.cat_racing)
    GameCategory.OTHER -> stringResource(R.string.cat_other)
}
