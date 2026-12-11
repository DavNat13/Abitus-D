package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader

/** Card background: the map picture or a colour, plus the top and bottom scrims that keep text readable. */
internal object ShareScrim {
    private const val TOP_SCRIM = 0.26f
    private const val ALPHA_MASK = 0x00FFFFFF
    private const val BOTTOM_BLACK = 0xD9000000.toInt()
    private const val SIDE_WIDTH = 0.62f
    private const val BAND_IN = 0.25f
    private const val BAND_OUT = 0.75f

    fun drawBasemap(
        c: Canvas,
        basemap: ShareBasemap,
        w: Float,
        h: Float,
    ) {
        val bmp = basemap.bitmap
        val k = maxOf(w / bmp.width, h / bmp.height)
        val dx = (w - bmp.width * k) / 2
        val dy = (h - bmp.height * k) / 2
        c.save()
        c.translate(dx, dy)
        c.scale(k, k)
        c.drawBitmap(bmp, 0f, 0f, null)
        c.restore()
    }

    fun drawColour(
        c: Canvas,
        w: Float,
        h: Float,
        colors: ShareColors,
    ) {
        val paint =
            Paint().apply {
                shader = LinearGradient(0f, 0f, w, h, colors.start, colors.end, Shader.TileMode.CLAMP)
            }
        c.drawRect(0f, 0f, w, h, paint)
    }

    /** Fades from the scrim colour to transparent at the top and back from transparent at [bottom]. */
    fun drawScrims(
        c: Canvas,
        w: Float,
        h: Float,
        colors: ShareColors,
        bottom: Float,
    ) {
        val top = h * TOP_SCRIM
        val solid = colors.scrim
        val clearColor = solid and ALPHA_MASK
        c.drawRect(0f, 0f, w, top, gradient(0f, 0f, 0f, top, solid, clearColor))
        c.drawRect(0f, bottom, w, h, gradient(0f, bottom, 0f, h, clearColor, solid))
    }

    /** Soft dark band from [y0] to [y1] behind a block of text on a map, fading out at both ends. */
    fun drawBand(
        c: Canvas,
        w: Float,
        y0: Float,
        y1: Float,
        colors: ShareColors,
    ) {
        val solid = colors.scrim
        val clear = solid and ALPHA_MASK
        val shader =
            LinearGradient(
                0f,
                y0,
                0f,
                y1,
                intArrayOf(clear, solid, solid, clear),
                floatArrayOf(0f, BAND_IN, BAND_OUT, 1f),
                Shader.TileMode.CLAMP,
            )
        c.drawRect(0f, y0, w, y1, Paint().apply { this.shader = shader })
    }

    /** Black gradient from transparent at [top] to dark at [bottom], over the lower part of a map. */
    fun drawBottomFade(
        c: Canvas,
        w: Float,
        top: Float,
        bottom: Float,
    ) {
        c.drawRect(0f, top, w, bottom, gradient(0f, top, 0f, bottom, 0, BOTTOM_BLACK))
    }

    private fun gradient(
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        from: Int,
        to: Int,
    ) = Paint().apply {
        shader = LinearGradient(x0, y0, x1, y1, from, to, Shader.TileMode.CLAMP)
    }
}
