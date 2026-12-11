package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.min

/**
 * Collects the elements of one card. Text is measured with [measure], so the boxes that the tests check
 * are the ones the painter fills.
 */
internal class SceneBuilder(
    val frame: ShareFrame,
    private val measure: TextMeasurer,
) {
    val items = mutableListOf<Placed>()

    fun width(
        text: String,
        size: Float,
        bold: Boolean = false,
        tracking: Float = 0f,
    ): Float = measure.width(text, size, bold, tracking)

    fun wrap(
        text: String,
        size: Float,
        bold: Boolean,
        maxWidth: Float,
    ): List<String> = measure.wrap(text, size, bold, maxWidth)

    /** Largest size of [base] (scaled, not below 22 px) at which every text in [texts] fits [maxWidth]. */
    fun fitText(
        texts: List<String>,
        base: Float,
        maxWidth: Float,
        bold: Boolean = false,
        tracking: Float = 0f,
    ): Float =
        largestFit(frame.size(base), frame.u * MIN_TEXT) { s ->
            texts.all { width(it, s, bold, tracking) <= maxWidth }
        }

    /** Size of a headline of [text] from [base] down to [floor], scaled, with its words inside [maxWidth] (see [fitHeadline]). */
    fun headlineSize(
        text: String,
        base: Float,
        floor: Float,
        maxWidth: Float,
        lines: Int,
        bold: Boolean,
    ): Float = measure.fitHeadline(text, frame.size(base), frame.size(floor), frame.u * MIN_TEXT, maxWidth, lines, bold)

    /** Adds a text and returns its box. Empty text adds nothing. */
    fun text(
        value: String,
        x: Float,
        y: Float,
        size: Float,
        anchor: Anchor = Anchor.CENTER,
        tone: Tone = Tone.INK,
        bold: Boolean = false,
        tracking: Float = 0f,
        numeric: Boolean = false,
        plain: Boolean = false,
        rotated: Boolean = false,
    ): ShareRect {
        if (value.isEmpty()) return ShareRect(x, y, x, y)
        val w = width(value, size, bold, tracking)
        val box =
            if (rotated) {
                ShareRect(x - CAP_HEIGHT * size, y - w, x, y)
            } else {
                val left =
                    when (anchor) {
                        Anchor.LEFT -> x
                        Anchor.CENTER -> x - w / 2
                        Anchor.RIGHT -> x - w
                    }
                ShareRect(left, y - CAP_HEIGHT * size, left + w, y)
            }
        items += Placed.Text(box, value, x, y, size, anchor, tone, bold, tracking, numeric, plain, rotated)
        return box
    }

    /** Horizontal rule from [x0] to [x1] centred on [y]. */
    fun hRule(
        x0: Float,
        x1: Float,
        y: Float,
        width: Float,
        tone: Tone,
        dashed: Boolean = false,
    ) {
        items += Placed.Rule(ShareRect(x0, y - width / 2, x1, y + width / 2), width, tone, dashed)
    }

    /** Vertical rule at [x] between [y0] and [y1]. */
    fun vRule(
        x: Float,
        y0: Float,
        y1: Float,
        width: Float,
        tone: Tone,
    ) {
        items += Placed.Rule(ShareRect(x - width / 2, y0, x + width / 2, y1), width, tone, dashed = false)
    }

    fun route(
        box: ShareRect,
        faint: Boolean = false,
    ) {
        items += Placed.Route(box, faint)
    }

    fun badge(
        box: ShareRect,
        badge: ShareBadge,
        tinted: Boolean,
        routeTint: Boolean = false,
    ) {
        items += Placed.Badge(box, badge, tinted, routeTint)
    }

    fun logo(
        box: ShareRect,
        dark: Boolean,
        fallback: String,
        light: Boolean = false,
    ) {
        items += Placed.Logo(box, dark, fallback, light)
    }

    fun fill(
        box: ShareRect,
        radius: Float = min(box.width, box.height) / 2,
    ) {
        items += Placed.Fill(box, radius)
    }

    fun bar(
        box: ShareRect,
        radius: Float,
        tone: Tone,
    ) {
        items += Placed.Bar(box, radius, tone)
    }

    fun scrim(box: ShareRect) {
        items += Placed.Scrim(box)
    }
}
