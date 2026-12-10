package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint

/**
 * Figures painted directly on the canvas: the bottom row of the route video, and the stacks of the legacy Column
 * and RouteStack layouts.
 */
internal object ShareFigures {
    private const val PAD = 72f
    private const val VALUE = 100f
    private const val VALUE_UP = 52f
    private const val LABEL_UP = 318f
    private const val LABEL = 28f
    private const val LABEL_GAP = 96f
    private const val ROW = 170f
    private const val STACK_SHIFT = 52f
    private const val STACK_BELOW = 40f
    private const val TRACK = 0.18f
    private const val FILL = 0.9f

    /** Values of a row of figures, centred in equal columns, with their labels under them. */
    fun draw(
        c: Canvas,
        figures: List<ShareFigure>,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val pad = PAD * u
        val colW = (w - 2 * pad) / figures.size.coerceAtLeast(1)
        val labelY = h - LABEL_UP * u
        val valueY = labelY - VALUE_UP * u
        val size = ShareText.fitSize(figures.map { it.text }, VALUE * u, colW * FILL, bold = true)
        figures.forEachIndexed { i, figure ->
            val cx = pad + (i + 0.5f) * colW
            c.drawText(figure.text, cx, valueY, ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
            c.drawText(
                figure.label.uppercase(),
                cx,
                labelY,
                ShareText.paint(colors.text, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true),
            )
        }
    }

    /** Baseline of the first figure in a stack; shared with [stackBand] so the scrim lines up with the text. */
    private fun stackFirst(
        count: Int,
        top: Float,
        h: Float,
        u: Float,
    ): Float = (top + h) / 2 - (count - 1).coerceAtLeast(0) * ROW * u / 2 + STACK_SHIFT * u

    /** Vertical span (top, bottom) of a stack with its labels, for the dark band behind it. */
    fun stackBand(
        count: Int,
        top: Float,
        h: Float,
        u: Float,
    ): Pair<Float, Float> {
        val first = stackFirst(count, top, h, u)
        val last = first + (count - 1).coerceAtLeast(0) * ROW * u
        return (first - (LABEL_GAP + LABEL * 2) * u) to (last + STACK_BELOW * u)
    }

    /** Figures one above another, each label over its value, centred on the card's middle line. */
    fun stack(
        c: Canvas,
        figures: List<ShareFigure>,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
        top: Float = 0f,
    ) {
        val width = (w - 2 * PAD * u) * FILL
        val size = ShareText.fitSize(figures.map { it.text }, VALUE * u, width, bold = true)
        val first = stackFirst(figures.size, top, h, u)
        figures.forEachIndexed { i, figure ->
            val y = first + i * ROW * u
            c.drawText(figure.text, w / 2, y, ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
            c.drawText(
                figure.label.uppercase(),
                w / 2,
                y - LABEL_GAP * u,
                ShareText.paint(colors.text, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true),
            )
        }
    }
}
