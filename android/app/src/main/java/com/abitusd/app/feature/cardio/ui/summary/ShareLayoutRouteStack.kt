package com.abitusd.app.feature.cardio.ui.summary

/**
 * RouteStack: the three base figures stacked at the top (label above value, one value size), the route under
 * them and the lockup at the bottom. The route takes what the figures and the lockup leave.
 */
internal object ShareLayoutRouteStack {
    private const val VALUE = 96f
    private const val GAP = 36f
    private const val LOCKUP = 40f
    private const val FIGURES_GAP = 56f
    private const val LOCKUP_GAP = 48f
    private const val FILL = 0.96f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all.take(3)
        var bottom = f.z0
        if (figures.isNotEmpty()) {
            val size = ShareLabeled.size(b, figures, VALUE, f.cw * FILL)
            bottom = ShareLabeled.column(b, figures, size, f.dy(GAP), f.z0, f.cx)
        }
        val lockupH = f.dy(LOCKUP)
        val lockupTop = f.z1 - lockupH
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupH) / 2, lockupTop, lockupH)
        if (card.route.size >= 2) {
            b.route(f.routeBox(f.left, f.right, bottom + f.dy(FIGURES_GAP), lockupTop - f.dy(LOCKUP_GAP)))
        }
    }
}
