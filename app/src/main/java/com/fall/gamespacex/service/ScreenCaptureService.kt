package com.fall.gamespacex.service

import android.app.Activity
import android.app.Notification
import android.app.Service
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import com.fall.gamespacex.GameSpaceXApplication
import com.fall.gamespacex.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

class ScreenCaptureService : Service() {
    companion object {
        const val ACTION_TAKE_SCREENSHOT = "com.fall.gamespacex.ACTION_SCREENSHOT"
        const val ACTION_START_RECORDING = "com.fall.gamespacex.ACTION_START_RECORD"
        const val ACTION_STOP_RECORDING = "com.fall.gamespacex.ACTION_STOP_RECORD"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        private const val NOTIFICATION_ID = 2002

        private val _isRecording = MutableStateFlow(false)
        val isRecording: StateFlow<Boolean> = _isRecording
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var mediaRecorder: MediaRecorder? = null
    private var pendingTempVideoFile: File? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_RECORDING -> {
                stopScreenRecording()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TAKE_SCREENSHOT, ACTION_START_RECORDING -> {
                startForeground(NOTIFICATION_ID, buildNotification())
                val code = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                if (code == Activity.RESULT_OK && data != null) {
                    val mgr = getSystemService(MediaProjectionManager::class.java)
                    mediaProjection = mgr?.getMediaProjection(code, data)?.apply {
                        registerCallback(object : MediaProjection.Callback() {
                            override fun onStop() {
                                cleanupResources()
                            }
                        }, mainHandler)
                    }
                    if (intent.action == ACTION_TAKE_SCREENSHOT) {
                        captureSingleScreenshot()
                    } else {
                        startScreenRecording()
                    }
                } else {
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun captureSingleScreenshot() {
        val metrics = resources.displayMetrics
        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "GameSpaceX_Screenshot",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface,
            null,
            mainHandler
        )

        mainHandler.postDelayed({
            val image = imageReader?.acquireLatestImage()
            if (image != null) {
                try {
                    val plane = image.planes[0]
                    val buffer = plane.buffer
                    val pixelStride = plane.pixelStride
                    val rowStride = plane.rowStride
                    val rowPadding = rowStride - pixelStride * width
                    val rawBitmap = Bitmap.createBitmap(
                        width + rowPadding / pixelStride,
                        height,
                        Bitmap.Config.ARGB_8888
                    )
                    rawBitmap.copyPixelsFromBuffer(buffer)
                    val cropped = Bitmap.createBitmap(rawBitmap, 0, 0, width, height)
                    saveBitmapToGallery(cropped)
                    rawBitmap.recycle()
                    cropped.recycle()
                } finally {
                    image.close()
                }
            }
            cleanupResources()
            stopSelf()
        }, 350L)
    }

    private fun saveBitmapToGallery(bitmap: Bitmap) {
        val filename = "GameSpaceX_${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/GAME SPACE X")
        }
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
        contentResolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun startScreenRecording() {
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels / 2) * 2
        val height = (metrics.heightPixels / 2) * 2
        val density = metrics.densityDpi
        val tempFile = File(cacheDir, "rec_${System.currentTimeMillis()}.mp4")
        pendingTempVideoFile = tempFile

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        recorder.apply {
            setVideoSource(MediaRecorder.VideoSource.SURFACE)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(tempFile.absolutePath)
            setVideoSize(width, height)
            setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            setVideoEncodingBitRate(8_000_000)
            setVideoFrameRate(60)
            prepare()
            start()
        }
        mediaRecorder = recorder
        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "GameSpaceX_Recorder",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            recorder.surface,
            null,
            mainHandler
        )
        _isRecording.value = true
    }

    private fun stopScreenRecording() {
        if (!_isRecording.value) return
        _isRecording.value = false
        try {
            mediaRecorder?.stop()
        } catch (_: Throwable) {
        }
        val file = pendingTempVideoFile
        if (file != null && file.exists()) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "GameSpaceX_${System.currentTimeMillis()}.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/GAME SPACE X")
            }
            val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                contentResolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out) }
                }
            }
            file.delete()
        }
        cleanupResources()
    }

    private fun cleanupResources() {
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
        mediaRecorder?.release()
        mediaRecorder = null
        mediaProjection?.stop()
        mediaProjection = null
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, GameSpaceXApplication.CHANNEL_CAPTURE)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.channel_capture_name))
            .setOngoing(true)
            .build()

    override fun onDestroy() {
        stopScreenRecording()
        cleanupResources()
        super.onDestroy()
    }
}
