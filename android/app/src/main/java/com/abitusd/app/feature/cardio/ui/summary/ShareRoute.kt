package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF

/**
 * Draws the route the way activity apps do: a light halo under a bold line, with a start dot and
 * a finish dot. [points] are already in canvas pixels; [unit] scales the widths.
 */
internal object ShareRoute {
    private const val HALO_WIDTH = 22f
    private const val LINE_WIDTH = 12f
    private const val DOT_RADIUS = 13f
    private const val HALO_ALPHA = 150

    fun draw(
        c: Canvas,
        points: List<PointF>,
        colors: ShareColors,
        unit: Float,
    ) {
        if (points.size < 2) return
        val path = Path()
        points.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
        stroke(c, path, colors.halo, HALO_ALPHA, HALO_WIDTH * unit)
        stroke(c, path, colors.accent, FULL_ALPHA, LINE_WIDTH * unit)
        dot(c, points.first(), colors.text, unit)
        dot(c, points.last(), colors.accent, unit)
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

    private fun dot(
        c: Canvas,
        p: PointF,
        color: Int,
        unit: Float,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        c.drawCircle(p.x, p.y, DOT_RADIUS * unit, paint)
    }

    private const val FULL_ALPHA = 255
}
