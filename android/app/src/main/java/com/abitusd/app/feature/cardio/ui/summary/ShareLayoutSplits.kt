package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/** One km split of the share card: its number, the pace text and the speed that sets the bar length. */
data class ShareSplit(
    val label: String,
    val pace: String,
    val speed: Double,
)

/**
 * Horizontal bars, one per split: the bar grows with the speed of the split and the pace sits on the right.
 * Title and logo at the top; route, date and city are left out.
 */
internal object ShareLayoutSplits {
    private const val PAD = 72f
    private const val LOGO_TOP = 56f
    private const val LOGO_HEIGHT = 34f
    private const val TITLE_Y = 150f
    private const val TITLE = 72f
    private const val AREA_TOP = 240f
    private const val AREA_BOTTOM = 60f
    private const val ROW_MAX = 120f
    private const val INDEX_W = 90f
    private const val PACE_W = 260f
    private const val INDEX = 40f
    private const val PACE = 48f
    private const val BAR_SHARE = 0.55f
    private const val MIN_BAR = 0.12f
    private const val TEXT_SHARE = 0.6f

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val pad = PAD * u
        card.logos?.let { ShareLogo.draw(c, it, colors, (w - ShareLogo.width(LOGO_HEIGHT * u)) / 2, top + LOGO_TOP * u, LOGO_HEIGHT * u) }
        val titleSize = ShareText.fitSize(listOf(card.splitsTitle), TITLE * u, w - 2 * pad, bold = true)
        c.drawText(card.splitsTitle, w / 2, top + TITLE_Y * u, ShareText.paint(colors.text, titleSize, colors, bold = true, align = Paint.Align.CENTER))
        val splits = card.splits
        if (splits.isEmpty()) return
        val areaTop = top + AREA_TOP * u
        val areaBottom = bottom - AREA_BOTTOM * u
        val rowH = minOf(ROW_MAX * u, (areaBottom - areaTop) / splits.size)
        val barX = pad + INDEX_W * u
        val barMax = w - pad - PACE_W * u - barX
        val fastest = splits.maxOf { it.speed }.takeIf { it > 0 } ?: 1.0
        splits.forEachIndexed { i, s ->
            val cy = areaTop + rowH * (i + 0.5f)
            val small = minOf(INDEX * u, rowH * TEXT_SHARE)
            c.drawText(s.label, pad, cy + small * 0.35f, ShareText.paint(colors.accent, small, colors, muted = true, numeric = true))
            val len = barMax * maxOf(MIN_BAR.toDouble(), s.speed / fastest).toFloat()
            val bar = RectF(barX, cy - rowH * BAR_SHARE / 2, barX + len, cy + rowH * BAR_SHARE / 2)
            val radius = bar.height() / 2
            c.drawRoundRect(bar, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.route })
            val big = minOf(PACE * u, rowH * TEXT_SHARE)
            c.drawText(s.pace, w - pad, cy + big * 0.35f, ShareText.paint(colors.text, big, colors, bold = true, align = Paint.Align.RIGHT, numeric = true))
        }
    }
}
