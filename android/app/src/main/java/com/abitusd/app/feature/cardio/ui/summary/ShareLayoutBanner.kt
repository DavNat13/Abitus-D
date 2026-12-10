package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.min

/**
 * Banner (section 11): the brand template on a solid dark ground. Top bar with the lockup and the date, then the
 * titular (the session name when the person gave one, else the distance as hero), and a band of figures at the
 * bottom, left aligned in cells without dividers.
 */
internal object ShareLayoutBanner {
    private const val LOCKUP = 40f
    private const val DATE = 28f
    private const val TOP_RULE = 72f
    private const val TITLE_TOP = 144f
    private const val TITLE = 112f
    private const val TITLE_MIN = 72f
    private const val TITLE_LINES = 3
    private const val TITLE_LEAD = 1.08f
    private const val CITY_GAP = 32f
    private const val HERO = 224f
    private const val HERO_LABEL = 30f
    private const val BAND = 142f
    private const val BAND_VALUE = 80f
    private const val BAND_PAD = 24f
    private const val BAND_CELLS = 3
    private const val TRACK = 0.18f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val lockupHeight = f.dy(LOCKUP)
        ShareHeader.lockup(b, card, f.left, f.z0, lockupHeight)
        topBar(b, card, f.z0 + lockupHeight / 2)
        b.hRule(f.left, f.right, f.y(TOP_RULE), f.dx(RULE_PX), Tone.HAIRLINE)
        val figures = card.all
        val withTitle = card.title.isNotBlank()
        val bandFigures = if (withTitle) figures.take(BAND_CELLS) else figures.drop(1).take(BAND_CELLS)
        if (withTitle) {
            title(b, card)
        } else if (figures.isNotEmpty()) {
            hero(b, figures.first())
        }
        if (bandFigures.isNotEmpty()) band(b, bandFigures)
    }

    private fun topBar(
        b: SceneBuilder,
        card: ShareCard,
        middle: Float,
    ) {
        val f = b.frame
        val size = f.size(DATE)
        b.text(card.date.uppercase(), f.right, middle + CAP_HEIGHT * size / 2, size, Anchor.RIGHT, Tone.MUTED, tracking = TRACK)
    }

    /** Title in up to three lines, shrunk from 112 to 72 px until it fits (a long word shrinks it further); the city goes under it. */
    private fun title(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val size = b.headlineSize(card.title, TITLE, TITLE_MIN, f.cw, TITLE_LINES, bold = true)
        var baseline = f.y(TITLE_TOP) + CAP_HEIGHT * size
        b.wrap(card.title, size, bold = true, maxWidth = f.cw).forEach { line ->
            b.text(line, f.left, baseline, size, Anchor.LEFT, Tone.INK, bold = true)
            baseline += TITLE_LEAD * size
        }
        val last = baseline - TITLE_LEAD * size
        if (card.place.isNotBlank()) {
            val text = card.place.uppercase()
            val citySize = b.fitText(listOf(text), META_BASE, f.cw, tracking = TRACK)
            b.text(text, f.left, last + f.dy(CITY_GAP) + CAP_HEIGHT * citySize, citySize, Anchor.LEFT, Tone.MUTED, tracking = TRACK)
        }
    }

    private const val META_BASE = 30f

    /** Without a title the distance is the hero, with its label under it. */
    private fun hero(
        b: SceneBuilder,
        figure: ShareFigure,
    ) {
        val f = b.frame
        val size = b.fitLevel(listOf(figure), HERO, f.cw)
        val baseline = f.y(TITLE_TOP) + CAP_HEIGHT * size
        b.valueGroup(figure, size, f.left, baseline, Anchor.LEFT)
        b.text(figure.label.uppercase(), f.left, baseline + f.labelGap(size), f.size(HERO_LABEL), Anchor.LEFT, Tone.MUTED, tracking = TRACK)
    }

    /** Figures in cells of CW / m, left aligned, with a filete above; no dividers. */
    private fun band(
        b: SceneBuilder,
        figures: List<ShareFigure>,
    ) {
        val f = b.frame
        val bandTop = f.z1 - f.dy(BAND)
        val cellW = f.cw / figures.size
        val size = b.fitLevel(figures, BAND_VALUE, min(cellW * CELL_FILL, f.cw))
        b.hRule(f.left, f.right, bandTop, f.dx(RULE_PX), Tone.RULE)
        figures.forEachIndexed { i, figure ->
            val x = f.left + i * cellW
            val baseline = bandTop + f.dy(BAND_PAD) + CAP_HEIGHT * size
            b.valueGroup(figure, size, x, baseline, Anchor.LEFT)
            b.text(figure.label.uppercase(), x, baseline + f.labelGap(size), f.size(LABEL_BASE), Anchor.LEFT, Tone.MUTED, tracking = TRACK)
        }
    }

    private const val CELL_FILL = 0.9f
}
