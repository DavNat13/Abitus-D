package com.abitusd.app.feature.cardio.ui.summary

/**
 * StartTime (section 14) and Location (section 15), both on the badge poster. Missing data falls back to the
 * date as the headline instead of drawing blanks: no time shows the date, no city shows the date and no disc.
 */
internal object ShareLayoutBadges {
    private const val HOUR = 240f
    private const val CITY = 128f
    private const val CITY_MIN = 72f
    private const val CITY_LINES = 2

    fun startTime(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val hasTime = card.startTime.isNotBlank()
        val headline = if (hasTime) card.startTime else card.date
        val size = b.fitText(listOf(headline), HOUR, b.frame.cw, bold = true)
        val meta = listOfNotNull(if (hasTime) card.date else null, card.place.takeIf { it.isNotBlank() })
        ShareBadgePoster.draw(
            b,
            card,
            Poster(ShareBadge.StartTime, card.startLabel.takeIf { it.isNotBlank() }, listOf(headline), size, hasTime, meta, disc = true),
        )
    }

    fun location(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val city = card.place.trim()
        if (city.isEmpty()) {
            val size = b.fitText(listOf(card.date), CITY, f.cw, bold = true)
            ShareBadgePoster.draw(b, card, Poster(ShareBadge.Location, null, listOf(card.date), size, false, emptyList(), disc = false))
            return
        }
        val size = b.headlineSize(city, CITY, CITY_MIN, f.cw, CITY_LINES, bold = true)
        val lines = b.wrap(city, size, bold = true, maxWidth = f.cw)
        ShareBadgePoster.draw(b, card, Poster(ShareBadge.Location, null, lines, size, false, listOf(card.date), disc = true))
    }
}
