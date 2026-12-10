package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.abitusd.app.R

/** Badge drawables of the share card; the pin takes the text colour as tint, the others keep their own colours. */
enum class ShareBadge(@DrawableRes val res: Int) {
    PrTrophy(R.drawable.ic_share_badge_pr_trophy),
    StartTime(R.drawable.ic_share_badge_start_time),
    Location(R.drawable.ic_share_badge_location_pin),
    DateTicket(R.drawable.ic_share_badge_date_ticket_frame),
    Shoe(R.drawable.ic_share_badge_shoe),
}

/**
 * The official Abitus-D lockup used as watermark on every share template: [light] is the white text
 * variant for dark cards, [dark] is the brand-navy variant for light maps and white frames.
 * [badges] holds the badge drawables of the Fase 2 templates.
 */
data class ShareLogos(
    val light: Drawable,
    val dark: Drawable,
    val badges: Map<ShareBadge, Drawable>,
) {
    /** The variant that reads on the text colour of the card: dark text means a light background. */
    fun pick(colors: ShareColors): Drawable =
        if (ColorUtils.calculateLuminance(colors.text) < DARK_TEXT_LUMINANCE) dark else light

    companion object {
        private const val DARK_TEXT_LUMINANCE = 0.5

        /** Lockup aspect ratio, from the 1107.2 x 200 viewBox of the SVG. */
        const val ASPECT = 1107.2f / 200f

        fun from(context: Context): ShareLogos? {
            val light = ContextCompat.getDrawable(context, R.drawable.ic_share_lockup)?.mutate() ?: return null
            val dark = ContextCompat.getDrawable(context, R.drawable.ic_share_lockup_dark)?.mutate() ?: return null
            val badges =
                ShareBadge.entries.mapNotNull { b -> ContextCompat.getDrawable(context, b.res)?.mutate()?.let { b to it } }.toMap()
            return ShareLogos(light, dark, badges)
        }
    }
}

/** Draws the lockup and the badges with their top-left corner at a point and a height in pixels. */
internal object ShareLogo {
    fun draw(
        c: Canvas,
        logos: ShareLogos,
        colors: ShareColors,
        left: Float,
        top: Float,
        height: Float,
    ) = drawWith(c, logos.pick(colors), left, top, height)

    /** Draws any drawable that keeps its aspect ratio, filling [height] (or [maxWidth] when it is narrower). */
    fun drawWith(
        c: Canvas,
        d: Drawable,
        left: Float,
        top: Float,
        height: Float,
        maxWidth: Float = Float.MAX_VALUE,
    ) {
        val aspect = aspectOf(d)
        val h = minOf(height, maxWidth / aspect)
        val w = h * aspect
        // The drawables are shared by every card render: bounds and draw must not interleave across threads.
        synchronized(d) {
            d.setBounds(left.toInt(), top.toInt(), (left + w).toInt(), (top + h).toInt())
            d.draw(c)
        }
    }

    /** Draws [d] inside [box], keeping its aspect ratio and centring it on both axes. */
    fun drawInside(
        c: Canvas,
        d: Drawable,
        box: ShareRect,
    ) {
        val aspect = aspectOf(d)
        val h = minOf(box.height, box.width / aspect)
        val w = h * aspect
        drawWith(c, d, box.centerX - w / 2, box.centerY - h / 2, h)
    }

    private fun aspectOf(d: Drawable): Float =
        if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) d.intrinsicWidth.toFloat() / d.intrinsicHeight else ShareLogos.ASPECT

    /** Width in pixels of the lockup at [height]; used to centre it or align it to a margin. */
    fun width(height: Float): Float = height * ShareLogos.ASPECT
}
