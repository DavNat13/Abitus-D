package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF

/**
 * Draws the route: one solid blue line, the same on every card, with no border, plus a start and
 * a finish dot. [points] are in canvas pixels; [unit] scales the widths.
 */
internal object ShareRoute {
    private const val LINE_WIDTH = 12f
    private const val DOT_RADIUS = 13f

    fun draw(
        c: Canvas,
        points: List<PointF>,
        colors: ShareColors,
        unit: Float,
    ) {
        if (points.size < 2) return
        val path = Path()
        points.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
        val line =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.route
                style = Paint.Style.STROKE
                strokeWidth = LINE_WIDTH * unit
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
        c.drawPath(path, line)
        dot(c, points.first(), colors.text, unit)
        dot(c, points.last(), colors.route, unit)
    }

    private fun dot(
        c: Canvas,
        p: PointF,
        color: Int,
        unit: Float,
    ) {
        c.drawCircle(p.x, p.y, DOT_RADIUS * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }
}
