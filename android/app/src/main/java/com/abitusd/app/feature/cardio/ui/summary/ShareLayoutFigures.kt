package com.abitusd.app.feature.cardio.ui.summary

/** FiguresOnly (section 3): the three base figures as a typographic poster on a transparent card. */
internal object ShareLayoutFigures {
    private const val HERO = 192f
    private const val DISPLAY = 128f
    private const val HERO_LABEL = 30f
    private const val GAP = 64f
    private const val OPTICAL_UP = 24f

    fun figuresOnly(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val bodyTop = ShareHeader.plan(b, card)
        val figures = card.all.take(3)
        if (figures.isEmpty()) return
        val items = stacked(b, figures)
        val gap = f.dy(GAP)
        val centre = (bodyTop + f.z1) / 2 - f.dy(OPTICAL_UP)
        b.stack(items, gap, centre - b.stackHeight(items, gap) / 2, f.cx)
    }

    /** The first figure is the hero; the others share one size, the largest that fits the content width. */
    private fun stacked(
        b: SceneBuilder,
        figures: List<ShareFigure>,
    ): List<Stacked> {
        val hero = b.fitLevel(figures.take(1), HERO, b.frame.cw)
        val rest = if (figures.size > 1) b.fitLevel(figures.drop(1), DISPLAY, b.frame.cw) else DISPLAY
        return figures.mapIndexed { i, figure ->
            if (i == 0) Stacked(figure, hero, HERO_LABEL) else Stacked(figure, rest, LABEL_BASE)
        }
    }
}
