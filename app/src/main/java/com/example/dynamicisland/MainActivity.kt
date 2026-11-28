package com.example.dynamicisland

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Dynamic Island"
            textSize = 26f
            gravity = Gravity.CENTER
        }

        val startButton = Button(this).apply {
            text = "Kapsülü Başlat"
            setOnClickListener { startIsland() }
        }

        val stopButton = Button(this).apply {
            text = "Kapsülü Durdur"
            setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) }
        }

        layout.addView(title)
        layout.addView(startButton)
        layout.addView(stopButton)
        setContentView(layout)
    }

    private fun startIsland() {
        if (!Settings.canDrawOverlays(this)) {
            // İzin yoksa, ayarlar ekranını aç
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            startForegroundService(Intent(this, OverlayService::class.java))
        }
    }
}
