package com.rugged.label
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var p: SharedPreferences
    private var tv: TextView? = null
    private lateinit var lp: WindowManager.LayoutParams
    private var d = 1f

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        p = getSharedPreferences("p", 0)
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        d = resources.displayMetrics.density
        startFg()
        show()
    }

    private fun startFg() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("rl", "Floating label", NotificationManager.IMPORTANCE_MIN))
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "rl").setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Rugged Label is on").setContentText("Tap to edit the label").setContentIntent(pi).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, 0x40000000) else startForeground(1, n)
    }

    private fun show() {
        if (tv != null) return
        val s = Bubble.px(p, d)
        lp = WindowManager.LayoutParams(s, s, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = p.getInt("x", (12 * d).toInt()); y = p.getInt("y", (160 * d).toInt())
        }
        val v = TextView(this)
        Bubble.style(v, p, d)
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var moved = false
        v.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = lp.x; oy = lp.y; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(e.rawX - sx) > 10 * d || abs(e.rawY - sy) > 10 * d) moved = true
                    if (moved) { lp.x = ox + (e.rawX - sx).toInt(); lp.y = oy + (e.rawY - sy).toInt(); wm.updateViewLayout(v, lp) }
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } else {
                        val w = resources.displayMetrics.widthPixels
                        lp.x = if (lp.x + lp.width / 2 < w / 2) 0 else w - lp.width
                        wm.updateViewLayout(v, lp)
                        p.edit().putInt("x", lp.x).putInt("y", lp.y).apply()
                    }
                }
            }
            true
        }
        tv = v
        wm.addView(v, lp)
    }

    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        tv?.let {
            Bubble.style(it, p, d)
            lp.width = Bubble.px(p, d); lp.height = lp.width
            wm.updateViewLayout(it, lp)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        tv?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        tv = null
        super.onDestroy()
    }
}
