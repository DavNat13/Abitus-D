package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.max
import kotlin.math.min

/**
 * DateTicket (section 16): a ticket frame, 3 to 4, centred on the card. Everything inside it is placed in frame
 * units (600 x 800) and scaled by k; the frame carries its own lockup, so the card has none outside.
 */
internal object ShareLayoutDateTicket {
    private const val FRAME_W = 600f
    private const val FRAME_H = 800f
    private const val FIT = 0.7f
    private const val CENTRE = 0.46f
    private const val LOCKUP_TOP = 72f
    private const val LOCKUP_H = 36f
    private const val RULE_Y = 140f
    private const val RULE_W = 360f
    private const val WEEKDAY_Y = 250f
    private const val WEEKDAY = 52f
    private const val WEEKDAY_TRACK = 0.12f
    private const val DAY_Y = 560f
    private const val DAY = 300f
    private const val DATE_Y = 650f
    private const val DATE_W = 480f
    private const val DATE = 30f
    private const val DATE_TRACK = 0.18f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        val k = min(1f, FIT * (f.height / f.u) / FRAME_H) * f.u
        val width = FRAME_W * k
        val height = FRAME_H * k
        val left = f.cx - width / 2
        val top = f.z0 + CENTRE * f.height - height / 2
        fun x(fx: Float): Float = left + fx * k

        fun y(fy: Float): Float = top + fy * k
        b.badge(ShareRect(left, top, left + width, top + height), ShareBadge.DateTicket, tinted = false)
        val lockupHeight = LOCKUP_H * k
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupHeight) / 2, y(LOCKUP_TOP), lockupHeight, dark = true)
        b.hRule(x(FRAME_W / 2 - RULE_W / 2), x(FRAME_W / 2 + RULE_W / 2), y(RULE_Y), RULE_PX * k, Tone.ROUTE_SOFT)
        val minimum = f.u * MIN_TEXT
        b.text(
            card.weekday,
            f.cx,
            y(WEEKDAY_Y),
            max(minimum, WEEKDAY * k),
            Anchor.CENTER,
            Tone.BRAND,
            bold = true,
            tracking = WEEKDAY_TRACK,
            plain = true,
        )
        b.text(card.dayNumber, f.cx, y(DAY_Y), max(minimum, DAY * k), Anchor.CENTER, Tone.BRAND, bold = true, numeric = true, plain = true)
        val date = card.date.uppercase()
        val dateSize = largestFit(max(minimum, DATE * k), minimum) { s -> b.width(date, s, tracking = DATE_TRACK) <= DATE_W * k }
        b.text(date, f.cx, y(DATE_Y), dateSize, Anchor.CENTER, Tone.BRAND_MUTED, tracking = DATE_TRACK, plain = true)
    }
}
