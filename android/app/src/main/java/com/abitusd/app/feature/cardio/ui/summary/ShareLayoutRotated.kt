package com.abitusd.app.feature.cardio.ui.summary

/**
 * Rotated columns, as the Strava reference: two columns on the right, each holding three figures stacked
 * from bottom to top, every figure reading upwards as its capitalised label followed by its value, all in white
 * and one value size. Left column: distance, pace, duration. Right column: elevation gain, maximum altitude,
 * total duration. RotatedRoute keeps the route on the left; RotatedText has no route. The lockup stays top left.
 */
internal object ShareLayoutRotated {
    private const val LOCKUP = 40f
    private const val META = 28f
    private const val DATE_LINE = 90f
    private const val CITY_LINE = 134f
    private const val ROUTE_GAP = 48f
    private const val COLUMN_GAP = 40f
    private const val UNIT_GAP = 24f
    private const val VALUE = 116f
    private const val LABEL = 34f
    private const val SLOT_FIT = 0.85f
    private const val COLUMN_TOP = 24f
    private const val LABEL_SHARE = 0.5f
    private const val ROWS = 3
    private const val TRACK = 0.18f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
        withRoute: Boolean,
    ) {
        val f = b.frame
        val figures = card.all.take(2 * ROWS)
        if (figures.isEmpty()) return
        val top = f.z0 + f.dy(COLUMN_TOP)
        val slot = (f.z1 - top) / ROWS
        val size = valueSize(b, figures, slot * SLOT_FIT)
        val pitch = CAP_HEIGHT * size + f.dy(COLUMN_GAP)
        val rightX = f.right
        val leftX = rightX - pitch
        val bandX = leftX - CAP_HEIGHT * size
        header(b, card, bandX)
        if (withRoute) b.route(f.routeBox(f.left, bandX - f.dx(ROUTE_GAP), top, f.z1))
        val columns = listOf(figures.take(ROWS) to leftX, figures.drop(ROWS) to rightX)
        columns.forEach { (column, x) ->
            column.forEachIndexed { i, figure ->
                unit(b, figure, size, x, f.z1 - (i + 0.5f) * slot)
            }
        }
    }

    /** One rotated figure: its label first, then the value above it, centred on [centre] along the column. */
    private fun unit(
        b: SceneBuilder,
        figure: ShareFigure,
        size: Float,
        x: Float,
        centre: Float,
    ) {
        val f = b.frame
        val label = ShareLabeled.capital(figure.label)
        val labelSize = labelSize(f, size)
        val value = valueText(figure)

        val labelW = b.width(label, labelSize, tracking = TRACK)
        val gap = f.dy(UNIT_GAP)
        val start = centre + (labelW + gap + b.width(value, size, bold = true)) / 2
        b.text(label, x, start, labelSize, Anchor.LEFT, Tone.INK, tracking = TRACK, rotated = true)
        b.text(value, x, start - labelW - gap, size, Anchor.LEFT, Tone.INK, bold = true, numeric = true, rotated = true)
    }

    /** One value size for all the figures: the largest at which every label-and-value unit fits the slot. */
    private fun valueSize(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        maxLength: Float,
    ): Float {
        val f = b.frame
        val gap = f.dy(UNIT_GAP)
        return largestFit(f.size(VALUE), f.u * MIN_TEXT) { s ->
            figures.all { fig ->
                b.width(ShareLabeled.capital(fig.label), labelSize(f, s), tracking = TRACK) + gap + b.width(valueText(fig), s, bold = true) <= maxLength
            }
        }
    }

    /** Labels are the base size, but shrink with a small value so a long label still fits its slot. */
    private fun labelSize(
        f: ShareFrame,
        value: Float,
    ): Float = maxOf(f.u * MIN_TEXT, minOf(f.size(LABEL), value * LABEL_SHARE))

    private fun valueText(figure: ShareFigure): String = listOf(figure.value, figure.unit).filter { it.isNotEmpty() }.joinToString(" ")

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
