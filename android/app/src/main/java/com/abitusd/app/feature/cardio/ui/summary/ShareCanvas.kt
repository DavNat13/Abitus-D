package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import kotlin.math.ceil
import kotlin.math.min

/** Paints the card on [c]; sizes scale from the shorter side (1080 px base), text is centred except the credit. */
internal object ShareCanvas {
    private const val BASE = 1080f
    private const val PAD = 72f
    private const val WATERMARK_Y = 56f
    private const val TITLE_Y = 150f
    private const val DATE_Y = 218f
    private const val HEADER = 250f
    private const val FOOTER = 470f
    private const val FOOTER_FADE = 1.1f
    private const val ROUTE_MARGIN = 140f
    private const val TITLE = 84f
    private const val DATE = 36f
    private const val WATERMARK = 30f
    private const val CREDIT = 20f
    private const val CREDIT_LIFT = 0.4f
    private const val TRACK = 0.12f
    private const val CREDIT_TEXT = "© OpenFreeMap · © OpenStreetMap"

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        h: Float,
        colors: ShareColors,
        basemap: ShareBasemap?,
        layout: ShareLayout,
        progress: Float = 1f,
    ) {
        val u = min(w, h) / BASE
        val pad = PAD * u
        val clear = ShareText.isClear(colors) && basemap == null
        when {
            basemap != null -> ShareScrim.drawBasemap(c, basemap, w, h)
            !clear -> ShareScrim.drawColour(c, w, h, colors)
        }
        if (!clear) ShareScrim.drawScrims(c, w, h, colors, h - FOOTER * u * FOOTER_FADE)
        if (layout != ShareLayout.FiguresOnly) {
            val box =
                if (layout == ShareLayout.RouteOnly) {
                    RectF(pad, ROUTE_MARGIN * u, w - pad, h - ROUTE_MARGIN * u)
                } else {
                    RectF(pad, HEADER * u, w - pad, h - FOOTER * u)
                }
            val route = routePoints(card, basemap, w, box)
            ShareRoute.draw(c, route.take(ceil(route.size * progress).toInt()), colors, u)
        }
        drawHeader(c, card, w, colors, u, full = layout != ShareLayout.RouteOnly)
        when (layout) {
            ShareLayout.Full -> {
                ShareFigures.draw(c, card.figures, w, h, colors, u)
                ShareFigures.place(c, card.place, w, h, colors, u)
            }

            ShareLayout.Column -> {
                ShareFigures.stack(c, card.figures, card.place, w, h, colors, u, left = false)
            }

            ShareLayout.FiguresOnly -> {
                ShareFigures.stack(c, card.figures, card.place, w, h, colors, u, left = false)
            }

            ShareLayout.RouteOnly -> {
                Unit
            }
        }
        if (basemap != null) credit(c, w, h, colors, u)
    }

    /** Route points: from the map snapshot when there is one, otherwise fitted into [box]. */
    internal fun routePoints(
        card: ShareCard,
        basemap: ShareBasemap?,
        w: Float,
        box: RectF,
    ): List<PointF> =
        if (basemap != null) {
            val k = w / basemap.bitmap.width
            card.route.map { basemap.pixel(it).let { p -> PointF(p.x * k, p.y * k) } }
        } else {
            fitRoute(card.route, box)
        }

    private fun drawHeader(
        c: Canvas,
        card: ShareCard,
        w: Float,
        colors: ShareColors,
        u: Float,
        full: Boolean,
    ) {
        val cx = w / 2
        val center = Paint.Align.CENTER
        c.drawText(
            card.watermark,
            cx,
            WATERMARK_Y * u,
            ShareText.paint(colors.text, WATERMARK * u, colors, bold = true, tracking = TRACK, align = center),
        )
        if (!full) return
        val titleSize = ShareText.fitSize(listOf(card.title), TITLE * u, w - 2 * PAD * u, bold = true)
        c.drawText(
            card.title,
            cx,
            TITLE_Y * u,
            ShareText.paint(colors.text, titleSize, colors, bold = true, align = center),
        )
        c.drawText(
            card.date.uppercase(),
            cx,
            DATE_Y * u,
            ShareText.paint(colors.accent, DATE * u, colors, tracking = TRACK, align = center),
        )
    }

    internal fun credit(
        c: Canvas,
        w: Float,
        h: Float,
        colors: ShareColors,
        u: Float,
    ) {
        c.drawText(
            CREDIT_TEXT,
            w - PAD * u,
            h - PAD * u * CREDIT_LIFT,
            ShareText.paint(colors.text, CREDIT * u, colors, align = Paint.Align.RIGHT),
        )
    }
}
