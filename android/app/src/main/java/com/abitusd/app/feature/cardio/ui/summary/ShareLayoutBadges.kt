package com.abitusd.app.feature.cardio.ui.summary

/**
 * StartTime and Location, as the Strava references, all centred. StartTime: eyebrow, time, lockup, rule, then
 * date and city. Location: city, rule, lockup and region, then the date.
 * Missing data falls back: no time shows the date as the headline, no city shows the date.
 */
internal object ShareLayoutBadges {
    private const val TIME = 230f
    private const val CITY = 128f
    private const val EYEBROW = 30f
    private const val REGION = 40f
    private const val META = 30f
    private const val LOCKUP = 40f
    private const val GAP = 40f
    private const val EYEBROW_GAP = 24f
    private const val ICON_GAP = 16f
    private const val RULE_PX = 3f
    private const val RULE_SHARE = 0.7f
    private const val TEXT_SHARE = 0.85f
    private const val TRACK = 0.18f

    fun startTime(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val hasTime = card.startTime.isNotBlank()
        val headline = if (hasTime) card.startTime else card.date
        val eyebrow = card.startLabel.takeIf { it.isNotBlank() }?.uppercase()
        val meta = listOfNotNull(card.date.takeIf { hasTime }, card.place.takeIf { it.isNotBlank() }).joinToString(" · ").uppercase()
        val time = b.fitText(listOf(headline), TIME, f.cw * TEXT_SHARE, bold = true)
        val eyebrowSize = f.size(EYEBROW)
        val metaSize = b.fitText(listOf(meta), META, f.cw * TEXT_SHARE, tracking = TRACK)
        val lockupH = f.dy(LOCKUP)
        val blockH =
            (eyebrow?.let { CAP_HEIGHT * eyebrowSize + f.dy(EYEBROW_GAP) } ?: 0f) +
                CAP_HEIGHT * time + f.dy(GAP) + lockupH + f.dy(GAP) + f.dy(RULE_PX) + f.dy(GAP) + CAP_HEIGHT * metaSize
        var y = f.z0 + (f.z1 - f.z0 - blockH) / 2
        eyebrow?.let {
            b.text(it, f.cx, y + CAP_HEIGHT * eyebrowSize, eyebrowSize, Anchor.CENTER, Tone.INK, tracking = TRACK)
            y += CAP_HEIGHT * eyebrowSize + f.dy(EYEBROW_GAP)
        }
        val baseline = y + CAP_HEIGHT * time
        b.text(headline, f.cx, baseline, time, Anchor.CENTER, Tone.INK, bold = true, numeric = true)
        y = baseline + f.dy(GAP)
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupH) / 2, y, lockupH)
        y += lockupH + f.dy(GAP)
        rule(b, y)
        y += f.dy(RULE_PX) + f.dy(GAP)
        if (meta.isNotEmpty()) b.text(meta, f.cx, y + CAP_HEIGHT * metaSize, metaSize, Anchor.CENTER, Tone.INK, tracking = TRACK)
    }

    fun location(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val place = card.place.trim()
        val city = place.substringBefore(",").trim().ifEmpty { card.date }
        val region = place.substringAfter(",", "").trim()
        val size = b.fitText(listOf(city), CITY, f.cw * TEXT_SHARE, bold = true)
        val regionSize = b.fitText(listOf(region), REGION, f.cw * TEXT_SHARE)
        val metaSize = b.fitText(listOf(card.date), META, f.cw * TEXT_SHARE, tracking = TRACK)
        val lockupH = f.dy(LOCKUP)
        val blockH = CAP_HEIGHT * size + f.dy(GAP) + f.dy(RULE_PX) + f.dy(GAP) + lockupH + f.dy(GAP) + CAP_HEIGHT * metaSize
        var y = f.z0 + (f.z1 - f.z0 - blockH) / 2
        val baseline = y + CAP_HEIGHT * size
        b.text(city, f.cx, baseline, size, Anchor.CENTER, Tone.INK, bold = true)
        y = baseline + f.dy(GAP)
        rule(b, y)
        y += f.dy(RULE_PX) + f.dy(GAP)
        val lockupW = f.lockupWidth(lockupH)
        val regionW = if (region.isEmpty()) 0f else f.dx(ICON_GAP) + b.width(region, regionSize)
        val left = f.cx - (lockupW + regionW) / 2
        ShareHeader.lockup(b, card, left, y, lockupH)
        if (region.isNotEmpty()) {
            b.text(region, left + lockupW + f.dx(ICON_GAP), y + lockupH / 2 + CAP_HEIGHT * regionSize / 2, regionSize, Anchor.LEFT, Tone.INK)
        }
        y += lockupH + f.dy(GAP)
        b.text(card.date.uppercase(), f.cx, y + CAP_HEIGHT * metaSize, metaSize, Anchor.CENTER, Tone.INK, tracking = TRACK)
    }

    private fun rule(
        b: SceneBuilder,
        y: Float,
    ) {
        val f = b.frame
        val half = f.cw * RULE_SHARE / 2
        b.hRule(f.cx - half, f.cx + half, y + f.dy(RULE_PX) / 2, f.dy(RULE_PX), Tone.INK)
    }
}
