package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF

/**
 * Draws the route: one blue line, the same on every card, with a thin white casing under it so it
 * stands out on dark maps and photos, plus a start and a finish dot. [points] are in canvas pixels;
 * [unit] scales the widths.
 */
internal object ShareRoute {
    private const val CASING_WIDTH = 22f
    private const val LINE_WIDTH = 12f
    private const val DOT_RADIUS = 13f
    private const val RING = 5f
    private const val CASING_ALPHA = 200
    private const val FULL_ALPHA = 255

    fun draw(
        c: Canvas,
        points: List<PointF>,
        colors: ShareColors,
        unit: Float,
    ) {
        if (points.size < 2) return
        val path = Path()
        points.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
        stroke(c, path, Color.WHITE, CASING_ALPHA, CASING_WIDTH * unit)
        stroke(c, path, colors.route, FULL_ALPHA, LINE_WIDTH * unit)
        dot(c, points.first(), colors.text, unit)
        dot(c, points.last(), colors.route, unit)
    }

    private fun stroke(
        c: Canvas,
        path: Path,
        color: Int,
        alpha: Int,
        width: Float,
    ) {
        val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                this.alpha = alpha
                style = Paint.Style.STROKE
                strokeWidth = width
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
        c.drawPath(path, paint)
    }

    /** A dot with a white ring, so it reads on any background. */
    private fun dot(
        c: Canvas,
        p: PointF,
        color: Int,
        unit: Float,
    ) {
        c.drawCircle(p.x, p.y, (DOT_RADIUS + RING) * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.WHITE })
        c.drawCircle(p.x, p.y, DOT_RADIUS * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }
}
