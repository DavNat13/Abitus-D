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
    private const val STACK_BELOW = 40f
    private const val PLACE = 30f
    private const val TRACK = 0.18f
    private const val FILL = 0.9f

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
                ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER, numeric = true),
            )
            c.drawText(
                label.uppercase(),
                cx,
                labelY,
                ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true),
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
        figures: List<Pair<String, String>>,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
        top: Float = 0f,
    ) {
        val pad = PAD * u
        val row = ROW * u
        val width = (w - 2 * pad) * FILL
        val size = ShareText.fitSize(figures.map { it.second }, VALUE * u, width, bold = true)
        val first = stackFirst(figures.size, top, h, u)
        figures.forEachIndexed { i, (label, value) ->
            val y = first + i * row
            c.drawText(value, w / 2, y, ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
            c.drawText(
                label.uppercase(),
                w / 2,
                y - LABEL_GAP * u,
                ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true),
            )
        }
    }
}
