package com.alsistemas.uaiteclados

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Native view styling shared by the key rows and toolbar. No editor state. */
internal class KeyboardViews(private val context: Context, private val prefs: Prefs) {
    val dark get() = prefs.dark()
    val ink get() = if(dark) 0xFFF5F5F7.toInt() else 0xFF17181C.toInt()
    val board get() = if(dark) 0xFF292A2D.toInt() else 0xFFD1D3DA.toInt()
    val keyColor get() = if(dark) 0xFF515256.toInt() else Color.WHITE
    val specialColor get() = if(dark) 0xFF3A3B40.toInt() else 0xFFAAB0BB.toInt()
    fun dp(n: Int) = (n * context.resources.displayMetrics.density + .5f).toInt()
    fun rounded(color: Int, radius: Int = 6) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    fun row(parent: LinearLayout, horizontalPadding: Int = 0) = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(dp(horizontalPadding), 0, dp(horizontalPadding), 0)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }
    fun label(text: String, size: Float, backgroundColor: Int) = TextView(context).apply {
        this.text = text; textSize = size; setTextColor(ink); gravity = Gravity.CENTER; includeFontPadding = false
        typeface = Typeface.create("sans-serif", Typeface.NORMAL); background = rounded(backgroundColor); isClickable = true
        minHeight = 0; minimumWidth = 0; elevation = dp(1).toFloat()
    }
}
