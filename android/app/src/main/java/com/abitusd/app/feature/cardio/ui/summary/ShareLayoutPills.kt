package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.ceil

/**
 * Pills (section 12): the first figure as a full-width pill, the rest in equal pills on a two-column grid. Text is
 * left aligned inside each pill, with no shadow because the pill carries its own fill.
 */
internal object ShareLayoutPills {
    private const val HERO_H = 200f
    private const val HERO_VALUE = 96f
    private const val HERO_BASE = 117f
    private const val HERO_LABEL = 153f
    private const val ROW_H = 136f
    private const val HALF_W = 456f
    private const val COLUMN = 480f
    private const val GAP = 24f
    private const val INSET = 40f
    private const val VALUE = 64f
    private const val VALUE_BASE = 73f
    private const val LABEL_BASE_Y = 109f
    private const val OPTICAL_UP = 24f
    private const val TRACK = 0.18f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all
        if (figures.isEmpty()) return
        val rest = figures.drop(1)
        val rows = ceil(rest.size / 2.0).toInt()
        val gap = f.dy(GAP)
        val total = f.dy(HERO_H) + if (rest.isEmpty()) 0f else gap + rows * f.dy(ROW_H) + (rows - 1) * gap
        val top = (bodyTop + f.z1) / 2 - f.dy(OPTICAL_UP) - total / 2
        hero(b, figures.first(), top)
        val size = b.fitLevel(rest, VALUE, f.dx(HALF_W) - 2 * f.dx(INSET))
        rest.chunked(2).forEachIndexed { r, pair ->
            val rowTop = top + f.dy(HERO_H) + gap + r * (f.dy(ROW_H) + gap)
            pair.forEachIndexed { c, figure ->
                val single = pair.size == 1
                val x = if (single) f.left else f.left + c * f.dx(COLUMN)
                val w = if (single) f.cw else f.dx(HALF_W)
                pill(b, figure, size, ShareRect(x, rowTop, x + w, rowTop + f.dy(ROW_H)))
            }
        }
    }

    private fun hero(
        b: SceneBuilder,
        figure: ShareFigure,
        top: Float,
    ) {
        val f = b.frame
        val box = ShareRect(f.left, top, f.right, top + f.dy(HERO_H))
        b.fill(box)
        val inner = f.cw - 2 * f.dx(INSET)
        val size = b.fitLevel(listOf(figure), HERO_VALUE, inner)
        b.valueGroup(figure, size, box.left + f.dx(INSET), top + f.dy(HERO_BASE), Anchor.LEFT, plain = true)
        b.text(figure.label.uppercase(), box.left + f.dx(INSET), top + f.dy(HERO_LABEL), f.size(LABEL_BASE), Anchor.LEFT, Tone.MUTED, tracking = TRACK, plain = true)
    }

    private fun pill(
        b: SceneBuilder,
        figure: ShareFigure,
        size: Float,
        box: ShareRect,
    ) {
        val f = b.frame
        b.fill(box)
        b.valueGroup(figure, size, box.left + f.dx(INSET), box.top + f.dy(VALUE_BASE), Anchor.LEFT, plain = true)
        b.text(figure.label.uppercase(), box.left + f.dx(INSET), box.top + f.dy(LABEL_BASE_Y), f.size(LABEL_BASE), Anchor.LEFT, Tone.MUTED, tracking = TRACK, plain = true)
    }
}
