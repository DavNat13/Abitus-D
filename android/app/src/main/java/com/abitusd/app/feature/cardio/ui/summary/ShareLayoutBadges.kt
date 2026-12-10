package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * Badges of the share card, each on a transparent background: a start-time capsule, the start city and
 * a date ticket. Every badge ends with the lockup, discreet, at the bottom safe edge.
 */
internal object ShareLayoutBadges {
    private const val LOGO_HEIGHT = 34f
    private const val LOGO_BOTTOM = 40f
    private const val TRACK = 0.18f
    private const val PILL_W = 640f
    private const val PILL_H = 420f
    private const val FILL_ALPHA = 0x2E
    private const val ALPHA_SHIFT = 24
    private const val ICON = 72f
    private const val CAPTION = 30f
    private const val TIME = 170f
    private const val CITY = 120f
    private const val TICKET = 640f
    private const val TICKET_LOGO = 40f
    private const val TICKET_WEEKDAY = 56f
    private const val TICKET_DAY = 280f
    private val BRAND_INK = 0xFF101632.toInt()

    fun startTime(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val middle = (top + bottom) / 2
        val box = RectF(w / 2 - PILL_W * u / 2, middle - PILL_H * u / 2 - 60f * u, w / 2 + PILL_W * u / 2, middle + PILL_H * u / 2 - 60f * u)
        c.drawRoundRect(box, PILL_H * u / 2, PILL_H * u / 2, fill(colors))
        card.logos?.badges?.get(ShareBadge.StartTime)?.let { icon ->
            icon.setTint(colors.text)
            ShareLogo.drawWith(c, icon, w / 2 - ICON * u / 2, box.top + 50f * u, ICON * u)
        }
        c.drawText(card.startLabel.uppercase(), w / 2, box.top + 210f * u, ShareText.paint(colors.accent, CAPTION * u, colors, tracking = TRACK, align = Paint.Align.CENTER, muted = true))
        c.drawText(card.startTime, w / 2, box.top + 340f * u, ShareText.paint(colors.text, TIME * u, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
        logo(c, card, w, bottom, colors, u)
    }

    fun location(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val middle = (top + bottom) / 2
        if (card.place.isNotBlank()) {
            card.logos?.badges?.get(ShareBadge.Location)?.let { pin ->
                pin.setTint(colors.text)
                ShareLogo.drawWith(c, pin, w / 2 - 36f * u, middle - 260f * u, 72f * u)
            }
            val size = ShareText.fitSize(listOf(card.place), CITY * u, w - 2 * ShareLayouts.PAD * u, bold = true)
            c.drawText(card.place, w / 2, middle - 60f * u, ShareText.paint(colors.text, size, colors, bold = true, align = Paint.Align.CENTER))
        }
        logo(c, card, w, bottom, colors, u)
    }

    fun dateTicket(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val logos = card.logos ?: return
        val frame = logos.badges[ShareBadge.DateTicket] ?: return
        val middle = (top + bottom) / 2
        val size = TICKET * u
        val left = w / 2 - size / 2
        val boxTop = middle - size / 2
        ShareLogo.drawWith(c, frame, left, boxTop, size, maxWidth = size)
        val cx = w / 2
        ShareLogo.drawWith(c, logos.dark, cx - ShareLogo.width(TICKET_LOGO * u) / 2, boxTop + 80f * u, TICKET_LOGO * u)
        c.drawText(card.weekday, cx, boxTop + 330f * u, ShareText.paint(BRAND_INK, TICKET_WEEKDAY * u, colors, bold = true, align = Paint.Align.CENTER))
        c.drawText(card.dayNumber, cx, boxTop + 330f * u + TICKET_DAY * u, ShareText.paint(BRAND_INK, TICKET_DAY * u, colors, bold = true, align = Paint.Align.CENTER, numeric = true))
    }

    private fun fill(colors: ShareColors): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = (colors.text and 0x00FFFFFF) or (FILL_ALPHA shl ALPHA_SHIFT) }

    /** Discreet lockup centred at the bottom safe edge. */
    private fun logo(
        c: Canvas,
        card: ShareCard,
        w: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
    ) {
        val logos = card.logos ?: return
        val height = LOGO_HEIGHT * u
        ShareLogo.draw(c, logos, colors, w / 2 - ShareLogo.width(height) / 2, bottom - LOGO_BOTTOM * u - height, height)
    }
}
