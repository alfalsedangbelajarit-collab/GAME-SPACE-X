package com.fall.gamespacex.service

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MediaProjectionConsentActivity : ComponentActivity() {
    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val MODE_SCREENSHOT = "screenshot"
        const val MODE_RECORD = "record"

        fun createIntent(context: Context, mode: String): Intent =
            Intent(context, MediaProjectionConsentActivity::class.java).apply {
                putExtra(EXTRA_MODE, mode)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_SCREENSHOT
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                action = if (mode == MODE_RECORD) {
                    ScreenCaptureService.ACTION_START_RECORDING
                } else {
                    ScreenCaptureService.ACTION_TAKE_SCREENSHOT
                }
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            startForegroundService(serviceIntent)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mgr = getSystemService(MediaProjectionManager::class.java)
        if (mgr == null) {
            finish()
            return
        }
        projectionLauncher.launch(mgr.createScreenCaptureIntent())
    }
}
