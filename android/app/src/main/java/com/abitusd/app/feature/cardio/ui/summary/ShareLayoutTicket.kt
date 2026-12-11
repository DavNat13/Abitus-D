package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.floor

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
    private const val DOT_TRACK = 0.4f
    private const val META_BASE = 30f
    private const val META_GAP = 20f
    private const val ROUTE_BOTTOM_GAP = 64f
    private const val META_FIT = 0.96f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all
        if (figures.isEmpty()) return
        val step = f.dy(ROW)
        val listBottom = f.z1 - f.dy(META_GAP)
        val listTop = listBottom - step * figures.size
        val lockupTop = listTop - f.dy(LOCKUP_GAP) - f.dy(LOCKUP)
        ShareHeader.lockup(b, card, f.left, lockupTop, f.dy(LOCKUP))
        if (card.route.size >= 2) {
            val routeBottom = f.z1 - f.dy(ROUTE_BOTTOM_GAP) - step * figures.size - f.dy(LOCKUP_GAP + LOCKUP + ROUTE_GAP)
            b.route(f.routeBox(f.left, f.right, f.z0 + f.dy(ROUTE_TOP), routeBottom))
        }
        rows(b, figures, listTop)
        meta(b, card)
    }

    /** Ticket 2: the lockup and the leader rows only, centred as a group in the zone. */
    fun data(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all
        if (figures.isEmpty()) return
        val list = f.dy(ROW) * figures.size
        val top = (f.z0 + f.z1) / 2 - (f.dy(LOCKUP) + f.dy(LOCKUP_GAP) + list) / 2
        ShareHeader.lockup(b, card, f.left, top, f.dy(LOCKUP))
        rows(b, figures, top + f.dy(LOCKUP) + f.dy(LOCKUP_GAP))
    }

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

    private fun rowText(figure: ShareFigure): String = listOf(figure.label, figure.value, figure.unit).filter { it.isNotEmpty() }.joinToString(" ")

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
        val room = valueBox.left - label.right - 2 * gap
        val dot = b.width(".", size, tracking = DOT_TRACK)
        val count = if (room > dot) floor(room / dot).toInt() else 0
        if (count > 0) b.text(".".repeat(count), label.right + gap, baseline, size, Anchor.LEFT, Tone.INK, tracking = DOT_TRACK)
    }

    /** Date and city on one line at the bottom edge, white like the rest of the ticket. */
    private fun meta(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val text = listOf(card.date, card.place).filter { it.isNotBlank() }.joinToString(" · ")
        if (text.isEmpty()) return
        val size = b.fitText(listOf(text), META_BASE, f.cw * META_FIT)
        b.text(text, f.left, f.z1, size, Anchor.LEFT, Tone.INK)
    }
}
