package com.example.reelcounter

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Color
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.cardview.widget.CardView

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var countTextView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable {
        overlayView?.visibility = View.GONE
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!DataManager.isOverlayEnabled) return

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 30
            y = 120
        }

        val cardView = CardView(this).apply {
            radius = 24f
            setCardBackgroundColor(Color.parseColor("#80000000")) // Semi-transparent black
            cardElevation = 0f
            setContentPadding(24, 12, 24, 12)
        }

        countTextView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
            text = "Reels: 0"
        }

        cardView.addView(countTextView)
        overlayView = cardView
        overlayView?.visibility = View.GONE

        try {
            windowManager?.addView(overlayView, params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val count = intent?.getIntExtra("count", -1) ?: -1
        if (count >= 0 && DataManager.isOverlayEnabled) {
            showCounter(count)
        }
        return START_NOT_STICKY
    }

    private fun showCounter(count: Int) {
        handler.removeCallbacks(hideRunnable)
        countTextView?.text = "🎬 Reels: $count"
        overlayView?.visibility = View.VISIBLE
        handler.postDelayed(hideRunnable, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(hideRunnable)
        if (overlayView != null) {
            try {
                windowManager?.removeView(overlayView)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    companion object {
        fun show(context: Context, count: Int) {
            if (!DataManager.isOverlayEnabled) return
            val intent = Intent(context, OverlayService::class.java).apply {
                putExtra("count", count)
            }
            context.startService(intent)
        }
    }
}
