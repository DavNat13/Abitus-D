package com.abitusd.app.feature.cardio.ui.summary

/**
 * Places the elements of a card for each layout. The result is the list the painter draws, and the list the
 * tests check. RouteOnly and Column keep their own painters (see [ShareLegacy]).
 */
internal object ShareLayoutPlan {
    /** Whether the layout is placed by this plan; the others are painted by [ShareLegacy]. */
    fun planned(layout: ShareLayout): Boolean = layout.planned

    fun plan(
        layout: ShareLayout,
        card: ShareCard,
        frame: ShareFrame,
        measure: TextMeasurer,
    ): List<Placed> {
        val b = SceneBuilder(frame, measure)
        val routed = card.route.size >= 2
        when (layout) {
            ShareLayout.FiguresOnly -> ShareLayoutFigures.figuresOnly(b, card)
            ShareLayout.StackPlain -> ShareLayoutStack.plain(b, card)
            ShareLayout.StackRoute -> if (routed) ShareLayoutStack.withRoute(b, card) else ShareLayoutFigures.figuresOnly(b, card)
            ShareLayout.Full -> ShareLayoutFull.plan(b, card)
            ShareLayout.Grid3 -> ShareLayoutGrid.grid3(b, card)
            ShareLayout.Grid6 -> if (card.all.size <= 3) ShareLayoutGrid.grid3(b, card) else ShareLayoutGrid.grid6(b, card)
            ShareLayout.Ticket -> ShareLayoutTicket.plan(b, card)
            ShareLayout.Banner -> ShareLayoutBanner.plan(b, card)
            ShareLayout.Pills -> ShareLayoutPills.plan(b, card)
            ShareLayout.Splits -> ShareLayoutSplits.plan(b, card)
            ShareLayout.RotatedRoute -> ShareLayoutRotated.plan(b, card, withRoute = routed)
            ShareLayout.RotatedText -> ShareLayoutRotated.plan(b, card, withRoute = false)
            ShareLayout.StartTime -> ShareLayoutBadges.startTime(b, card)
            ShareLayout.Location -> ShareLayoutBadges.location(b, card)
            ShareLayout.DateTicket -> ShareLayoutDateTicket.plan(b, card)
            ShareLayout.RouteStack -> ShareLayoutRouteStack.plan(b, card)
            ShareLayout.TicketData -> ShareLayoutTicket.data(b, card)
            ShareLayout.RouteOnly, ShareLayout.Column -> Unit
        }
        return b.items
    }

    /**
     * Box of the route on a map background, in base px of [format]: the RouteZone of Full, so the map is framed
     * around the route and not around the whole card. Null for the other layouts, which keep the default framing.
     */
    fun mapZone(
        layout: ShareLayout,
        format: ShareFormat,
        place: Boolean,
    ): ShareRect? {
        if (layout != ShareLayout.Full) return null
        val frame =
            ShareFrame.of(
                format.width.toFloat(),
                format.height.toFloat(),
                format.safeTop.toFloat(),
                format.height - format.safeBottom.toFloat(),
                basemap = true,
            )
        val top = ShareHeader.bodyTop(frame, place)
        val bottom = frame.z1 - ShareLayoutFull.bandHeight(frame) - frame.dy(MAP_BAND_GAP)
        return frame.routeBox(frame.left, frame.right, top, bottom)
    }

    private const val MAP_BAND_GAP = 48f
}
