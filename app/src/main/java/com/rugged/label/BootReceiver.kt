package com.rugged.label
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (c.getSharedPreferences("p", 0).getBoolean("on", false) && Settings.canDrawOverlays(c))
            c.startForegroundService(Intent(c, OverlayService::class.java))
    }
}
