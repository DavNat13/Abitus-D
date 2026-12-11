package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.PointF
import kotlin.math.floor
import kotlin.math.min

/** Frames of the route video: map or colour, the route to the progress, live figures centred at the bottom. */
internal object ShareVideoCanvas {
    private const val BASE = 1080f
    private const val PAD = 72f
    private const val WATERMARK_Y = 56f
    private const val LOGO_HEIGHT = 34f
    private const val TOP = 120f
    private const val BOTTOM = 480f

    /** One frame at [scale] times the format size, for the sheet's preview. */
    fun frame(
        card: ShareCard,
        format: ShareFormat,
        colors: ShareColors,
        basemap: ShareBasemap?,
        scale: Float,
        progress: Float,
    ): Bitmap {
        val w = format.width * scale
        val h = format.height * scale
        val bmp = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
        draw(Canvas(bmp), card, w, h, colors, basemap, progress)
        return bmp
    }

    fun draw(
        c: Canvas,
        card: ShareCard,
        w: Float,
        h: Float,
        colors: ShareColors,
        basemap: ShareBasemap?,
        progress: Float,
    ) {
        val u = min(w, h) / BASE
        val clear = ShareText.isClear(colors) && basemap == null
        when {
            basemap != null -> ShareScrim.drawBasemap(c, basemap, w, h)
            !clear -> ShareScrim.drawColour(c, w, h, colors)
        }
        if (!clear) ShareScrim.drawScrims(c, w, h, colors, h - BOTTOM * u)
        val box = ShareRect(PAD * u, TOP * u, w - PAD * u, h - BOTTOM * u)
        val points = ShareCanvas.routePoints(card, basemap, w, box)
        val pos = card.route.size * progress
        ShareRoute.draw(c, partialRoute(points, pos), colors, u)
        card.logos?.let { logos ->
            val height = LOGO_HEIGHT * u
            ShareLogo.draw(c, logos, colors, w / 2 - ShareLogo.width(height) / 2, WATERMARK_Y * u, height)
        }
        ShareFigures.draw(c, card.figuresAt(pos), w, h, colors, u)
        if (basemap != null) ShareCanvas.credit(c, w, h, colors, u)
    }

    /** The route up to [pos] points: whole points, then the head interpolated on the segment being drawn, so it moves every frame. */
    private fun partialRoute(
        points: List<PointF>,
        pos: Float,
    ): List<PointF> {
        val whole = floor(pos).toInt().coerceIn(0, points.size)
        if (whole >= points.size) return points
        val frac = pos - whole
        if (whole == 0 || frac <= 0f) return points.take(whole)
        val a = points[whole - 1]
        val b = points[whole]
        return points.take(whole) + PointF(a.x + (b.x - a.x) * frac, a.y + (b.y - a.y) * frac)
    }
}
