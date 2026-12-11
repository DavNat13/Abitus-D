package com.abitusd.app.feature.cardio.ui.summary

/**
 * Stacked figures in a centre column. StackPlain (section 5) has no route; StackRoute (section 6) puts the route
 * above three figures without overlapping them. Without a route StackRoute falls back to FiguresOnly.
 */
internal object ShareLayoutStack {
    private const val GAP_PLAIN = 64f
    private const val GAP_MIN = 40f
    private const val GAP_ROUTE = 48f
    private const val ROUTE_GAP = 56f
    private const val OPTICAL_UP = 24f
    private const val SHRINK_STEP = 8f

    /** Every figure with the label above and one value size for all; the stack is centred. */
    fun plain(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        centred(b, card.all, ShareHeader.plan(b, card))
    }

    /** The centred column of [figures] between [bodyTop] and the bottom edge; returns the top of its first label. */
    fun centred(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        bodyTop: Float,
    ): Float {
        val f = b.frame
        if (figures.isEmpty()) return bodyTop
        val bodyHeight = f.z1 - bodyTop - f.dy(OPTICAL_UP)
        var gap = f.dy(GAP_PLAIN)
        var shrink = 0f
        var size = plainSize(b, figures, shrink)
        while (ShareLabeled.columnHeight(f, figures.size, size, gap) > bodyHeight && shrink < MAX_SHRINK) {
            if (gap > f.dy(GAP_MIN)) gap = f.dy(GAP_MIN) else shrink += SHRINK_STEP
            size = plainSize(b, figures, shrink)
        }
        val centre = (bodyTop + f.z1) / 2 - f.dy(OPTICAL_UP)
        val top = centre - ShareLabeled.columnHeight(f, figures.size, size, gap) / 2
        ShareLabeled.column(b, figures, size, gap, top, f.cx)
        return top
    }

    /** One value size: 80 with four or more figures, 96 with fewer, shrunk until the widest fits. */
    private fun plainSize(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        shrink: Float,
    ): Float = ShareLabeled.size(b, figures, (if (figures.size >= 4) MEDIUM else LARGE) - shrink, b.frame.cw)

    /** Route above the three base figures, which stack from the bottom edge; the route gets what the stack leaves. */
    fun withRoute(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all.take(3)
        val first = b.fitLevel(figures.take(1), ROUTE_HERO, b.frame.cw)
        val rest = if (figures.size > 1) b.fitLevel(figures.drop(1), MEDIUM, b.frame.cw) else MEDIUM
        val items = figures.mapIndexed { i, figure ->
            if (i == 0) Stacked(figure, first, ROUTE_HERO_LABEL) else Stacked(figure, rest, LABEL_BASE)
        }
        val pileTop = f.z1 - b.stackHeight(items, f.dy(GAP_ROUTE))
        b.route(f.routeBox(f.left, f.right, bodyTop, pileTop - f.dy(ROUTE_GAP)))
        b.stack(items, f.dy(GAP_ROUTE), pileTop, f.cx)
    }

    private const val LARGE = 96f
    private const val MEDIUM = 80f
    private const val ROUTE_HERO = 112f
    private const val ROUTE_HERO_LABEL = 36f
    private const val MAX_SHRINK = 48f
}
