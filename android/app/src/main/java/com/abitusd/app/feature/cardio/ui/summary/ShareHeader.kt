package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint

/**
 * Logo, title and date of the card. Minimal layouts keep only the logo, at the top or, for route and
 * figure stickers, at the bottom. Full cards show title and date; map columns show the title only.
 */
internal object ShareHeader {
    private const val LOGO_TOP = 56f
    private const val LOGO_BOTTOM = 40f
    private const val TITLE_Y = 150f
    private const val DATE_Y = 218f
    private const val TITLE = 84f
    private const val DATE = 36f
    private const val LOGO = 30f
    private const val LOGO_HEIGHT = 34f
    private const val TRACK = 0.18f
    private const val PAD = 72f

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        colors: ShareColors,
        u: Float,
        top: Float,
        bottom: Float,
        layout: ShareLayout,
        clear: Boolean,
    ) {
        val cx = w / 2
        val center = Paint.Align.CENTER
        val dated = layout == ShareLayout.Full && !clear
        val titled = dated || layout == ShareLayout.Column
        val bottomLogo = layout == ShareLayout.RouteOnly || layout == ShareLayout.FiguresOnly ||
            layout == ShareLayout.Ticket || (layout == ShareLayout.Full && clear)
        val logoH = LOGO_HEIGHT * u
        val logoTop = if (bottomLogo) bottom - LOGO_BOTTOM * u - logoH else top + LOGO_TOP * u
        val logos = card.logos
        if (logos != null) {
            ShareLogo.draw(c, logos, colors, cx - ShareLogo.width(logoH) / 2, logoTop, logoH)
        } else {
            c.drawText(card.watermark, cx, logoTop + logoH, ShareText.paint(colors.text, LOGO * u, colors, bold = true, tracking = TRACK, align = center))
        }
        if (!titled) return
        val titleSize = ShareText.fitSize(listOf(card.title), TITLE * u, w - 2 * PAD * u, bold = true)
        c.drawText(card.title, cx, top + TITLE_Y * u, ShareText.paint(colors.text, titleSize, colors, bold = true, align = center))
        if (dated) {
            c.drawText(card.date.uppercase(), cx, top + DATE_Y * u, ShareText.paint(colors.accent, DATE * u, colors, tracking = TRACK, align = center, muted = true))
        }
    }
}
