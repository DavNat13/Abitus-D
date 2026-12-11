package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.min

/**
 * Full on a map: date and city at the top, the route in its own zone, then the lockup (left) over one block of
 * the three base figures in white, label above value. One black gradient rises from the bottom edge; no rules.
 * Without a route it becomes Grid3; on a transparent card it is [ShareLayoutClear].
 */
internal object ShareLayoutFull {
    private const val VALUE = 80f
    private const val LOCKUP = 40f
    private const val LOCKUP_GAP = 36f
    private const val BOTTOM_PAD = 14f
    private const val CELL = 312f
    private const val FILL = 0.9f
    private const val ROUTE_GAP = 48f
    private const val FADE_LIFT = 120f
    private const val COLUMNS = 3

    /** Height of the lockup and the figure block with their nominal sizes; the map framing of [ShareLayoutPlan.mapZone] uses it. */
    fun blockHeight(f: ShareFrame): Float = ShareLabeled.height(f, f.size(VALUE)) + f.dy(LOCKUP_GAP + LOCKUP + BOTTOM_PAD)

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        if (!b.frame.basemap) {
            ShareLayoutClear.plan(b, card)
            return
        }
        if (card.route.size < 2) {
            ShareLayoutGrid.grid3(b, card)
            return
        }
        val f = b.frame
        val bodyTop = ShareHeader.dateLines(b, card)
        val figures = card.all.take(COLUMNS)
        val cellW = min(f.dx(CELL), f.cw / COLUMNS)
        val size = b.fitLevel(figures, VALUE, cellW * FILL)
        val statsTop = f.z1 - f.dy(BOTTOM_PAD) - ShareLabeled.height(f, size)
        val lockupH = f.dy(LOCKUP)
        val lockupTop = statsTop - f.dy(LOCKUP_GAP) - lockupH
        b.route(f.routeBox(f.left, f.right, bodyTop, lockupTop - f.dy(ROUTE_GAP)))
        b.scrim(ShareRect(0f, lockupTop - f.dy(FADE_LIFT), f.w, f.h))
        val left = f.cx - figures.size * (f.cw / COLUMNS) / 2
        ShareHeader.lockup(b, card, left, lockupTop, lockupH, light = true)
        ShareLabeled.grid(b, figures, size, 0f, statsTop, Tone.WHITE)
    }
}
