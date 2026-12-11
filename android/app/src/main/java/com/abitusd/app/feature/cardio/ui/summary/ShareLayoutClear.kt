package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.min

/**
 * Full on a transparent card: the route centred on the card, then the lockup, the figures (label above value,
 * one value size) and the date and place line. No rules. Without a route it becomes Grid3.
 */
internal object ShareLayoutClear {
    private const val LOCKUP = 40f
    private const val LOCKUP_GAP = 40f
    private const val ROUTE_GAP = 48f
    private const val ROUTE_TOP = 20f
    private const val VALUE = 84f
    private const val ROW_GAP = 40f
    private const val STATS_BOTTOM = 110f
    private const val META = 30f
    private const val FILL = 0.9f
    private const val COLUMNS = 3
    private const val MAX_FIGURES = 6
    private const val ROUTE_SHARE = 0.62f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all.take(MAX_FIGURES)
        if (card.route.size < 2 || figures.isEmpty()) {
            ShareLayoutGrid.grid3(b, card)
            return
        }
        val size = ShareLabeled.size(b, figures, VALUE, f.cw / COLUMNS * FILL)
        val rowGap = f.dy(ROW_GAP)
        val statsTop = f.z1 - f.dy(STATS_BOTTOM) - ShareLabeled.gridHeight(f, figures.size, size, rowGap)
        val lockupH = f.dy(LOCKUP)
        val lockupTop = statsTop - f.dy(LOCKUP_GAP) - lockupH
        route(b, lockupTop - f.dy(ROUTE_GAP))
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupH) / 2, lockupTop, lockupH)
        ShareLabeled.grid(b, figures, size, rowGap, statsTop)
        meta(b, card)
    }

    /** Route box centred on the card, as tall as the space above the lockup allows. */
    private fun route(
        b: SceneBuilder,
        limit: Float,
    ) {
        val f = b.frame
        val centre = (f.z0 + f.z1) / 2
        val half = min(min(centre - f.z0 - f.dy(ROUTE_TOP), limit - centre), f.height * ROUTE_SHARE / 2)
        if (half > 0f) b.route(ShareRect(f.left, centre - half, f.right, centre + half))
    }

    /** Date and place, capitalised and centred on the last line. */
    private fun meta(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val text = listOf(ShareLabeled.capital(card.date), card.place).filter { it.isNotBlank() }.joinToString(" · ")
        if (text.isEmpty()) return
        b.text(text, f.cx, f.z1, b.fitText(listOf(text), META, f.cw), Anchor.CENTER, Tone.INK)
    }
}
