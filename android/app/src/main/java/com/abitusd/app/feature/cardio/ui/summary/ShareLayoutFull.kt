package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.min

/**
 * Full (section 4): header, the route in its own zone, and one band of the three base figures at the bottom.
 * On a map the scrim only sits behind the header and the band. Without a route it becomes Grid3.
 */
internal object ShareLayoutFull {
    private const val BAND_VALUE = 80f
    private const val BAND_PAD = 36f
    private const val CELL = 312f
    private const val FILL = 0.9f
    private const val ROUTE_GAP = 48f
    private const val SCRIM_MARGIN = 24f

    /** Height of the band with its nominal value size; the map framing of [ShareLayoutPlan.mapZone] uses it too. */
    fun bandHeight(f: ShareFrame): Float = f.rowHeight(f.size(BAND_VALUE), BAND_PAD)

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
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all.take(3)
        val cellW = min(f.dx(CELL), f.cw / maxOf(1, figures.size))
        val size = b.fitLevel(figures, BAND_VALUE, cellW * FILL)
        val bandTop = f.z1 - f.rowHeight(size, BAND_PAD)
        b.route(f.routeBox(f.left, f.right, bodyTop, bandTop - f.dy(ROUTE_GAP)))
        if (f.basemap) {
            b.scrim(ShareRect(0f, 0f, f.w, bodyTop))
            b.scrim(ShareRect(0f, bandTop - f.dy(SCRIM_MARGIN), f.w, f.h))
        }
        b.hRule(f.left, f.right, bandTop, f.dx(RULE_PX), Tone.RULE)
        b.figureRow(figures, size, BAND_PAD, cellW, bandTop)
        b.hRule(f.left, f.right, f.z1, f.dx(RULE_PX), Tone.RULE)
    }
}
