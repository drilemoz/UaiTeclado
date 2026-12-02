package com.alsistemas.uaiteclados

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Native view styling shared by the key rows and toolbar. No editor state. */
internal class KeyboardViews(private val context: Context, private val prefs: Prefs) {
    private val palette = KeyboardPaletteDefaults.white()
    val dark get() = prefs.dark()
    val ink get() = palette.ink
    val board get() = palette.board
    val keyColor get() = palette.key
    val specialColor get() = palette.special
    val accent get() = palette.accent
    val border get() = palette.border
    fun dp(n: Int) = (n * context.resources.displayMetrics.density + .5f).toInt()
    fun rounded(color: Int, radius: Int = 6, stroked: Boolean = true) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroked) setStroke(dp(1).coerceAtLeast(1), border)
    }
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
