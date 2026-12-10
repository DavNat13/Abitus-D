package com.abitusd.app.feature.cardio.ui.summary

/**
 * Rotated columns (sections 18 and 19): figures read bottom to top, in columns on the right margin. RotatedRoute
 * keeps three columns and the route on the left; RotatedText shows all the figures and no route. The header sits
 * top left, with the date and the city stacked under the lockup.
 */
internal object ShareLayoutRotated {
    private const val LOCKUP = 40f
    private const val META = 28f
    private const val DATE_LINE = 90f
    private const val CITY_LINE = 134f
    private const val BODY_TOP = 192f
    private const val ROUTE_GAP = 48f
    private const val COLUMN_GAP = 40f
    private const val LABEL_OFFSET = 36f
    private const val LABEL_EDGE = 6f
    private const val ROUTE_FIRST = 88f
    private const val ROUTE_REST = 64f
    private const val TEXT_FIRST = 104f
    private const val TEXT_REST = 72f
    private const val TRACK = 0.18f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
        withRoute: Boolean,
    ) {
        val f = b.frame
        val figures = if (withRoute) card.all.take(3) else card.all
        if (figures.isEmpty()) return
        val firstBase = if (withRoute) ROUTE_FIRST else TEXT_FIRST
        val restBase = if (withRoute) ROUTE_REST else TEXT_REST
        val first = b.fitText(listOf(figures.first().text), firstBase, f.height, bold = true)
        val rest = if (figures.size > 1) b.fitText(figures.drop(1).map { it.text }, restBase, f.height, bold = true) else restBase
        val sizes = figures.mapIndexed { i, _ -> if (i == 0) first else rest }
        val widths = sizes.map { columnWidth(f, it) }
        val bandWidth = widths.sum() + f.dy(COLUMN_GAP) * (figures.size - 1)
        val bandX = f.right - bandWidth
        header(b, card, bandX)
        if (withRoute) b.route(f.routeBox(f.left, bandX - f.dx(ROUTE_GAP), f.y(BODY_TOP), f.z1))
        var x = bandX
        figures.forEachIndexed { i, figure ->
            val size = sizes[i]
            b.text(figure.text, x + CAP_HEIGHT * size, f.z1, size, Anchor.LEFT, Tone.INK, bold = true, numeric = true, rotated = true)
            b.text(
                figure.label.uppercase(),
                x + CAP_HEIGHT * size + f.dy(LABEL_OFFSET),
                f.z1,
                f.size(LABEL_BASE),
                Anchor.LEFT,
                Tone.MUTED,
                tracking = TRACK,
                rotated = true,
            )
            x += widths[i] + f.dy(COLUMN_GAP)
        }
    }

    /** Width of a column: the value's cap height, the label offset and a small margin. */
    private fun columnWidth(
        f: ShareFrame,
        size: Float,
    ): Float = CAP_HEIGHT * size + f.dy(LABEL_OFFSET) + f.dy(LABEL_EDGE)

    private fun header(
        b: SceneBuilder,
        card: ShareCard,
        bandX: Float,
    ) {
        val f = b.frame
        ShareHeader.lockup(b, card, f.left, f.z0, f.dy(LOCKUP))
        val maxWidth = bandX - f.left - f.dx(ROUTE_GAP)
        ShareHeader.meta(b, card.date, f.left, f.y(DATE_LINE), maxWidth, Anchor.LEFT, META)
        if (card.place.isNotBlank()) ShareHeader.meta(b, card.place, f.left, f.y(CITY_LINE), maxWidth, Anchor.LEFT, META)
    }
}
