package com.abitusd.app.feature.cardio.ui.summary

/**
 * Figure bands (sections 7 and 8): rows of figures in framed cells, with filete rules above and below each row
 * and dividers between the cells. Grid3 has one row; Grid6 has two, the second one may be short and centred.
 */
internal object ShareLayoutGrid {
    private const val CELL = 312f
    private const val FILL = 0.9f
    private const val PAD = 48f
    private const val SINGLE = 128f
    private const val ROW_VALUE = 96f
    private const val ROW1_VALUE = 88f
    private const val ROW2_VALUE = 72f
    private const val OPTICAL_UP = 24f

    fun grid3(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all.take(3)
        if (figures.isEmpty()) return
        val cellW = f.dx(CELL)
        val size = b.fitLevel(figures, if (figures.size == 1) SINGLE else ROW_VALUE, cellW * FILL)
        val height = f.rowHeight(size, PAD)
        val top = (bodyTop + f.z1) / 2 - f.dy(OPTICAL_UP) - height / 2
        rule(b, f, top)
        b.figureRow(figures, size, PAD, cellW, top)
        rule(b, f, top + height)
    }

    fun grid6(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all.take(6)
        val first = figures.take(3)
        val second = figures.drop(3)
        val cellW = f.dx(CELL)
        val size1 = b.fitLevel(first, ROW1_VALUE, cellW * FILL)
        val size2 = if (second.isEmpty()) ROW2_VALUE else b.fitLevel(second, ROW2_VALUE, cellW * FILL)
        val h1 = f.rowHeight(size1, PAD)
        val h2 = if (second.isEmpty()) 0f else f.rowHeight(size2, PAD)
        val top = (bodyTop + f.z1) / 2 - (h1 + h2) / 2
        rule(b, f, top)
        b.figureRow(first, size1, PAD, cellW, top)
        if (second.isNotEmpty()) {
            rule(b, f, top + h1)
            b.figureRow(second, size2, PAD, cellW, top + h1)
        }
        rule(b, f, top + h1 + h2)
    }

    /** Filete across the content width, 2 px at 45 percent. */
    private fun rule(
        b: SceneBuilder,
        f: ShareFrame,
        y: Float,
    ) {
        b.hRule(f.left, f.right, y, f.dx(RULE_PX), Tone.RULE)
    }
}
