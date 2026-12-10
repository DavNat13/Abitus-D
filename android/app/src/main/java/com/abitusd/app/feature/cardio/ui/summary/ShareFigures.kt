package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint

/** The three main figures: a centred row, or a vertical stack with the city under it. */
internal object ShareFigures {
    private const val PAD = 72f
    private const val VALUE = 100f
    private const val VALUE_UP = 52f
    private const val LABEL_UP = 318f
    private const val LABEL = 28f
    private const val LABEL_GAP = 96f
    private const val ROW = 170f
    private const val STACK_SHIFT = 52f
    private const val PLACE_UP = 248f
    private const val PLACE_GAP = 120f
    private const val PLACE = 30f
    private const val TRACK = 0.12f
    private const val FILL = 0.9f
    private const val LEFT_SHARE = 0.6f

    fun draw(
        c: Canvas,
        figures: List<Pair<String, String>>,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val pad = PAD * u
        val colW = (w - 2 * pad) / figures.size.coerceAtLeast(1)
        val labelY = h - LABEL_UP * u
        val valueY = labelY - VALUE_UP * u
        val size = ShareText.fitSize(figures.map { it.second }, VALUE * u, colW * FILL, bold = true)
        figures.forEachIndexed { i, (label, value) ->
            val cx = pad + (i + 0.5f) * colW
            c.drawText(
                value,
                cx,
                valueY,
                ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER),
            )
            c.drawText(
                label.uppercase(),
                cx,
                labelY,
                ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER),
            )
        }
    }

    /** City where the activity started, centred under the figures; nothing when unknown. */
    fun place(
        c: Canvas,
        place: String,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
    ) {
        if (place.isBlank()) return
        val size = ShareText.fitSize(listOf(place), PLACE * u, w - 2 * PAD * u, bold = false)
        c.drawText(
            place,
            w / 2,
            h - PLACE_UP * u,
            ShareText.paint(colors.text, size, colors, align = Paint.Align.CENTER),
        )
    }

    /**
     * Figures one above another, each label over its value, centred on the card's middle line.
     * [left] aligns the stack to the left edge (for a route behind it); otherwise it is centred.
     * The city sits under the last figure with the same alignment.
     */
    fun stack(
        c: Canvas,
        figures: List<Pair<String, String>>,
        place: String,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
        left: Boolean,
        top: Float = 0f,
    ) {
        val pad = PAD * u
        val row = ROW * u
        val x = if (left) pad else w / 2
        val align = if (left) Paint.Align.LEFT else Paint.Align.CENTER
        val width = (if (left) w * LEFT_SHARE - pad else w - 2 * pad) * FILL
        val size = ShareText.fitSize(figures.map { it.second }, VALUE * u, width, bold = true)
        val gaps = (figures.size - 1).coerceAtLeast(0)
        val first = (top + h) / 2 - gaps * row / 2 + STACK_SHIFT * u
        figures.forEachIndexed { i, (label, value) ->
            val y = first + i * row
            c.drawText(value, x, y, ShareText.paint(colors.text, size, colors, bold = true, align = align))
            c.drawText(
                label.uppercase(),
                x,
                y - LABEL_GAP * u,
                ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, align = align),
            )
        }
        if (place.isBlank()) return
        val last = first + gaps * row
        val placeSize = ShareText.fitSize(listOf(place), PLACE * u, width, bold = false)
        c.drawText(place, x, last + PLACE_GAP * u, ShareText.paint(colors.text, placeSize, colors, align = align))
    }
}
