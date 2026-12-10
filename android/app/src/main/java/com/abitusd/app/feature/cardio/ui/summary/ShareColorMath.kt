package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.pow

/** WCAG contrast and the fill behind text pills (section 1.8), in plain Kotlin so the rules run in unit tests. */
internal object ShareColorMath {
    private const val LIGHT_TEXT = 0.18
    private const val BLACK_40 = 0x66
    private const val WHITE_55 = 0x8C
    private const val LINEAR_CUT = 0.03928
    private const val CHANNEL_MAX = 255.0

    /** Relative luminance (WCAG 2.x) of an ARGB colour. */
    fun luminance(argb: Int): Double {
        fun channel(shift: Int): Double {
            val c = ((argb shr shift) and 0xFF) / CHANNEL_MAX
            return if (c <= LINEAR_CUT) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    /** Contrast ratio between two ARGB colours, from 1 to 21. */
    fun contrast(
        a: Int,
        b: Int,
    ): Double {
        val (hi, lo) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    /** Fill behind a pill whose text has colour [text]: black at 40 percent under light text, white at 55 percent under dark. */
    fun pillFill(text: Int): Int =
        if (luminance(text) > LIGHT_TEXT) {
            BLACK_40 shl 24
        } else {
            (WHITE_55 shl 24) or 0x00FFFFFF
        }
}
