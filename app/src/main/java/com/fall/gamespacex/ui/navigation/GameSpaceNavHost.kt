package com.fall.gamespacex.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fall.gamespacex.R
import com.fall.gamespacex.ui.screens.BoosterScreen
import com.fall.gamespacex.ui.screens.LibraryScreen
import com.fall.gamespacex.ui.screens.MonitorScreen
import com.fall.gamespacex.ui.screens.SettingsScreen
import com.fall.gamespacex.ui.screens.StatsScreen
import com.fall.gamespacex.ui.theme.NeonOrange
import com.fall.gamespacex.ui.theme.ObsidianBlack
import com.fall.gamespacex.ui.theme.ObsidianElevated
import com.fall.gamespacex.ui.theme.ObsidianSurface
import com.fall.gamespacex.ui.theme.TextPrimary
import com.fall.gamespacex.ui.theme.TextSecondary
import com.fall.gamespacex.ui.viewmodel.GameSpaceUiState
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel

sealed class Dest(val route: String, val labelRes: Int) {
    data object Library : Dest("library", R.string.nav_library)
    data object Booster : Dest("booster", R.string.nav_booster)
    data object Monitor : Dest("monitor", R.string.nav_monitor)
    data object Stats : Dest("stats", R.string.nav_stats)
    data object Settings : Dest("settings", R.string.nav_settings)
}

@Composable
fun GameSpaceNavHost(
    uiState: GameSpaceUiState,
    viewModel: GameSpaceViewModel
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val items = listOf(
        Dest.Library to Icons.Filled.SportsEsports,
        Dest.Booster to Icons.Filled.Bolt,
        Dest.Monitor to Icons.Filled.MonitorHeart,
        Dest.Stats to Icons.Filled.BarChart,
        Dest.Settings to Icons.Filled.Settings
    )

    Scaffold(
        containerColor = ObsidianBlack,
        bottomBar = {
            NavigationBar(containerColor = ObsidianSurface) {
                items.forEach { (dest, icon) ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = stringResource(dest.labelRes)) },
                        label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonOrange,
                            selectedTextColor = NeonOrange,
                            indicatorColor = ObsidianElevated,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Dest.Library.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Dest.Library.route) {
                LibraryScreen(uiState = uiState, viewModel = viewModel)
            }
            composable(Dest.Booster.route) {
                BoosterScreen(uiState = uiState, viewModel = viewModel)
            }
            composable(Dest.Monitor.route) {
                MonitorScreen(uiState = uiState, viewModel = viewModel)
            }
            composable(Dest.Stats.route) {
                StatsScreen(uiState = uiState, viewModel = viewModel)
            }
            composable(Dest.Settings.route) {
                SettingsScreen(uiState = uiState, viewModel = viewModel)
            }
        }
    }
}
