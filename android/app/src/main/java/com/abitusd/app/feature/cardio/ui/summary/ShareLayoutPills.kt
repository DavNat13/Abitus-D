package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * Rounded capsules grouped in the centre, one per figure: the lockup, the date, then every figure.
 * Each capsule has a small label above a bold value.
 */
internal object ShareLayoutPills {
    private const val PAD = 72f
    private const val PILL_H = 150f
    private const val PILL_GAP = 28f
    private const val PILL_X = 44f
    private const val LOGO_H = 56f
    private const val VALUE = 56f
    private const val LABEL = 24f
    private const val TRACK = 0.18f
    private const val FILL_ALPHA = 0x2E
    private const val ALPHA_SHIFT = 24

    private class Item(val label: String, val value: String?, val logo: Boolean = false)

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val items = buildList {
            add(Item("", null, logo = true))
            add(Item(card.dateLabel, card.date))
            (card.figures + card.extra).forEach { add(Item(it.first, it.second)) }
        }
        val maxW = w - 2 * PAD * u
        val rows = pack(items, maxW, colors, u)
        val rowH = PILL_H * u + PILL_GAP * u
        var y = (top + bottom) / 2 - (rows.size * rowH - PILL_GAP * u) / 2
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (colors.text and 0x00FFFFFF) or (FILL_ALPHA shl ALPHA_SHIFT)
        }
        for (row in rows) {
            var x = w / 2 - (row.sumOf { it.second.toDouble() }.toFloat() + (row.size - 1) * PILL_GAP * u) / 2
            for ((item, width) in row) {
                val box = RectF(x, y, x + width, y + PILL_H * u)
                c.drawRoundRect(box, PILL_H * u / 2, PILL_H * u / 2, fill)
                draw(c, item, box, colors, u, card)
                x += width + PILL_GAP * u
            }
            y += rowH
        }
    }

    private fun draw(
        c: Canvas,
        item: Item,
        box: RectF,
        colors: ShareColors,
        u: Float,
        card: ShareCard,
    ) {
        val cy = box.centerY()
        if (item.logo) {
            val logos = card.logos ?: return
            ShareLogo.draw(c, logos, colors, box.left + PILL_X * u, cy - LOGO_H * u / 2, LOGO_H * u)
            return
        }
        val size = VALUE * u
        c.drawText(item.label.uppercase(), box.centerX(), cy - size * 0.1f, ShareText.paint(colors.accent, LABEL * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true))
        c.drawText(item.value.orEmpty(), box.centerX(), cy + size * 0.8f, ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
    }

    /** Splits the items into rows that fit [maxW]; each entry keeps its width. */
    private fun pack(
        items: List<Item>,
        maxW: Float,
        colors: ShareColors,
        u: Float,
    ): List<List<Pair<Item, Float>>> {
        val rows = mutableListOf<MutableList<Pair<Item, Float>>>()
        var used = 0f
        for (item in items) {
            val width = width(item, colors, u)
            val needed = if (rows.isEmpty() || rows.last().isEmpty()) width else used + PILL_GAP * u + width
            if (rows.isEmpty() || needed > maxW) {
                rows += mutableListOf(item to width)
                used = width
            } else {
                rows.last() += item to width
                used = needed
            }
        }
        return rows
    }

    private fun width(item: Item, colors: ShareColors, u: Float): Float {
        if (item.logo) return ShareLogo.width(LOGO_H * u) + 2 * PILL_X * u
        val textW = maxOf(
            ShareText.paint(colors.text, VALUE * u, colors, bold = true).measureText(item.value.orEmpty()),
            ShareText.paint(colors.text, LABEL * u, colors, tracking = TRACK).measureText(item.label.uppercase()),
        )
        return textW + 2 * PILL_X * u
    }
}
