package com.abitusd.app.feature.cardio.ui.summary

/**
 * Ticket, as the reference: the route in the middle, then the lockup, one leader row per figure (label, dotted
 * leader, value) in white regular text, and the date and city on the last line. Everything is left aligned.
 */
internal object ShareLayoutTicket {
    private const val ROUTE_TOP = 20f
    private const val ROUTE_GAP = 40f
    private const val LOCKUP = 40f
    private const val LOCKUP_GAP = 40f
    private const val ROW = 60f
    private const val ROW_BASE = 36f
    private const val ROW_FIT = 0.96f
    private const val LEADER_GAP = 18f
    private const val META_BASE = 30f
    private const val META_GAP = 56f
    private const val META_FIT = 0.96f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all
        if (figures.isEmpty()) return
        val metaSize = metaSize(b, card)
        val metaH = metaHeight(metaSize)
        val metaGap = metaGap(b, metaSize)
        val step = f.dy(ROW)
        val listBottom = f.z1 - metaH - metaGap
        val listTop = listBottom - step * figures.size
        val lockupH = f.dy(LOCKUP)
        val lockupTop = listTop - f.dy(LOCKUP_GAP) - lockupH
        ShareHeader.lockup(b, card, f.left, lockupTop, lockupH)
        val routeTop = f.z0 + f.dy(ROUTE_TOP)
        val routeBottom = lockupTop - f.dy(ROUTE_GAP)
        if (card.route.size >= 2 && routeBottom > routeTop) {
            b.route(f.routeBox(f.left, f.right, routeTop, routeBottom))
        }
        rows(b, figures, listTop)
        meta(b, card, metaSize, f.z1)
    }

    /** Ticket 2: the lockup, the leader rows and the date line, centred as a group in the zone. */
    fun data(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all
        if (figures.isEmpty()) return
        val metaSize = metaSize(b, card)
        val metaH = metaHeight(metaSize)
        val metaGap = metaGap(b, metaSize)
        val step = f.dy(ROW)
        val list = step * figures.size
        val lockupH = f.dy(LOCKUP)
        val total = lockupH + f.dy(LOCKUP_GAP) + list + metaGap + metaH
        val top = (f.z0 + f.z1) / 2 - total / 2
        ShareHeader.lockup(b, card, f.left, top, lockupH)
        val listTop = top + lockupH + f.dy(LOCKUP_GAP)
        rows(b, figures, listTop)
        meta(b, card, metaSize, listTop + list + metaGap + metaH)
    }

    private fun metaText(card: ShareCard): String =
        listOf(card.date, card.place).filter { it.isNotBlank() }.joinToString(" · ")

    private fun metaSize(
        b: SceneBuilder,
        card: ShareCard,
    ): Float {
        val text = metaText(card)
        return if (text.isEmpty()) 0f else b.fitText(listOf(text), META_BASE, b.frame.cw * META_FIT)
    }

    private fun metaHeight(size: Float): Float = if (size == 0f) 0f else CAP_HEIGHT * size

    private fun metaGap(
        b: SceneBuilder,
        size: Float,
    ): Float = if (size == 0f) 0f else b.frame.dy(META_GAP)

    private fun rows(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        listTop: Float,
    ) {
        val f = b.frame
        val step = f.dy(ROW)
        val size = b.fitText(figures.map { rowText(it) }, ROW_BASE, f.cw * ROW_FIT)
        figures.forEachIndexed { i, figure ->
            row(b, figure, size, listTop + (i + 0.5f) * step + CAP_HEIGHT * size / 2)
        }
    }

    private fun rowText(figure: ShareFigure): String =
        listOf(figure.label, figure.value, figure.unit)
            .filter {
                it.isNotEmpty()
            }.joinToString(" ")

    /** One row: label on the left, dots filling the gap, value on the right; all in white. */
    private fun row(
        b: SceneBuilder,
        figure: ShareFigure,
        size: Float,
        baseline: Float,
    ) {
        val f = b.frame
        val value = listOf(figure.value, figure.unit).filter { it.isNotEmpty() }.joinToString(" ")
        val label = b.text(figure.label, f.left, baseline, size, Anchor.LEFT, Tone.INK)
        val valueBox = b.text(value, f.right, baseline, size, Anchor.RIGHT, Tone.INK)
        val gap = f.dx(LEADER_GAP)
        val start = label.right + gap
        val end = valueBox.left - gap
        drawDots(b, start, end, size, baseline)
    }

    /** Places one dotted leader string without letterSpacing so it matches measureText on all Android versions. */
    private fun drawDots(
        b: SceneBuilder,
        start: Float,
        end: Float,
        size: Float,
        baseline: Float,
    ) {
        val room = end - start
        val unit = ". "
        val unitW = b.width(unit, size)
        if (unitW <= 0f || room <= b.width(".", size)) return
        var count = (room / unitW).toInt()
        while (count > 0 && b.width(unit.repeat(count).trimEnd(), size) > room) count--
        val dots = unit.repeat(count).trimEnd()
        if (dots.isNotEmpty()) b.text(dots, start, baseline, size, Anchor.LEFT, Tone.INK)
    }

    /** Date and city on one line at the bottom edge, white like the rest of the ticket. */
    private fun meta(
        b: SceneBuilder,
        card: ShareCard,
        size: Float,
        baseline: Float,
    ) {
        val text = metaText(card)
        if (text.isEmpty() || size == 0f) return
        b.text(text, b.frame.left, baseline, size, Anchor.LEFT, Tone.INK)
    }
}
