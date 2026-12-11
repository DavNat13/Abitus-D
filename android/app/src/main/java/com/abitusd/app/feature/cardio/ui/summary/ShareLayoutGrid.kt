package com.abitusd.app.feature.cardio.ui.summary

/**
 * Grids (sections 7 and 8), as the Strava reference: the lockup top left of the figures, then the figures in
 * columns aligned to the left, each label above its value, with no rules. The date and city sit bottom right.
 * Grid3 has one row; Grid6 has two, and the second one may be short.
 */
internal object ShareLayoutGrid {
    private const val COLUMNS = 3
    private const val LOCKUP = 40f
    private const val LOCKUP_GAP = 56f
    private const val VALUE = 84f
    private const val VALUE_SINGLE = 112f
    private const val VALUE_ROW2 = 72f
    private const val LABEL = 28f
    private const val LABEL_GAP = 12f
    private const val ROW_GAP = 56f
    private const val RESERVE = 110f
    private const val META = 30f
    private const val FILL = 0.9f

    fun grid3(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all.take(COLUMNS)
        if (figures.isEmpty()) return
        val cellW = f.cw / COLUMNS
        val size = b.fitLevel(figures, if (figures.size == 1) VALUE_SINGLE else VALUE, cellW * FILL)
        block(b, card, listOf(figures to size))
    }

    fun grid6(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val figures = card.all.take(2 * COLUMNS)
        val first = figures.take(COLUMNS)
        val second = figures.drop(COLUMNS)
        val cellW = f.cw / COLUMNS
        val rows = mutableListOf(first to b.fitLevel(first, VALUE, cellW * FILL))
        if (second.isNotEmpty()) rows += second to b.fitLevel(second, VALUE_ROW2, cellW * FILL)
        block(b, card, rows)
    }

    /** Lockup, then the rows of figures, centred in the zone above the date line. */
    private fun block(
        b: SceneBuilder,
        card: ShareCard,
        rows: List<Pair<List<ShareFigure>, Float>>,
    ) {
        val f = b.frame
        val labelSize = f.size(LABEL)
        val lockupH = f.dy(LOCKUP)
        val rowHeights = rows.map { (_, size) -> CAP_HEIGHT * labelSize + f.dy(LABEL_GAP) + CAP_HEIGHT * size }
        val height = lockupH + f.dy(LOCKUP_GAP) + rowHeights.sum() + f.dy(ROW_GAP) * (rows.size - 1).coerceAtLeast(0)
        var y = f.z0 + (f.z1 - f.dy(RESERVE) - f.z0 - height) / 2
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupH) / 2, y, lockupH)
        y += lockupH + f.dy(LOCKUP_GAP)
        rows.forEachIndexed { i, (figures, size) ->
            cells(b, figures, size, labelSize, f.cw / COLUMNS, y)
            y += rowHeights[i] + f.dy(ROW_GAP)
        }
        meta(b, card)
    }

    /** One row: each figure centred in its column, label above value; a short row is centred as a group. */
    private fun cells(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        size: Float,
        labelSize: Float,
        cellW: Float,
        top: Float,
    ) {
        val f = b.frame
        val rowLeft = f.cx - figures.size * cellW / 2
        figures.forEachIndexed { i, figure ->
            val cx = rowLeft + (i + 0.5f) * cellW
            val labelBaseline = top + CAP_HEIGHT * labelSize
            b.text(figure.label, cx, labelBaseline, labelSize, Anchor.CENTER, Tone.INK)
            b.valueGroup(figure, size, cx, labelBaseline + f.dy(LABEL_GAP) + CAP_HEIGHT * size, Anchor.CENTER)
        }
    }

    /** Date and city, bottom right, capitalised as given. */
    private fun meta(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val text = listOf(card.date, card.place).filter { it.isNotBlank() }.joinToString(" · ")
        if (text.isEmpty()) return
        val size = b.fitText(listOf(text), META, f.cw)
        b.text(text, f.right, f.z1, size, Anchor.RIGHT, Tone.INK)
    }
}
