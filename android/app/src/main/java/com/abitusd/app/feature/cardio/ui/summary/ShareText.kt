package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Paint
import android.graphics.Typeface

/** Text paints of the card: face, tracking, shadow on maps, tabular numbers, muted labels, and sizes that fit. */
internal object ShareText {
    private const val SHADOW = 0.12f
    private const val SHADOW_MIN_PX = 6f
    /** Translucent black (alpha 0x80): a soft halo instead of a muddy dark-blue smudge on clear cards. */
    private const val SHADOW_COLOR = Int.MIN_VALUE
    /** Alpha 60 percent for small text (40 base px or less), so a 26 px label on a photo keeps its edge. */
    private const val SHADOW_SMALL = -0x67000000
    private const val SMALL_TEXT = 40f
    private const val ALPHA_SHIFT = 24
    private const val MUTED_ALPHA = 0xB3
    private const val STEP = 0.02f
    private const val MIN_RATIO = 0.5f

    /** True when the background has no scrim, so text needs its own shadow. */
    fun isClear(colors: ShareColors): Boolean = colors.scrim ushr ALPHA_SHIFT == 0

    fun face(bold: Boolean): Typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT

    /**
     * [numeric] uses tabular figures so values line up; [muted] paints at 70 percent opacity, for labels.
     * [plain] paints without the shadow (text on its own fill). [u] is the scale of base px, for the size rules.
     */
    fun paint(
        color: Int,
        size: Float,
        colors: ShareColors,
        bold: Boolean = false,
        tracking: Float = 0f,
        align: Paint.Align = Paint.Align.LEFT,
        numeric: Boolean = false,
        muted: Boolean = false,
        plain: Boolean = false,
        u: Float = 1f,
    ): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.color = if (muted) (color and 0x00FFFFFF) or (MUTED_ALPHA shl ALPHA_SHIFT) else color
            textSize = size
            typeface = face(bold)
            letterSpacing = tracking
            textAlign = align
            if (numeric) fontFeatureSettings = "tnum"
            if (isClear(colors) && !plain) {
                val shade = if (size <= SMALL_TEXT * u) SHADOW_SMALL else SHADOW_COLOR
                setShadowLayer(maxOf(size * SHADOW, SHADOW_MIN_PX * u), 0f, size * SHADOW / 2, shade)
            }
        }

    /** Largest size up to [size] (not below half of it) at which every text in [texts] fits in [maxWidth]. */
    fun fitSize(
        texts: List<String>,
        size: Float,
        maxWidth: Float,
        bold: Boolean,
    ): Float {
        var s = size
        while (s > size * MIN_RATIO && texts.any { widest(it, s, bold) > maxWidth }) s -= size * STEP
        return s
    }

    private fun widest(
        text: String,
        size: Float,
        bold: Boolean,
    ): Float =
        Paint(Paint.ANTI_ALIAS_FLAG)
            .apply {
                textSize = size
                typeface = face(bold)
            }.measureText(text)
}
