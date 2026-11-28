package com.example.dynamicisland

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.app.ServiceCompat

class OverlayService : Service() {

    // ---- Kapsülü ayarlamak için bu sayıları değiştir (dp cinsinden) ----
    private val smallWidth = 120    // küçük halin genişliği
    private val smallHeight = 34    // küçük halin yüksekliği
    private val bigWidth = 330      // açılmış halin genişliği
    private val bigHeight = 90      // açılmış halin yüksekliği
    private val topMargin = 8       // ekranın üstünden uzaklığı
    // --------------------------------------------------------------------

    private lateinit var windowManager: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var shape: GradientDrawable
    private lateinit var label: TextView
    private var capsule: FrameLayout? = null
    private var expanded = false
    private var animator: ValueAnimator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startAsForeground()
        showCapsule()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun startAsForeground() {
        val channelId = "island_channel"
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(channelId, "Dynamic Island", NotificationManager.IMPORTANCE_LOW)
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Dynamic Island çalışıyor")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            ServiceCompat.startForeground(
                this, 1, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1, notification)
        }
    }

    private fun showCapsule() {
        shape = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = dp(smallHeight / 2).toFloat()
        }

        label = TextView(this).apply {
            text = "Merhaba! 👋"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        val root = FrameLayout(this).apply {
            background = shape
            addView(
                label,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
            setOnClickListener { toggle() }
        }

        params = WindowManager.LayoutParams(
            dp(smallWidth),
            dp(smallHeight),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(topMargin)
        }

        windowManager.addView(root, params)
        capsule = root
    }

    private fun toggle() {
        expanded = !expanded

        val fromW = params.width
        val fromH = params.height
        val toW = dp(if (expanded) bigWidth else smallWidth)
        val toH = dp(if (expanded) bigHeight else smallHeight)
        val fromR = shape.cornerRadius
        val toR = if (expanded) dp(28).toFloat() else dp(smallHeight / 2).toFloat()

        if (!expanded) label.visibility = View.GONE

        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 400
            interpolator = OvershootInterpolator(1.1f)
            addUpdateListener {
                val f = it.animatedValue as Float
                params.width = (fromW + (toW - fromW) * f).toInt()
                params.height = (fromH + (toH - fromH) * f).toInt()
                shape.cornerRadius = fromR + (toR - fromR) * f
                capsule?.let { v -> windowManager.updateViewLayout(v, params) }
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (expanded) label.visibility = View.VISIBLE
                }
            })
            start()
        }
    }

    override fun onDestroy() {
        animator?.cancel()
        capsule?.let { windowManager.removeView(it) }
        capsule = null
        super.onDestroy()
    }
}
