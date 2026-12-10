package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import kotlin.math.ceil
import kotlin.math.min

/**
 * Painters of the layouts that keep their original arrangement: RouteOnly (route with the logo at the bottom),
 * Column (route with the figures stacked on it, logo at the top) and RouteStack (three figures over the route).
 */
internal object ShareLegacy {
    private const val BASE = 1080f
    private const val FOOTER_FADE = 1.1f
    private const val LOGO_HEIGHT = 34f
    private const val LOGO_EDGE = 40f
    private const val LOGO_TOP = 56f
    private const val ROUTE_TOP = 60f
    private const val LOGO_CLEAR = 134f
    private const val PAD = 72f

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        h: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        basemap: ShareBasemap?,
        layout: ShareLayout,
        progress: Float,
        clear: Boolean,
    ) {
        val u = min(w, h) / BASE
        if (!clear) ShareScrim.drawScrims(c, w, h, colors, bottom - ShareLayouts.FOOTER * u * FOOTER_FADE)
        when (layout) {
            ShareLayout.RouteOnly -> {
                route(c, card, basemap, w, ShareLayouts.routeBox(layout, w, top, bottom, u), colors, u, progress)
                logo(c, card, w, colors, u, bottom - LOGO_EDGE * u - LOGO_HEIGHT * u)
            }

            ShareLayout.Column -> {
                route(c, card, basemap, w, ShareLayouts.routeBox(layout, w, top, bottom, u), colors, u, progress)
                if (basemap != null) {
                    val (y0, y1) = ShareFigures.stackBand(card.figures.size, top, bottom, u)
                    ShareScrim.drawBand(c, w, y0, y1, colors)
                }
                logo(c, card, w, colors, u, top + LOGO_TOP * u)
                ShareFigures.stack(c, card.figures, w, bottom, colors, u, top = top)
            }

            ShareLayout.RouteStack -> drawRouteStack(c, card, w, top, bottom, colors, u)
            else -> Unit
        }
    }

    private fun route(
        c: Canvas,
        card: ShareCard,
        basemap: ShareBasemap?,
        w: Float,
        box: ShareRect,
        colors: ShareColors,
        u: Float,
        progress: Float,
    ) {
        val points = ShareCanvas.routePoints(card, basemap, w, box)
        ShareRoute.draw(c, points.take(ceil(points.size * progress).toInt()), colors, u)
    }

    /** Three figures in the upper part, the route below them and the logo at the bottom. */
    private fun drawRouteStack(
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
        val box = ShareRect(PAD * u, middle + ROUTE_TOP * u, w - PAD * u, bottom - LOGO_CLEAR * u)
        ShareRoute.draw(c, ShareCanvas.routePoints(card, null, w, box), colors, u)
        logo(c, card, w, colors, u, bottom - LOGO_EDGE * u - LOGO_HEIGHT * u)
    }

    private fun logo(
        c: Canvas,
        card: ShareCard,
        w: Float,
        colors: ShareColors,
        u: Float,
        top: Float,
    ) {
        val logos = card.logos ?: return
        val height = LOGO_HEIGHT * u
        ShareLogo.draw(c, logos, colors, w / 2 - ShareLogo.width(height) / 2, top, height)
    }
}
