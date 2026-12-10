package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.RectF

/** Geometry shared by the grid and ticket layouts, and the route box each layout leaves free. */
internal object ShareLayouts {
    internal const val PAD = 72f
    internal const val HEADER = 290f
    internal const val FOOTER = 520f
    private const val ROUTE_MARGIN = 140f
    private const val TICKET_GAP = 40f

    /** Top edge of the route area, in pixels: under the header, or the margin for the route-only layout. */
    fun routeTop(
        layout: ShareLayout,
        top: Float,
        u: Float,
    ): Float =
        if (layout == ShareLayout.RouteOnly || layout == ShareLayout.Ticket) top + ROUTE_MARGIN * u else top + HEADER * u

    /** Bottom edge of the route area, in pixels: above the figures, the ticket list or the margin. */
    fun routeBottom(
        layout: ShareLayout,
        bottom: Float,
        u: Float,
    ): Float =
        when (layout) {
            ShareLayout.RouteOnly -> bottom - ROUTE_MARGIN * u
            ShareLayout.Ticket -> bottom - (ShareLayoutTicket.BLOCK + TICKET_GAP) * u
            else -> bottom - FOOTER * u
        }

    fun routeBox(
        layout: ShareLayout,
        w: Float,
        top: Float,
        bottom: Float,
        u: Float,
    ): RectF {
        val pad = PAD * u
        return RectF(pad, routeTop(layout, top, u), w - pad, routeBottom(layout, bottom, u))
    }

    /** Second row of the six-figure grid: maximum altitude, then the gain, then the total duration. */
    private fun gridExtra(card: ShareCard): List<Pair<String, String>> =
        card.extra.takeIf { it.size == 3 }?.let { listOf(it[1], it[0], it[2]) } ?: card.extra

    /** Paints the figures of a grid or ticket layout inside the space below the header. */
    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
        layout: ShareLayout,
    ) {
        when (layout) {
            ShareLayout.Grid3 -> ShareLayoutGrid.draw(c, card.figures, w, top, bottom, colors, u)
            ShareLayout.Grid6 -> ShareLayoutGrid.draw(c, card.figures + gridExtra(card), w, top, bottom, colors, u)
            ShareLayout.Ticket -> ShareLayoutTicket.draw(c, card.figures + card.extra, w, bottom, colors, u)
            else -> Unit
        }
    }
}
