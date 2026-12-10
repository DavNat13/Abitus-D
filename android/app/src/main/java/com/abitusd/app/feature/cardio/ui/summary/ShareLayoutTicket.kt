package com.abitusd.app.feature.cardio.ui.summary

/**
 * Ticket (section 9): the route above a list of stubs, one row per figure, label on the left and value on the
 * right. Dashed rules mark the perforation and the edges between rows. Without a route the rows are closer
 * together and the list is centred in the body.
 */
internal object ShareLayoutTicket {
    private const val STEP = 88f
    private const val STEP_NO_ROUTE = 120f
    private const val VALUE = 52f
    private const val LABEL_SHARE = 0.45f
    private const val VALUE_SHARE = 0.5f
    private const val BASELINE = 62f
    private const val ROUTE_GAP = 48f
    private const val PERFORATION = 3f
    private const val LABEL_TRACK = 0.18f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all
        if (figures.isEmpty()) return
        val route = card.route.size >= 2
        val step = f.dy(if (route) STEP else STEP_NO_ROUTE)
        val listHeight = step * figures.size
        val listTop = if (route) f.z1 - listHeight else (bodyTop + f.z1) / 2 - listHeight / 2
        if (route) b.route(f.routeBox(f.left, f.right, bodyTop, listTop - f.dy(ROUTE_GAP)))
        val valueSize = b.fitLevel(figures, VALUE, f.cw * VALUE_SHARE)
        val labelSize = labelSize(b, figures)
        figures.forEachIndexed { i, figure ->
            val baseline = listTop + i * step + f.dy(BASELINE)
            b.text(figure.label.uppercase(), f.left, baseline, labelSize, Anchor.LEFT, Tone.MUTED, tracking = LABEL_TRACK)
            b.valueGroup(figure, valueSize, f.right, baseline, Anchor.RIGHT)
        }
        b.hRule(f.left, f.right, listTop, f.dx(PERFORATION), Tone.RULE, dashed = true)
        for (i in 0 until figures.lastIndex) {
            b.hRule(f.left, f.right, listTop + (i + 1) * step, f.dx(RULE_PX), Tone.RULE, dashed = true)
        }
    }

    /** Largest label size (26 at most) at which every label fits the label share of the content width. */
    private fun labelSize(
        b: SceneBuilder,
        figures: List<ShareFigure>,
    ): Float =
        largestFit(b.frame.size(LABEL_BASE), b.frame.u * MIN_TEXT) { s ->
            figures.all { b.width(it.label.uppercase(), s, tracking = LABEL_TRACK) <= b.frame.cw * LABEL_SHARE }
        }
}
