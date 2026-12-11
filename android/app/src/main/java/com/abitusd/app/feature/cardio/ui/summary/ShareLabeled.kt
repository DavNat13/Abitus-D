package com.abitusd.app.feature.cardio.ui.summary

/**
 * Figures with the label above the value, all in white and with one value size: the block used by the Clear
 * Full, RouteStack and StackPlain layouts. Labels are capitalised (first letter upper, the rest lower).
 */
internal object ShareLabeled {
    private const val LABEL = 28f
    private const val LABEL_GAP = 12f
    private const val COLUMNS = 3

    fun capital(text: String): String = text.lowercase().replaceFirstChar { it.uppercase() }

    /** Height of one block: label cap line down to the baseline of the value. */
    fun height(
        f: ShareFrame,
        size: Float,
    ): Float = CAP_HEIGHT * f.size(LABEL) + f.dy(LABEL_GAP) + CAP_HEIGHT * size

    /** One block centred on [cx] with the label cap line at [top]; returns the baseline of the value. */
    fun block(
        b: SceneBuilder,
        figure: ShareFigure,
        size: Float,
        cx: Float,
        top: Float,
        tone: Tone = Tone.INK,
    ): Float {
        val f = b.frame
        val labelSize = f.size(LABEL)
        val labelBaseline = top + CAP_HEIGHT * labelSize
        b.text(capital(figure.label), cx, labelBaseline, labelSize, Anchor.CENTER, tone)
        val baseline = labelBaseline + f.dy(LABEL_GAP) + CAP_HEIGHT * size
        b.valueGroup(figure, size, cx, baseline, Anchor.CENTER, unitTone = tone, tone = tone)
        return baseline
    }

    fun columnHeight(
        f: ShareFrame,
        count: Int,
        size: Float,
        gap: Float,
    ): Float = count * height(f, size) + gap * maxOf(0, count - 1)

    /** Blocks one under another from [top]; [gap] runs from a value baseline to the next label cap line. */
    fun column(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        size: Float,
        gap: Float,
        top: Float,
        cx: Float,
        tone: Tone = Tone.INK,
    ): Float {
        var y = top
        figures.forEach { y = block(b, it, size, cx, y, tone) + gap }
        return y - gap
    }

    /** Largest size up to [base] at which every value fits [maxWidth]: one size for the whole set. */
    fun size(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        base: Float,
        maxWidth: Float,
    ): Float = b.fitLevel(figures, base, maxWidth)

    fun gridHeight(
        f: ShareFrame,
        count: Int,
        size: Float,
        rowGap: Float,
    ): Float {
        val rows = (count + COLUMNS - 1) / COLUMNS
        return rows * height(f, size) + rowGap * maxOf(0, rows - 1)
    }

    /** Rows of up to three columns, a short row centred as a group; returns the bottom of the last row. */
    fun grid(
        b: SceneBuilder,
        figures: List<ShareFigure>,
        size: Float,
        rowGap: Float,
        top: Float,
        tone: Tone = Tone.INK,
    ): Float {
        val f = b.frame
        val cellW = f.cw / COLUMNS
        var y = top
        figures.chunked(COLUMNS).forEach { row ->
            val left = f.cx - row.size * cellW / 2
            row.forEachIndexed { i, figure -> block(b, figure, size, left + (i + 0.5f) * cellW, y, tone) }
            y += height(f, size) + rowGap
        }
        return y - rowGap
    }
}
