package com.example.triggerbot

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var captureManager: ScreenCaptureManager? = null

    private val requestCapture = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            startForegroundService(Intent(this, CaptureService::class.java))
            captureManager = ScreenCaptureManager(this) {
                val dm = resources.displayMetrics
                TriggerService.instance?.tap(dm.widthPixels / 2f, dm.heightPixels / 2f)
            }
            captureManager?.start(result.resultCode, result.data!!)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            requestCapture.launch(mpm.createScreenCaptureIntent())
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            captureManager?.stop()
            stopService(Intent(this, CaptureService::class.java))
        }
    }

    override fun onDestroy() {
        captureManager?.stop()
        stopService(Intent(this, CaptureService::class.java))
        super.onDestroy()
    }
}
