package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint

/**
 * Solid dark banner: the session name (when the person gave one) and the base figures in a row,
 * bottom left inside the safe zone, with the lockup under them.
 */
internal object ShareLayoutBanner {
    private const val PAD = 72f
    private const val LOGO_HEIGHT = 34f
    private const val LOGO_BOTTOM = 40f
    private const val VALUE = 72f
    private const val LABEL = 26f
    private const val TITLE = 96f
    private const val VALUE_UP = 70f
    private const val LABEL_UP = 150f
    private const val TITLE_UP = 300f
    private const val TRACK = 0.18f

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val pad = PAD * u
        val logoTop = bottom - LOGO_BOTTOM * u - LOGO_HEIGHT * u
        card.logos?.let { ShareLogo.draw(c, it, colors, pad, logoTop, LOGO_HEIGHT * u) }
        val figures = card.figures
        val colW = (w - 2 * pad) / figures.size.coerceAtLeast(1)
        val valueY = logoTop - VALUE_UP * u
        val labelY = logoTop - LABEL_UP * u
        val size = ShareText.fitSize(figures.map { it.second }, VALUE * u, colW * FILL, bold = true)
        figures.forEachIndexed { i, (label, value) ->
            val x = pad + i * colW
            c.drawText(value, x, valueY, ShareText.paint(colors.text, size, colors, bold = true, numeric = true))
            c.drawText(
                label.uppercase(),
                x,
                labelY,
                ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, muted = true),
            )
        }
        if (card.title.isNotBlank()) {
            val titleSize = ShareText.fitSize(listOf(card.title), TITLE * u, w - 2 * pad, bold = true)
            c.drawText(card.title, pad, logoTop - TITLE_UP * u, ShareText.paint(colors.text, titleSize, colors, bold = true, align = Paint.Align.LEFT))
        }
    }

    private const val FILL = 0.9f
}
