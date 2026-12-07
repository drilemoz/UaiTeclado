package alsistemas.uaiteclado

import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout

/** Movable board inside the normal IME area; never requests an overlay permission. */
internal class FloatingKeyboardBoard(
    private val context: Context, private val prefs: Prefs, private val views: KeyboardViews,
    private val dp: (Int) -> Int, private val restore: () -> Unit
) {
    private var width = FloatingBoardRules.width(prefs.store.getInt(FloatingBoardRules.WIDTH, FloatingBoardRules.DEFAULT_WIDTH))
    private var positionX = FloatingBoardRules.position(prefs.store.getInt(FloatingBoardRules.X, 50))
    private var positionY = FloatingBoardRules.position(prefs.store.getInt(FloatingBoardRules.Y, 100))
    private var dragX = 0f
    private var dragY = 0f
    private var startX = 50
    private var startY = 100
    private var pointer = -1

    fun attach(outer: LinearLayout): LinearLayout {
        val frame = FrameLayout(context).apply { layoutDirection = View.LAYOUT_DIRECTION_LTR }
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = views.surfaceBackground()
            isMotionEventSplittingEnabled = true
        }
        val travel = dp(FloatingBoardRules.VERTICAL_DP)
        outer.addView(frame, LinearLayout.LayoutParams(-1, -2))
        frame.addView(card, FrameLayout.LayoutParams(-1, -2, Gravity.TOP or Gravity.LEFT))
        fun place() {
            if (frame.width <= 0) return
            val w = FloatingBoardRules.pixels(frame.width, width)
            val left = FloatingBoardRules.offset(frame.width - w, positionX)
            val top = FloatingBoardRules.offset(travel, positionY)
            val lp = card.layoutParams as FrameLayout.LayoutParams
            if (lp.width != w || lp.leftMargin != left || lp.topMargin != top || lp.bottomMargin != travel - top) {
                lp.width = w; lp.leftMargin = left; lp.topMargin = top; lp.bottomMargin = travel - top
                card.layoutParams = lp
            }
        }
        fun save() { prefs.store.edit().putInt(FloatingBoardRules.WIDTH, width).putInt(FloatingBoardRules.X, positionX).putInt(FloatingBoardRules.Y, positionY).apply() }
        frame.addOnLayoutChangeListener { _, l, _, r, _, oldL, _, oldR, _ -> if (r - l != oldR - oldL) place() }
        val bar = views.row(card)
        val handle = views.label("⠿  Mover", 14f, views.specialColor).apply {
            contentDescription = "Arrastar teclado; toque para centralizar"
            setOnClickListener { positionX = 50; positionY = 50; place(); save() }
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> { pointer = event.getPointerId(0); dragX = event.rawX; dragY = event.rawY; startX = positionX; startY = positionY; true }
                    MotionEvent.ACTION_MOVE -> {
                        if (pointer != -1 && event.pointerCount == 1) {
                            val horizontal = frame.width - FloatingBoardRules.pixels(frame.width, width)
                            positionX = FloatingBoardRules.percent(FloatingBoardRules.offset(horizontal, startX) + event.rawX - dragX, horizontal, startX)
                            positionY = FloatingBoardRules.percent(FloatingBoardRules.offset(travel, startY) + event.rawY - dragY, travel, startY)
                            place()
                        }; true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (pointer != -1) {
                            if (kotlin.math.abs(event.rawX - dragX) < dp(4) && kotlin.math.abs(event.rawY - dragY) < dp(4)) v.performClick() else save()
                        }; pointer = -1; true
                    }
                    MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_DOWN -> { pointer = -1; positionX = startX; positionY = startY; place(); true }
                    else -> true
                }
            }
        }
        bar.addView(handle, LinearLayout.LayoutParams(0, dp(40), 1f))
        fun control(text: String, description: String, action: () -> Unit) {
            bar.addView(views.label(text, 20f, views.specialColor).apply {
                contentDescription = description
                setOnClickListener { if (isAttachedToWindow) action() }
            }, LinearLayout.LayoutParams(dp(44), dp(40)))
        }
        control("−", "Diminuir largura") { width = FloatingBoardRules.width(width - 5); place(); save() }
        control("+", "Aumentar largura") { width = FloatingBoardRules.width(width + 5); place(); save() }
        control("↔", "Restaurar teclado completo", restore)
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            isMotionEventSplittingEnabled = true
            card.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
    }
}
