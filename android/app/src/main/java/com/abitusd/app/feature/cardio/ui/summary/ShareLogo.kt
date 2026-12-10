package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.abitusd.app.R

/**
 * The official Abitus-D lockup used as watermark on every share template: [light] is the white text
 * variant for dark cards, [dark] is the brand-navy variant for light maps and white frames.
 */
data class ShareLogos(
    val light: Drawable,
    val dark: Drawable,
) {
    /** The variant that reads on the text colour of the card: dark text means a light background. */
    fun pick(colors: ShareColors): Drawable =
        if (ColorUtils.calculateLuminance(colors.text) < DARK_TEXT_LUMINANCE) dark else light

    companion object {
        private const val DARK_TEXT_LUMINANCE = 0.5

        /** Lockup aspect ratio, from the 1107.2 x 200 viewBox of the SVG. */
        const val ASPECT = 1107.2f / 200f

        fun from(context: Context): ShareLogos? {
            val light = ContextCompat.getDrawable(context, R.drawable.ic_share_lockup) ?: return null
            val dark = ContextCompat.getDrawable(context, R.drawable.ic_share_lockup_dark) ?: return null
            return ShareLogos(light, dark)
        }
    }
}

/** Draws the lockup with its top-left corner at ([left], [top]) and the given [height] in pixels. */
internal object ShareLogo {
    fun draw(
        c: Canvas,
        logos: ShareLogos,
        colors: ShareColors,
        left: Float,
        top: Float,
        height: Float,
    ) {
        val d = logos.pick(colors)
        val width = (height * ShareLogos.ASPECT).toInt()
        d.setBounds(left.toInt(), top.toInt(), left.toInt() + width, top.toInt() + height.toInt())
        d.draw(c)
    }

    /** Width in pixels of the lockup at [height]; used to centre it or align it to a margin. */
    fun width(height: Float): Float = height * ShareLogos.ASPECT
}
