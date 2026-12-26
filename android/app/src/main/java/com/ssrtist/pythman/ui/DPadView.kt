package com.ssrtist.pythman.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.ssrtist.pythman.engine.Direction
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

/**
 * Translucent retro arcade D-pad supporting both taps and thumb-rolling
 * across directions without lifting the finger.
 */
class DPadView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var onDirectionSelected: ((Direction) -> Unit)? = null

    private var activeDirection: Direction? = null
    private val rect = RectF()
    private val arrowPath = Path()

    private val baseBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 16, 24, 48)
        style = Paint.Style.FILL
    }

    private val activeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 255, 255, 0)
        style = Paint.Style.FILL
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 173, 216, 230)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * resources.displayMetrics.density
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val activeArrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val cx = width / 2f
        val cy = height / 2f
        val arm = size * 0.30f
        val halfArm = arm / 2f
        val reach = size * 0.46f
        val corner = size * 0.06f

        // Subtle outer ring
        canvas.drawCircle(cx, cy, size * 0.48f, baseBgPaint)

        // Four directional arms
        drawArm(canvas, Direction.UP, cx - halfArm, cy - reach, cx + halfArm, cy - halfArm, corner)
        drawArm(canvas, Direction.DOWN, cx - halfArm, cy + halfArm, cx + halfArm, cy + reach, corner)
        drawArm(canvas, Direction.LEFT, cx - reach, cy - halfArm, cx - halfArm, cy + halfArm, corner)
        drawArm(canvas, Direction.RIGHT, cx + halfArm, cy - halfArm, cx + reach, cy + halfArm, corner)

        // Center hub
        rect.set(cx - halfArm, cy - halfArm, cx + halfArm, cy + halfArm)
        canvas.drawRect(rect, baseBgPaint)
        canvas.drawCircle(cx, cy, halfArm * 0.45f, borderPaint)
    }

    private fun drawArm(
        canvas: Canvas,
        dir: Direction,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        corner: Float
    ) {
        val isActive = activeDirection == dir
        rect.set(left, top, right, bottom)
        canvas.drawRoundRect(rect, corner, corner, if (isActive) activeBgPaint else baseBgPaint)
        canvas.drawRoundRect(rect, corner, corner, borderPaint)

        val cx = (left + right) / 2f
        val cy = (top + bottom) / 2f
        val r = min(right - left, bottom - top) * 0.28f

        arrowPath.reset()
        when (dir) {
            Direction.UP -> {
                arrowPath.moveTo(cx, cy - r)
                arrowPath.lineTo(cx - r, cy + r * 0.7f)
                arrowPath.lineTo(cx + r, cy + r * 0.7f)
            }
            Direction.DOWN -> {
                arrowPath.moveTo(cx, cy + r)
                arrowPath.lineTo(cx - r, cy - r * 0.7f)
                arrowPath.lineTo(cx + r, cy - r * 0.7f)
            }
            Direction.LEFT -> {
                arrowPath.moveTo(cx - r, cy)
                arrowPath.lineTo(cx + r * 0.7f, cy - r)
                arrowPath.lineTo(cx + r * 0.7f, cy + r)
            }
            Direction.RIGHT -> {
                arrowPath.moveTo(cx + r, cy)
                arrowPath.lineTo(cx - r * 0.7f, cy - r)
                arrowPath.lineTo(cx - r * 0.7f, cy + r)
            }
        }
        arrowPath.close()
        canvas.drawPath(arrowPath, if (isActive) activeArrowPaint else arrowPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val dir = resolveDirection(event.x, event.y)
                if (dir != null) {
                    if (dir != activeDirection) {
                        activeDirection = dir
                        invalidate()
                    }
                    onDirectionSelected?.invoke(dir)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activeDirection = null
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun resolveDirection(x: Float, y: Float): Direction? {
        val dx = x - width / 2f
        val dy = y - height / 2f
        val deadZone = min(width, height) * 0.08f
        if (hypot(dx, dy) < deadZone) return null
        return if (abs(dx) > abs(dy)) {
            if (dx > 0) Direction.RIGHT else Direction.LEFT
        } else {
            if (dy > 0) Direction.DOWN else Direction.UP
        }
    }
}
