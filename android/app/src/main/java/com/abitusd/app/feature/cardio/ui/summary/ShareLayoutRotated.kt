package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * Six figures in columns on the right margin, each read bottom to top (rotated 90 degrees). The logo sits
 * top left; with [withRoute] the route is centred in the space the columns leave free.
 */
internal object ShareLayoutRotated {
    private const val PAD = 72f
    private const val LOGO_TOP = 56f
    private const val LOGO_HEIGHT = 34f
    private const val PITCH = 88f
    private const val VALUE = 60f
    private const val LABEL = 24f
    private const val VALUE_X = 50f
    private const val LABEL_X = 22f
    private const val TRACK = 0.18f
    private const val ROUTE_TOP = 200f
    private const val ROUTE_GAP = 40f

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
        withRoute: Boolean,
    ) {
        val pad = PAD * u
        val figures = card.figures + card.extra
        val bandW = figures.size * PITCH * u
        val bandX = w - pad - bandW
        card.logos?.let { ShareLogo.draw(c, it, colors, pad, top + LOGO_TOP * u, LOGO_HEIGHT * u) }
        if (withRoute) {
            val box = RectF(pad, top + ROUTE_TOP * u, maxOf(bandX - ROUTE_GAP * u, pad + 1f), bottom - pad)
            ShareRoute.draw(c, ShareCanvas.routePoints(card, null, w, box), colors, u)
        }
        val size = ShareText.fitSize(figures.map { it.second }, VALUE * u, (bottom - top) * 0.6f, bold = true)
        figures.forEachIndexed { i, (label, value) ->
            val x = bandX + i * PITCH * u
            column(c, value, x + VALUE_X * u, bottom, ShareText.paint(colors.text, size, colors, bold = true, numeric = true))
            column(c, label.uppercase(), x + (VALUE_X + LABEL_X) * u, bottom, ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, muted = true))
        }
    }

    /** Draws [text] starting at ([x], [y]) reading upwards: the canvas turns -90 degrees around that point. */
    private fun column(
        c: Canvas,
        text: String,
        x: Float,
        y: Float,
        paint: Paint,
    ) {
        c.save()
        c.translate(x, y)
        c.rotate(-90f)
        c.drawText(text, 0f, 0f, paint)
        c.restore()
    }
}
