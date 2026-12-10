package com.abitusd.app.feature.cardio.ui.summary

/** What a badge poster shows: its badge, an optional eyebrow, the headline lines, and the meta lines under the bar. */
internal class Poster(
    val badge: ShareBadge,
    val eyebrow: String?,
    val lines: List<String>,
    val headSize: Float,
    val numeric: Boolean,
    val meta: List<String>,
    val disc: Boolean,
)

/**
 * The badge poster of StartTime and Location (section 13): disc with the badge, eyebrow, headline, accent bar,
 * meta lines, and the lockup centred at the bottom edge. The block is centred in the zone above the lockup,
 * raised by 8 percent of that zone.
 */
internal object ShareBadgePoster {
    private const val DISC = 168f
    private const val DISC_GAP = 40f
    private const val EYEBROW = 30f
    private const val EYEBROW_GAP = 24f
    private const val LINE_LEAD = 1.1f
    private const val HEADLINE_GAP = 48f
    private const val BAR_H = 8f
    private const val BAR_W = 120f
    private const val META = 30f
    private const val META_GAP = 40f
    private const val META_STEP = 44f
    private const val BADGE = 96f
    private const val LOCKUP = 36f
    private const val RESERVE = 108f
    private const val RAISE = 0.08f
    private const val TRACK = 0.18f

    fun draw(
        b: SceneBuilder,
        card: ShareCard,
        p: Poster,
    ) {
        val f = b.frame
        val metaSize = b.fitText(p.meta.map { it.uppercase() }, META, f.cw, tracking = TRACK)
        val zone = f.z1 - f.dy(RESERVE) - f.z0
        val top = f.z0 + (zone - height(f, p, metaSize)) / 2 - RAISE * zone
        var y = top
        val cx = f.cx
        if (p.disc) {
            val d = f.dy(DISC)
            b.fill(ShareRect(cx - d / 2, y, cx + d / 2, y + d))
            val icon = f.dy(BADGE)
            b.badge(ShareRect(cx - icon / 2, y + d / 2 - icon / 2, cx + icon / 2, y + d / 2 + icon / 2), p.badge, tinted = true)
            y += d + f.dy(DISC_GAP)
        }
        p.eyebrow?.let { eyebrow ->
            val size = f.size(EYEBROW)
            b.text(eyebrow.uppercase(), cx, y + CAP_HEIGHT * size, size, Anchor.CENTER, Tone.MUTED, tracking = TRACK)
            y += CAP_HEIGHT * size + f.dy(EYEBROW_GAP)
        }
        var baseline = y + CAP_HEIGHT * p.headSize
        p.lines.forEach { line ->
            b.text(line, cx, baseline, p.headSize, Anchor.CENTER, Tone.INK, bold = true, numeric = p.numeric)
            baseline += LINE_LEAD * p.headSize
        }
        val barTop = baseline - LINE_LEAD * p.headSize + f.dy(HEADLINE_GAP)
        b.bar(ShareRect(cx - f.dx(BAR_W) / 2, barTop, cx + f.dx(BAR_W) / 2, barTop + f.dy(BAR_H)), f.dy(BAR_H) / 2, Tone.ROUTE)
        var metaBaseline = barTop + f.dy(BAR_H) + f.dy(META_GAP) + CAP_HEIGHT * metaSize
        p.meta.forEach { value ->
            b.text(value.uppercase(), cx, metaBaseline, metaSize, Anchor.CENTER, Tone.MUTED, tracking = TRACK)
            metaBaseline += f.dy(META_STEP)
        }
        val lockupHeight = f.dy(LOCKUP)
        ShareHeader.lockup(b, card, cx - f.lockupWidth(lockupHeight) / 2, f.z1 - lockupHeight, lockupHeight)
    }

    /** Distance from the top of the disc (or the eyebrow, or the headline) to the bottom of the last meta line. */
    private fun height(
        f: ShareFrame,
        p: Poster,
        metaSize: Float,
    ): Float {
        var h = 0f
        if (p.disc) h += f.dy(DISC) + f.dy(DISC_GAP)
        p.eyebrow?.let { h += CAP_HEIGHT * f.size(EYEBROW) + f.dy(EYEBROW_GAP) }
        h += CAP_HEIGHT * p.headSize + (p.lines.size - 1) * LINE_LEAD * p.headSize
        h += f.dy(HEADLINE_GAP) + f.dy(BAR_H)
        if (p.meta.isNotEmpty()) h += f.dy(META_GAP) + CAP_HEIGHT * metaSize + (p.meta.size - 1) * f.dy(META_STEP)
        return h
    }
}
