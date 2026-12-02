package com.alsistemas.uaiteclado

import android.content.Context
import android.graphics.Color
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.LinearLayout

internal class ClipboardSwipeRow(
    context: Context,
    private val views: KeyboardViews,
    private val leadingLabel: String,
    private val trailingLabel: String,
    private val onLeading: () -> Unit,
    private val onTrailing: () -> Unit
) : FrameLayout(context) {
    val content = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = android.view.Gravity.CENTER_VERTICAL
        background = views.rounded(views.keyColor)
    }
    private val hint = views.label(leadingLabel, 13f, views.specialColor).apply {
        setTextColor(Color.WHITE)
        isClickable = false
        elevation = 0f
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private var startX = 0f
    private var startY = 0f
    private var gesture: ClipboardSwipeRules? = null
    private var cancelled = false
    init {
        clipChildren = true
        addView(hint, LayoutParams(-1, -1))
        hint.visibility = INVISIBLE
        addView(content, LayoutParams(-1, -2))
    }
    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                reset(); cancelled = false; startX = event.x; startY = event.y
                gesture = ClipboardSwipeRules(
                    ViewConfiguration.get(context).scaledTouchSlop.toFloat(),
                    ClipboardSwipeRules.threshold(width, views.dp(72).toFloat())
                )
            }
            MotionEvent.ACTION_MOVE -> {
                if (!cancelled && gesture?.move(event.x - startX, event.y - startY) == ClipboardSwipeRules.Axis.HORIZONTAL) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    showDrag(event.x - startX)
                    return true
                }
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                cancelled = true
                return true
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_UP -> reset()
        }
        return false
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val dx = event.x - startX
        val dy = event.y - startY
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> if (!cancelled && gesture?.move(dx, dy) == ClipboardSwipeRules.Axis.HORIZONTAL) {
                parent?.requestDisallowInterceptTouchEvent(true)
                showDrag(dx)
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                cancelled = true
                reset()
            }
            MotionEvent.ACTION_UP -> {
                val action = if (!cancelled && event.pointerCount == 1) gesture?.action(dx, dy) ?: ClipboardSwipeRules.Action.NONE else ClipboardSwipeRules.Action.NONE
                reset()
                when (action) {
                    ClipboardSwipeRules.Action.TOGGLE_PIN -> if (isAttachedToWindow) onLeading()
                    ClipboardSwipeRules.Action.DELETE -> if (isAttachedToWindow) onTrailing()
                    ClipboardSwipeRules.Action.NONE -> Unit
                }
            }
            MotionEvent.ACTION_CANCEL -> reset()
        }
        return true
    }
    private fun showDrag(dx: Float) {
        hint.visibility = VISIBLE
        if (dx >= 0) {
            hint.text = leadingLabel
            hint.setTextColor(views.ink)
            hint.setBackgroundColor(views.specialColor)
            hint.gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.LEFT
        } else {
            hint.text = trailingLabel
            hint.setTextColor(Color.WHITE)
            hint.setBackgroundColor(0xFFB3261E.toInt())
            hint.gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.RIGHT
        }
        hint.setPadding(views.dp(12), 0, views.dp(12), 0)
        content.translationX = dx.coerceIn(-width.toFloat(), width.toFloat())
    }
    private fun reset() {
        content.translationX = 0f
        hint.visibility = INVISIBLE
        gesture = null
        parent?.requestDisallowInterceptTouchEvent(false)
    }
    override fun onDetachedFromWindow() {
        reset()
        super.onDetachedFromWindow()
    }
}
