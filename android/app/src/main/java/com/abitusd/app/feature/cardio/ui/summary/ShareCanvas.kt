package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import kotlin.math.ceil
import kotlin.math.min

/** Paints the card on [c]; sizes scale from the shorter side (1080 px base), text is centred except the credit. */
internal object ShareCanvas {
    private const val BASE = 1080f
    private const val FOOTER_FADE = 1.1f
    private const val CREDIT = 20f
    private const val CREDIT_LIFT = 0.4f
    private const val PAD = 72f
    private const val CREDIT_TEXT = "© OpenFreeMap · © OpenStreetMap"

    /**
     * Paints the card. [safeTop] and [safeBottom] (base px) keep content out of the bands the story
     * covers: the header starts under the top band and the figures and route end above the bottom one.
     */
    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        h: Float,
        colors: ShareColors,
        basemap: ShareBasemap?,
        layout: ShareLayout,
        progress: Float = 1f,
        safeTop: Float = 0f,
        safeBottom: Float = 0f,
    ) {
        val u = min(w, h) / BASE
        val top = safeTop * u
        val bottom = h - safeBottom * u
        val clear = ShareText.isClear(colors) && basemap == null
        when {
            basemap != null -> ShareScrim.drawBasemap(c, basemap, w, h)
            layout == ShareLayout.Banner -> c.drawColor(colors.start)
            !clear -> ShareScrim.drawColour(c, w, h, colors)
        }
        if (!clear && layout != ShareLayout.Banner) ShareScrim.drawScrims(c, w, h, colors, bottom - ShareLayouts.FOOTER * u * FOOTER_FADE)
        if (layout.drawsRoute) {
            val box = ShareLayouts.routeBox(layout, w, top, bottom, u)
            val route = routePoints(card, basemap, w, box)
            ShareRoute.draw(c, route.take(ceil(route.size * progress).toInt()), colors, u)
        }
        if (layout == ShareLayout.Column && basemap != null) {
            val (y0, y1) = ShareFigures.stackBand(card.figures.size, top, bottom, u)
            ShareScrim.drawBand(c, w, y0, y1, colors)
        }
        if (!layout.custom) ShareHeader.draw(c, card, w, colors, u, top, bottom, layout, clear)
        when (layout) {
            ShareLayout.Full -> {
                ShareFigures.draw(c, card.figures, w, bottom, colors, u)
                if (!clear) ShareFigures.place(c, card.place, w, bottom, colors, u)
            }

            ShareLayout.Column, ShareLayout.FiguresOnly -> {
                ShareFigures.stack(c, card.figures, w, bottom, colors, u, top = top)
            }

            ShareLayout.RouteOnly -> {
                Unit
            }

            ShareLayout.Grid3, ShareLayout.Grid6, ShareLayout.Ticket -> {
                ShareLayouts.draw(c, card, w, top, bottom, colors, u, layout)
            }

            else -> ShareLayoutExtra.draw(c, card, w, top, bottom, colors, u, layout)
        }
        if (basemap != null) credit(c, w, h, colors, u, bottom)
    }

    /** Route points: from the map snapshot when there is one, otherwise fitted into [box]. */
    internal fun routePoints(
        card: ShareCard,
        basemap: ShareBasemap?,
        w: Float,
        box: RectF,
    ): List<PointF> =
        if (basemap != null) {
            val k = w / basemap.bitmap.width
            card.route.map { basemap.pixel(it).let { p -> PointF(p.x * k, p.y * k) } }
        } else {
            fitRoute(card.route, box)
        }

    /** Credit line, right-aligned, [bottom] points above the card's lower edge (above the story reply box). */
    internal fun credit(
        c: Canvas,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
        bottom: Float = h,
    ) {
        c.drawText(
            CREDIT_TEXT,
            w - PAD * u,
            bottom - PAD * u * CREDIT_LIFT,
            ShareText.paint(colors.text, CREDIT * u, colors, align = Paint.Align.RIGHT),
        )
    }
}
