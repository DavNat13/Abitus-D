package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * Six figures stacked in the centre with the logo below. With [withRoute] the route sits behind them,
 * faint; [drawRouteStack] keeps three figures on top and the route with the logo underneath.
 */
internal object ShareLayoutStack {
    private const val ROUTE_ALPHA = 90
    private const val LOGO_HEIGHT = 34f
    private const val LOGO_BOTTOM = 40f
    private const val LOGO_CLEAR = 134f
    private const val ROUTE_TOP = 60f
    private const val FIRST_GAP = 150f
    private const val ROW = 170f
    private const val VALUE = 100f
    private const val VALUE_SHARE = 0.6f
    private const val LABEL_GAP = 96f
    private const val LABEL_SHARE = 0.56f
    private const val LABEL = 28f
    private const val TRACK = 0.18f
    private const val FILL = 0.9f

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
        val figuresBottom = bottom - LOGO_CLEAR * u
        if (withRoute) {
            val box = RectF(ShareLayouts.PAD * u, top + ROUTE_TOP * u, w - ShareLayouts.PAD * u, figuresBottom)
            c.saveLayerAlpha(0f, 0f, w, bottom, ROUTE_ALPHA)
            ShareRoute.draw(c, ShareCanvas.routePoints(card, null, w, box), colors, u)
            c.restore()
        }
        drawRows(c, card.figures + card.extra, w, top, figuresBottom, colors, u)
        logo(c, card, w, bottom, colors, u)
    }

    /** Rows from [top] to [bottom]; the spacing shrinks when the formats are short, so six rows always fit. */
    private fun drawRows(
        c: Canvas,
        figures: List<Pair<String, String>>,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        if (figures.isEmpty()) return
        val first = top + FIRST_GAP * u
        val spacing = if (figures.size > 1) minOf(ROW * u, (bottom - first) / (figures.size - 1)) else ROW * u
        val size = minOf(VALUE * u, spacing * VALUE_SHARE)
        val labelGap = minOf(LABEL_GAP * u, spacing * LABEL_SHARE)
        val valueSize = ShareText.fitSize(figures.map { it.second }, size, (w - 2 * ShareLayouts.PAD * u) * FILL, bold = true)
        figures.forEachIndexed { i, (label, value) ->
            val y = first + i * spacing
            c.drawText(value, w / 2, y, ShareText.paint(colors.text, valueSize, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
            c.drawText(label.uppercase(), w / 2, y - labelGap, ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true))
        }
    }

    fun drawRouteStack(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val middle = (top + bottom) / 2
        ShareFigures.stack(c, card.figures, w, middle, colors, u, top = top)
        val box = RectF(ShareLayouts.PAD * u, middle + ROUTE_TOP * u, w - ShareLayouts.PAD * u, bottom - LOGO_CLEAR * u)
        ShareRoute.draw(c, ShareCanvas.routePoints(card, null, w, box), colors, u)
        logo(c, card, w, bottom, colors, u)
    }

    /** Lockup centred above the bottom safe edge. */
    private fun logo(
        c: Canvas,
        card: ShareCard,
        w: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val logos = card.logos ?: return
        val height = LOGO_HEIGHT * u
        ShareLogo.draw(c, logos, colors, w / 2 - ShareLogo.width(height) / 2, bottom - LOGO_BOTTOM * u - height, height)
    }
}
