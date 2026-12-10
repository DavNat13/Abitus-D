package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Paint
import kotlin.math.max
import kotlin.math.min

/** Width in px of one line of text at a size, bold or not, with letter spacing in em. */
internal fun interface TextMeasurer {
    fun width(
        text: String,
        size: Float,
        bold: Boolean,
        tracking: Float,
    ): Float
}

/** Measures with the same face the card paints with; tests inject their own estimate instead. */
internal object AndroidTextMeasurer : TextMeasurer {
    override fun width(
        text: String,
        size: Float,
        bold: Boolean,
        tracking: Float,
    ): Float =
        Paint(Paint.ANTI_ALIAS_FLAG)
            .apply {
                textSize = size
                typeface = ShareText.face(bold)
                letterSpacing = tracking
            }.measureText(text)
}

private const val STEP = 0.02f

/** Largest size from [maxSize] down, in steps of 2 percent and never below [floor], for which [fits] holds. */
internal fun largestFit(
    maxSize: Float,
    floor: Float,
    fits: (Float) -> Boolean,
): Float {
    val low = min(floor, maxSize)
    val step = max(maxSize * STEP, 0.5f)
    var s = maxSize
    while (s > low && !fits(s)) s = max(low, s - step)
    return s
}

/** Width of the widest word of [text]: a word cannot be wrapped, so it sets the least width a line needs. */
internal fun TextMeasurer.widestWord(
    text: String,
    size: Float,
    bold: Boolean,
): Float = text.split(' ').filter { it.isNotEmpty() }.maxOfOrNull { width(it, size, bold, 0f) } ?: 0f

/**
 * Size of a headline of [text]: the largest from [maxSize] down to [floor] at which the wrap keeps [lines] lines and
 * the widest word fits [maxWidth]. When the floor is not enough for the word, the size keeps shrinking down to [minSize].
 */
internal fun TextMeasurer.fitHeadline(
    text: String,
    maxSize: Float,
    floor: Float,
    minSize: Float,
    maxWidth: Float,
    lines: Int,
    bold: Boolean,
): Float {
    fun wordFits(s: Float): Boolean = widestWord(text, s, bold) <= maxWidth
    val size = largestFit(maxSize, floor) { s -> wrap(text, s, bold, maxWidth).size <= lines && wordFits(s) }
    return if (wordFits(size)) size else largestFit(size, minSize, ::wordFits)
}

/** Greedy word wrap at [maxWidth]; a single word wider than that keeps its own line. */
internal fun TextMeasurer.wrap(
    text: String,
    size: Float,
    bold: Boolean,
    maxWidth: Float,
    tracking: Float = 0f,
): List<String> {
    val lines = mutableListOf<String>()
    var line = ""
    for (word in text.split(' ').filter { it.isNotEmpty() }) {
        val candidate = if (line.isEmpty()) word else "$line $word"
        if (line.isEmpty() || width(candidate, size, bold, tracking) <= maxWidth) {
            line = candidate
        } else {
            lines += line
            line = word
        }
    }
    if (line.isNotEmpty()) lines += line
    return lines
}
