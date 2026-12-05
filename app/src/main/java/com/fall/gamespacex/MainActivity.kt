package com.fall.gamespacex

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fall.gamespacex.ui.navigation.GameSpaceNavHost
import com.fall.gamespacex.ui.theme.GameSpaceXTheme
import com.fall.gamespacex.ui.viewmodel.GameSpaceViewModel

class MainActivity : AppCompatActivity() {
    private var attachedViewModel: GameSpaceViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameSpaceXTheme {
                val vm: GameSpaceViewModel = viewModel()
                attachedViewModel = vm
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                GameSpaceNavHost(uiState = uiState, viewModel = vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        attachedViewModel?.refreshHardwareAndPermissions()
    }
}
