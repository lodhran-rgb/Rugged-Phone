package com.rugged.label
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var p: SharedPreferences
    private lateinit var pv: TextView
    private lateinit var perm: TextView
    private lateinit var sw: Switch
    private lateinit var et: EditText
    private var d = 1f
    private fun dp(v: Int) = (v * d).toInt()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        p = getSharedPreferences("p", 0); d = resources.displayMetrics.density
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(36), dp(20), dp(30)) }
        fun head(t: String) = TextView(this).apply { text = t; textSize = 13f; setTextColor(Color.GRAY); setPadding(0, dp(22), 0, dp(6)) }
        root.addView(TextView(this).apply { text = "Rugged Label"; textSize = 28f; setTextColor(0xFFE11D48.toInt()); typeface = resources.getFont(R.font.liberation_sans_bold) })
        root.addView(TextView(this).apply { text = "Version 5.1  |  Developed by SarFaraz Jarrah"; textSize = 12f; setTextColor(0xFFE11D48.toInt()); setPadding(0, dp(2), 0, 0) })
        root.addView(TextView(this).apply { text = "A floating circle that stays on top of every app and the lock screen, so you always know which phone this is."; setTextColor(Color.GRAY); setPadding(0, dp(4), 0, dp(10)) })
        pv = TextView(this); root.addView(pv, LinearLayout.LayoutParams(Bubble.px(p, d), Bubble.px(p, d)).apply { gravity = Gravity.CENTER; topMargin = dp(10) })

        root.addView(head("LABEL TEXT"))
        et = EditText(this).apply {
            setText(p.getString("label", "R1")); filters = arrayOf(InputFilter.LengthFilter(12)); setSingleLine(true)
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) { p.edit().putString("label", s.toString().ifBlank { "R1" }).apply(); refresh() }
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            })
        }
        root.addView(et)
        val chips = LinearLayout(this).apply { setPadding(0, dp(8), 0, 0) }
        listOf("R1", "R2", "Rugged 1", "Rugged 2").forEach { t ->
            chips.addView(Button(this).apply { text = t; isAllCaps = false; setOnClickListener { et.setText(t) } }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        root.addView(chips)

        root.addView(head("SIZE"))
        root.addView(SeekBar(this).apply { max = 80; progress = p.getInt("size", 72) - 40; setOnSeekBarChangeListener(sl { p.edit().putInt("size", it + 40).apply(); refresh() }) })
        root.addView(head("OPACITY"))
        root.addView(SeekBar(this).apply { max = 70; progress = p.getInt("alpha", 95) - 30; setOnSeekBarChangeListener(sl { p.edit().putInt("alpha", it + 30).apply(); refresh() }) })

        root.addView(head("COLOR"))
        val cols = LinearLayout(this)
        listOf(0xFFE11D48, 0xFF2563EB, 0xFF16A34A, 0xFFF97316, 0xFF7C3AED, 0xFF111827).forEach { c ->
            cols.addView(View0(c.toInt()), LinearLayout.LayoutParams(dp(44), dp(44)).apply { rightMargin = dp(10) })
        }
        root.addView(cols)

        root.addView(head("LOGO"))
        root.addView(Switch(this).apply {
            text = if (Bubble.logo(this@MainActivity) != null) "Show Safe City Lodhran logo" else "Logo file not added yet"
            isEnabled = Bubble.logo(this@MainActivity) != null
            isChecked = p.getBoolean("logo", true)
            setOnCheckedChangeListener { _, on -> p.edit().putBoolean("logo", on).apply(); refresh() }
        })
        root.addView(head("FLOATING LABEL"))
        sw = Switch(this).apply {
            text = "Show on screen"; isChecked = p.getBoolean("on", false)
            setOnCheckedChangeListener { _, on -> toggle(on) }
        }
        root.addView(sw)
        perm = TextView(this).apply { setPadding(0, dp(10), 0, 0) }
        root.addView(perm)
        root.addView(Button(this).apply { text = "Allow display over other apps"; setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) } })
        root.addView(Button(this).apply { text = "Stop battery saver from closing it"; setOnClickListener {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } })
        root.addView(TextView(this).apply { text = "Tip: install this app on both rugged phones. Set R1 on one and R2 on the other. Drag the circle anywhere; it snaps to the screen edge. Tap it to open settings."
            setTextColor(Color.GRAY); setPadding(0, dp(16), 0, 0) })
        root.addView(TextView(this).apply {
            text = "Rugged Label v5.1\nDeveloped by SarFaraz Jarrah\n\u00A9 2026 SarFaraz Jarrah. All rights reserved."
            gravity = Gravity.CENTER; textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(28), 0, dp(8))
        })
        setContentView(ScrollView(this).apply { addView(root) })
        refresh()
    }

    private fun View0(c: Int) = android.view.View(this).apply {
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(c) }
        setOnClickListener { p.edit().putInt("color", c).apply(); refresh() }
    }

    private fun sl(f: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(s: SeekBar?, v: Int, u: Boolean) { if (u) f(v) }
        override fun onStartTrackingTouch(s: SeekBar?) {}
        override fun onStopTrackingTouch(s: SeekBar?) {}
    }

    private fun toggle(on: Boolean) {
        if (on && !Settings.canDrawOverlays(this)) {
            sw.isChecked = false
            Toast.makeText(this, "Allow display over other apps first", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        p.edit().putBoolean("on", on).apply()
        if (on) startForegroundService(Intent(this, OverlayService::class.java)) else stopService(Intent(this, OverlayService::class.java))
    }

    private fun refresh() {
        Bubble.style(pv, p, d)
        pv.layoutParams = (pv.layoutParams as LinearLayout.LayoutParams).apply { width = Bubble.px(p, d); height = width }
        perm.text = if (Settings.canDrawOverlays(this)) "Permission: allowed" else "Permission: NOT allowed yet"
        perm.setTextColor(if (Settings.canDrawOverlays(this)) 0xFF16A34A.toInt() else 0xFFE11D48.toInt())
        if (p.getBoolean("on", false) && Settings.canDrawOverlays(this)) startForegroundService(Intent(this, OverlayService::class.java))
    }

    override fun onResume() { super.onResume(); if (::perm.isInitialized) refresh() }
}
