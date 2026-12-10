package com.abitusd.app.feature.cardio.ui.summary

import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.ui.CardioFormat
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** One km split of the share card: its label, its seconds per km and the unit its pace is written in. */
data class ShareSplit(
    val label: String,
    val secondsPerKm: Double,
    val unit: DistanceUnit,
) {
    val pace: String get() = CardioFormat.pace(secondsPerKm, unit)

    val speed: Double get() = if (secondsPerKm > 0) 1 / secondsPerKm else 0.0
}

/**
 * Splits (section 17): one bar per split on a faint track, the bar length relative to the fastest and the slowest
 * split (a relative scale, not from zero). Long rides are grouped so that at most [MAX_ROWS] rows are drawn.
 */
internal object ShareLayoutSplits {
    private const val LOGO = 44f
    private const val TITLE = 56f
    private const val TITLE_BASE = 108f
    private const val DATE_BASE = 152f
    private const val ZONE_TOP = 220f
    private const val TRACK_LEFT = 72f
    private const val TRACK_W = 664f
    private const val INDEX = 32f
    private const val PACE = 44f
    private const val BAR_MAX = 44f
    private const val BAR_SHARE = 0.56f
    private const val BAR_RADIUS = 6f
    private const val PITCH_MIN = 52f
    private const val PITCH_MAX = 88f
    private const val OPTICAL_UP = 24f
    private const val TEXT_LEAD = 0.36f
    private const val MIN_SHARE = 0.25f

    /** Rows drawn on a Story-height card; shorter formats draw fewer, in proportion to their height. */
    const val MAX_ROWS = 12
    private const val MIN_ROWS = 4

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val logoHeight = f.dy(LOGO)
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(logoHeight) / 2, f.z0, logoHeight)
        val titleSize = b.fitText(listOf(card.splitsTitle), TITLE, f.cw, bold = true)
        b.text(card.splitsTitle, f.cx, f.y(TITLE_BASE), titleSize, Anchor.CENTER, Tone.INK, bold = true)
        ShareHeader.meta(b, card.date, f.cx, f.y(DATE_BASE), f.cw)
        if (card.splits.isNotEmpty()) bars(b, blocks(card.splits, rowsFor(b.frame)))
    }

    /** Rows of the card for its height: [MAX_ROWS] on a Story, fewer on shorter formats. */
    private fun rowsFor(f: ShareFrame): Int = (MAX_ROWS * f.v).roundToInt().coerceIn(MIN_ROWS, MAX_ROWS)

    /**
     * The rows drawn: every split while there are at most [cap]; above it, [cap] blocks of consecutive splits of
     * equal size (within one split), each at the average pace of its splits and labelled with its last km.
     */
    fun blocks(
        splits: List<ShareSplit>,
        cap: Int,
    ): List<ShareSplit> {
        if (splits.size <= cap) return splits
        return List(cap) { i ->
            val part = splits.subList(i * splits.size / cap, (i + 1) * splits.size / cap)
            ShareSplit(part.last().label, part.sumOf { it.secondsPerKm } / part.size, part.first().unit)
        }
    }

    private fun bars(
        b: SceneBuilder,
        rows: List<ShareSplit>,
    ) {
        val f = b.frame
        val zoneTop = f.y(ZONE_TOP)
        val zoneH = f.z1 - zoneTop
        val pitch = (zoneH / rows.size).coerceIn(f.dy(PITCH_MIN), f.dy(PITCH_MAX))
        val block = rows.size * pitch
        val start = zoneTop + max(0f, (zoneH - block) / 2 - f.dy(OPTICAL_UP))
        val barH = min(f.dy(BAR_MAX), BAR_SHARE * pitch)
        val radius = min(barH / 2, f.dy(BAR_RADIUS))
        val indexSize = f.size(INDEX)
        val paceSize = f.size(PACE)
        val barX = f.left + f.dx(TRACK_LEFT)
        val trackW = f.dx(TRACK_W)
        rows.forEachIndexed { i, split ->
            val cy = start + pitch * (i + 0.5f)
            val box = ShareRect(barX, cy - barH / 2, barX + trackW, cy + barH / 2)
            b.text(split.label, f.left, cy + TEXT_LEAD * indexSize, indexSize, Anchor.LEFT, Tone.MUTED, numeric = true)
            b.bar(box, radius, Tone.FAINT)
            b.bar(ShareRect(barX, box.top, barX + trackW * share(rows, i), box.bottom), radius, Tone.ROUTE)
            b.text(split.pace, f.right, cy + TEXT_LEAD * paceSize, paceSize, Anchor.RIGHT, Tone.INK, bold = true, numeric = true)
        }
    }

    /** Bar length as a share of the track: 25 percent for the slowest split, 100 for the fastest; the track when all equal. */
    fun share(
        splits: List<ShareSplit>,
        i: Int,
    ): Float {
        val lo = splits.minOf { it.speed }
        val hi = splits.maxOf { it.speed }
        if (hi <= lo) return 1f
        return (MIN_SHARE + (1 - MIN_SHARE) * ((splits[i].speed - lo) / (hi - lo))).toFloat()
    }
}
