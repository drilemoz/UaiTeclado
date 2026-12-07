package alsistemas.uaiteclado

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.view.View

/** Draws over the letter group without participating in touch or accessibility dispatch. */
internal class GlideTrail(private val host: View, accent: Int, stroke: Float, sampleDistance: Float) : Drawable() {
    private val points = GlideTrailPoints(minDistance = sampleDistance)
    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accent; alpha = 220; strokeWidth = stroke.coerceAtLeast(1f)
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private var anchor: View? = null
    private var offsetX = 0f
    private var offsetY = 0f
    private var showing = false
    private var requestedRevision = -1L
    private var drawnRevision = -1L
    fun begin(key: View, x: Float, y: Float) {
        clear()
        if (!host.isAttachedToWindow || host.width <= 0 || host.height <= 0) return
        val origin = IntArray(2); val location = IntArray(2)
        host.getLocationOnScreen(origin); key.getLocationOnScreen(location)
        offsetX = (location[0] - origin[0]).toFloat(); offsetY = (location[1] - origin[1]).toFloat()
        setBounds(0, 0, host.width, host.height)
        anchor = key
        sample(key, x, y)
    }
    fun sample(key: View, x: Float, y: Float) {
        if (anchor !== key || !x.isFinite() || !y.isFinite()) return
        points.add((x + offsetX).coerceIn(0f, bounds.width().toFloat()), (y + offsetY).coerceIn(0f, bounds.height().toFloat()))
    }
    fun show(key: View) {
        if (anchor !== key || points.size < 2 || !host.isAttachedToWindow) return
        if (!showing) { host.overlay.add(this); showing = true }
        if (requestedRevision != points.revision) {
            requestedRevision = points.revision
            invalidateSelf()
        }
    }
    fun clear(key: View? = null) {
        if (key != null && anchor !== key) return
        if (showing) { host.overlay.remove(this); host.invalidate(); showing = false }
        anchor = null; points.clear(); path.rewind()
        requestedRevision = -1L; drawnRevision = -1L
    }
    override fun draw(canvas: Canvas) {
        if (points.size < 2) return
        val saved = canvas.save()
        canvas.clipRect(bounds)
        if (drawnRevision != points.revision) {
            path.rewind(); path.moveTo(points.x(0), points.y(0))
            for (i in 1 until points.size) path.lineTo(points.x(i), points.y(i))
            drawnRevision = points.revision
        }
        paint.style = Paint.Style.STROKE; canvas.drawPath(path, paint)
        paint.style = Paint.Style.FILL
        canvas.drawCircle(points.x(points.size - 1), points.y(points.size - 1), paint.strokeWidth * .7f, paint)
        canvas.restoreToCount(saved)
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
    @Suppress("DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
