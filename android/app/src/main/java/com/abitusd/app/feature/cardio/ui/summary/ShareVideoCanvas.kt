package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.ceil
import kotlin.math.min

/** Frames of the route video: map or colour, the route to the progress, live figures centred at the bottom. */
internal object ShareVideoCanvas {
    private const val BASE = 1080f
    private const val PAD = 72f
    private const val WATERMARK_Y = 56f
    private const val WATERMARK = 30f
    private const val TRACK = 0.12f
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
        val box = RectF(PAD * u, TOP * u, w - PAD * u, h - BOTTOM * u)
        val points = ShareCanvas.routePoints(card, basemap, w, box)
        val count = ceil(card.route.size * progress).toInt()
        ShareRoute.draw(c, points.take(count), colors, u)
        c.drawText(
            card.watermark,
            w / 2,
            WATERMARK_Y * u,
            ShareText.paint(
                colors.text,
                WATERMARK * u,
                colors,
                bold = true,
                tracking = TRACK,
                align = Paint.Align.CENTER,
            ),
        )
        ShareFigures.draw(c, card.figuresAt(count), w, h, colors, u)
        if (basemap != null) ShareCanvas.credit(c, w, h, colors, u)
    }
}
