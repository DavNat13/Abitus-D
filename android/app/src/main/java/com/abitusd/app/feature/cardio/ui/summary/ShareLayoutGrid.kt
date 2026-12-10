package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.ceil

/** Figures in a grid of tiles, three per row, centred in the space below the header. */
internal object ShareLayoutGrid {
    private const val COLUMNS = 3
    private const val GAP = 24f
    private const val TILE_H = 300f
    private const val TILE_RADIUS = 36f
    private const val TILE_ALPHA = 40
    private const val VALUE = 84f
    private const val LABEL = 28f
    private const val LABEL_DOWN = 80f
    private const val BOTTOM_MARGIN = 72f
    private const val FILL = 0.86f
    private const val TRACK = 0.12f

    fun draw(
        c: Canvas,
        figures: List<Pair<String, String>>,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        if (figures.isEmpty()) return
        val pad = ShareLayouts.PAD * u
        val gap = GAP * u
        val tileW = (w - 2 * pad - (COLUMNS - 1) * gap) / COLUMNS
        val tileH = TILE_H * u
        val rows = ceil(figures.size / COLUMNS.toDouble()).toInt()
        val total = rows * tileH + (rows - 1) * gap
        val space = top + ShareLayouts.HEADER * u
        val start = (space + bottom - BOTTOM_MARGIN * u) / 2 - total / 2
        val valueSize = ShareText.fitSize(figures.map { it.second }, VALUE * u, tileW * FILL, bold = true)
        val labelSize = ShareText.fitSize(figures.map { it.first.uppercase() }, LABEL * u, tileW * FILL, bold = false)
        val tile = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.text
            alpha = TILE_ALPHA
        }
        figures.forEachIndexed { i, (label, value) ->
            val x = pad + (i % COLUMNS) * (tileW + gap)
            val y = start + (i / COLUMNS) * (tileH + gap)
            c.drawRoundRect(RectF(x, y, x + tileW, y + tileH), TILE_RADIUS * u, TILE_RADIUS * u, tile)
            val cx = x + tileW / 2
            val valueY = y + tileH / 2
            c.drawText(
                value,
                cx,
                valueY,
                ShareText.paint(colors.text, valueSize, colors, bold = true, align = Paint.Align.CENTER),
            )
            c.drawText(
                label.uppercase(),
                cx,
                valueY + LABEL_DOWN * u,
                ShareText.paint(colors.accent, labelSize, colors, tracking = TRACK, align = Paint.Align.CENTER),
            )
        }
    }
}
