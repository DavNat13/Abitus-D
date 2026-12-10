package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint

/** Ticket: a dashed stub with one row per figure, label on the left and value on the right, dashed rules between rows. */
internal object ShareLayoutTicket {
    /** Height of the ticket list in base px, reserved under the route (three rows and the stub line). */
    const val BLOCK = 680f
    private const val ROW = 96f
    private const val LABEL = 30f
    private const val VALUE = 56f
    private const val RULE = 3f
    private const val DASH_ON = 14f
    private const val DASH_OFF = 10f
    private const val TRACK = 0.18f
    private const val FILL = 0.45f
    private const val TEXT_AT = 0.62f

    fun draw(
        c: Canvas,
        figures: List<Pair<String, String>>,
        w: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        if (figures.isEmpty()) return
        val pad = ShareLayouts.PAD * u
        val row = ROW * u
        val listTop = bottom - BLOCK * u
        val labelSize = ShareText.fitSize(figures.map { it.first.uppercase() }, LABEL * u, (w - 2 * pad) * FILL, false)
        val valueSize = ShareText.fitSize(figures.map { it.second }, VALUE * u, (w - 2 * pad) * FILL, true)
        val rule = dashed(colors.accent, RULE * u, u)
        c.drawLine(pad, listTop, w - pad, listTop, rule)
        figures.forEachIndexed { i, (label, value) ->
            val rowTop = listTop + i * row
            val baseline = rowTop + row * TEXT_AT
            c.drawText(
                label.uppercase(),
                pad,
                baseline,
                ShareText.paint(colors.accent, labelSize, colors, tracking = TRACK, align = Paint.Align.LEFT, muted = true),
            )
            c.drawText(
                value,
                w - pad,
                baseline,
                ShareText.paint(colors.text, valueSize, colors, bold = true, align = Paint.Align.RIGHT, numeric = true),
            )
            if (i < figures.lastIndex) {
                val y = rowTop + row
                c.drawLine(pad, y, w - pad, y, rule)
            }
        }
    }

    private fun dashed(
        color: Int,
        width: Float,
        u: Float,
    ): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = width
            pathEffect = DashPathEffect(floatArrayOf(DASH_ON * u, DASH_OFF * u), 0f)
        }
}
