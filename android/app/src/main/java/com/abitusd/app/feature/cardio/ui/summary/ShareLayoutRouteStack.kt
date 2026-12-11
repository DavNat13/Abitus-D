package com.abitusd.app.feature.cardio.ui.summary

/**
 * RouteStack: the three base figures (label above value, one value size), the route under them and the lockup
 * below the route. The whole group is centred on the card, horizontally and vertically.
 */
internal object ShareLayoutRouteStack {
    private const val VALUE = 96f
    private const val GAP = 36f
    private const val LOCKUP = 40f
    private const val FIGURES_GAP = 56f
    private const val LOCKUP_GAP = 48f
    private const val ROUTE_H = 640f
    private const val FILL = 0.96f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all.take(3)
        val routed = card.route.size >= 2
        val size = if (figures.isEmpty()) VALUE else ShareLabeled.size(b, figures, VALUE, f.cw * FILL)
        val figuresH = if (figures.isEmpty()) 0f else ShareLabeled.columnHeight(f, figures.size, size, f.dy(GAP))
        val routeH = if (routed) f.dy(ROUTE_H) else 0f
        val lockupH = f.dy(LOCKUP)
        val total =
            figuresH + (if (figures.isEmpty()) 0f else f.dy(FIGURES_GAP)) +
                routeH + (if (routed) f.dy(LOCKUP_GAP) else 0f) + lockupH
        var y = f.z0 + (f.height - total) / 2
        if (figures.isNotEmpty()) {
            ShareLabeled.column(b, figures, size, f.dy(GAP), y, f.cx)
            y += figuresH + f.dy(FIGURES_GAP)
        }
        if (routed) {
            b.route(f.routeBox(f.left, f.right, y, y + routeH))
            y += routeH + f.dy(LOCKUP_GAP)
        }
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupH) / 2, y, lockupH)
    }
}
