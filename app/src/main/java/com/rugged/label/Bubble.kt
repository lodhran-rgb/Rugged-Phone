package com.rugged.label
import android.content.SharedPreferences
import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.widget.TextView

object Bubble {
    private var lg: Bitmap? = null
    private var tried = false
    fun logo(c: Context): Bitmap? {
        if (!tried) { tried = true; lg = try { c.assets.open("logo.png").use { BitmapFactory.decodeStream(it) } } catch (e: Exception) { null } }
        return lg
    }
    private fun badge(c: Context, src: Bitmap, s: Int): BitmapDrawable {
        val o = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888); val cv = Canvas(o)
        val pt = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG); pt.color = Color.WHITE
        cv.drawCircle(s / 2f, s / 2f, s / 2f, pt)
        val m = (s * 0.12f).toInt()
        cv.drawBitmap(src, null, Rect(m, m, s - m, s - m), pt)
        return BitmapDrawable(c.resources, o).apply { setBounds(0, 0, s, s) }
    }
    const val DEFAULT_COLOR = 0xFFE11D48.toInt()
    fun px(p: SharedPreferences, d: Float) = (p.getInt("size", 72) * d).toInt()
    fun style(tv: TextView, p: SharedPreferences, d: Float) {
        val s = px(p, d)
        val t = p.getString("label", "R1") ?: "R1"
        tv.text = t
        tv.gravity = Gravity.CENTER
        tv.typeface = tv.context.resources.getFont(R.font.liberation_sans_bold)
        tv.setTextColor(Color.WHITE)
        tv.maxLines = 2
        tv.includeFontPadding = false
        tv.setPadding(0, 0, 0, 0)
        val f = when { t.length <= 2 -> .40f; t.length <= 4 -> .30f; else -> .21f }
        val lgo = if (p.getBoolean("logo", true)) logo(tv.context) else null
        if (lgo != null) {
            tv.setCompoundDrawables(null, badge(tv.context, lgo, (s * 0.42f).toInt()), null, null)
            tv.compoundDrawablePadding = (s * 0.02f).toInt()
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, s * f * 0.72f)
        } else {
            tv.setCompoundDrawables(null, null, null, null)
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, s * f)
        }
        tv.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(p.getInt("color", DEFAULT_COLOR))
            setStroke((2 * d).toInt(), Color.WHITE)
        }
        tv.alpha = p.getInt("alpha", 95) / 100f
    }
}
