package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas

/** Routes the Fase 2 layouts to their painters; each one draws its own logo, header and route. */
internal object ShareLayoutExtra {
    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        top: Float,
        bottom: Float,
        colors: ShareColors,
        u: Float,
        layout: ShareLayout,
    ) {
        when (layout) {
            ShareLayout.StackRoute -> ShareLayoutStack.draw(c, card, w, top, bottom, colors, u, withRoute = true)
            ShareLayout.StackPlain -> ShareLayoutStack.draw(c, card, w, top, bottom, colors, u, withRoute = false)
            ShareLayout.RouteStack -> ShareLayoutStack.drawRouteStack(c, card, w, top, bottom, colors, u)
            ShareLayout.Banner -> ShareLayoutBanner.draw(c, card, w, top, bottom, colors, u)
            ShareLayout.Pills -> ShareLayoutPills.draw(c, card, w, top, bottom, colors, u)
            ShareLayout.Splits -> ShareLayoutSplits.draw(c, card, w, top, bottom, colors, u)
            ShareLayout.RotatedRoute -> ShareLayoutRotated.draw(c, card, w, top, bottom, colors, u, withRoute = true)
            ShareLayout.RotatedText -> ShareLayoutRotated.draw(c, card, w, top, bottom, colors, u, withRoute = false)
            ShareLayout.StartTime -> ShareLayoutBadges.startTime(c, card, w, top, bottom, colors, u)
            ShareLayout.Location -> ShareLayoutBadges.location(c, card, w, top, bottom, colors, u)
            ShareLayout.DateTicket -> ShareLayoutBadges.dateTicket(c, card, w, top, bottom, colors, u)
            else -> Unit
        }
    }
}
