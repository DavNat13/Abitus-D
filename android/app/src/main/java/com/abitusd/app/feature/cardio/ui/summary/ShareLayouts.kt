package com.abitusd.app.feature.cardio.ui.summary

/** Route boxes of the legacy layouts (RouteOnly and Column) in the original 1080-px geometry. */
internal object ShareLayouts {
    internal const val PAD = 72f
    internal const val HEADER = 290f
    internal const val FOOTER = 520f
    private const val ROUTE_MARGIN = 140f

    /** Top edge of the route area, in pixels: under the header, or the margin for the route-only layout. */
    fun routeTop(
        layout: ShareLayout,
        top: Float,
        u: Float,
    ): Float = if (layout == ShareLayout.RouteOnly) top + ROUTE_MARGIN * u else top + HEADER * u

    /** Bottom edge of the route area, in pixels: above the figures, or the margin for the route-only layout. */
    fun routeBottom(
        layout: ShareLayout,
        bottom: Float,
        u: Float,
    ): Float = if (layout == ShareLayout.RouteOnly) bottom - ROUTE_MARGIN * u else bottom - FOOTER * u

    fun routeBox(
        layout: ShareLayout,
        w: Float,
        top: Float,
        bottom: Float,
        u: Float,
    ): ShareRect {
        val pad = PAD * u
        return ShareRect(pad, routeTop(layout, top, u), w - pad, routeBottom(layout, bottom, u))
    }
}
