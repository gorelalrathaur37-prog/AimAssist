package com.aimassist

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.view.View

class OverlayView(context: Context) : View(context) {
    private val paint = Paint().apply {
        color = Color.CYAN
        strokeWidth = 6f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    private var cue: PointF? = null
    private var aim: PointF? = null

    fun update(cueBall: Ball?, target: Ball?) {
        cue = cueBall?.let { PointF(it.center.x.toFloat(), it.center.y.toFloat()) }
        aim = target?.let { PointF(it.center.x.toFloat(), it.center.y.toFloat()) }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val c = cue ?: return
        val a = aim ?: return

        val dx = a.x - c.x
        val dy = a.y - c.y
        val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (len == 0f) return

        val ex = a.x + (dx / len) * 800f
        val ey = a.y + (dy / len) * 800f

        canvas.drawLine(c.x, c.y, ex, ey, paint)
        paint.color = Color.RED
        canvas.drawCircle(a.x, a.y, 14f, paint)
        paint.color = Color.CYAN
    }
}
