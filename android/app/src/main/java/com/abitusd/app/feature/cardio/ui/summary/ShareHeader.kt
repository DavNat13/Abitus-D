package com.abitusd.app.feature.cardio.ui.summary

/**
 * The shared header of the card (section 2 of the design spec): lockup, date and city, centred under the top
 * edge. The header of the card has no title: the activity name is never printed.
 */
internal object ShareHeader {
    private const val LOCKUP = 44f
    private const val DATE_LINE = 90f
    private const val CITY_LINE = 134f
    private const val META = 30f
    private const val WITH_CITY = 144f
    private const val WITHOUT_CITY = 100f
    private const val BODY_GAP = 48f
    private const val TRACK = 0.18f

    /** Adds the header and returns the absolute y where the body of the card starts. */
    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ): Float {
        val f = b.frame
        val city = card.place.isNotBlank()
        val height = f.dy(LOCKUP)
        lockup(b, card, f.cx - f.lockupWidth(height) / 2, f.z0, height)
        return dateLines(b, card)
    }

    /** Date and city lines of the header, without the lockup; returns the top of the body. */
    fun dateLines(
        b: SceneBuilder,
        card: ShareCard,
    ): Float {
        val f = b.frame
        val city = card.place.isNotBlank()
        meta(b, card.date, f.cx, f.y(DATE_LINE), f.cw)
        if (city) meta(b, card.place, f.cx, f.y(CITY_LINE), f.cw)
        return bodyTop(f, city)
    }

    /** Top of the body: the header and its gap, 44 base px shorter when the card has no city. */
    fun bodyTop(
        f: ShareFrame,
        city: Boolean,
    ): Float = f.y((if (city) WITH_CITY else WITHOUT_CITY) + BODY_GAP)

    /** Lockup with its top-left corner at ([left], [top]); the watermark text stands in when there are no logos. */
    fun lockup(
        b: SceneBuilder,
        card: ShareCard,
        left: Float,
        top: Float,
        height: Float,
        dark: Boolean = false,
        light: Boolean = false,
    ) {
        b.logo(ShareRect(left, top, left + b.frame.lockupWidth(height), top + height), dark, card.watermark, light)
    }

    /** Upper-case meta line (date, city) on [baseline], fitted to [maxWidth] and never below 22 px. */
    fun meta(
        b: SceneBuilder,
        value: String,
        x: Float,
        baseline: Float,
        maxWidth: Float,
        anchor: Anchor = Anchor.CENTER,
        base: Float = META,
    ) {
        val text = value.uppercase()
        val size = b.fitText(listOf(text), base, maxWidth, tracking = TRACK)
        b.text(text, x, baseline, size, anchor, Tone.MUTED, tracking = TRACK)
    }
}
