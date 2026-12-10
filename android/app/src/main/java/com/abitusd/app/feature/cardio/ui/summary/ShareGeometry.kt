package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.max
import kotlin.math.min

/** Base width of the card in pixels; sizes are written in base px and scaled by the export scale. */
internal const val CARD_BASE = 1080f

/** Width of the content column in base px, centred on the card. */
internal const val CONTENT_W = 936f

/** Side margin of the card in base px, used when no safe band applies. */
internal const val MARGIN = 72f

/** Height of the Story content zone in base px (1580 minus 260); shorter formats shrink vertical sizes by [ShareFrame.v]. */
internal const val STORY_ZONE_H = 1320f

/** Height of a capital letter as a share of the font size: the cap line sits this far above the baseline. */
internal const val CAP_HEIGHT = 0.72f

/** Smallest text size in base px after scaling. */
internal const val MIN_TEXT = 22f

/** Width of rules and dividers in base px. */
internal const val RULE_PX = 2f

/** Lockup aspect ratio, from the 1107.2 x 200 viewBox of the SVG. */
internal const val LOCKUP_ASPECT = 1107.2f / 200f

/** Gap under a figure value before its label, in base px (never less than a quarter of the value size). */
private const val LABEL_GAP = 36f
private const val LABEL_SHARE = 0.25f
private const val ROUTE_SHARE = 0.62f
private const val CREDIT_RESERVE = 48f

/** Rectangle in canvas pixels. Plain Kotlin, so the layout geometry runs in unit tests without Android. */
internal data class ShareRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2
    val centerY: Float get() = (top + bottom) / 2

    fun inset(d: Float): ShareRect = ShareRect(left + d, top + d, right - d, bottom - d)

    /** True when the two rectangles share some area (touching edges do not count). */
    fun overlaps(other: ShareRect): Boolean =
        left < other.right && other.left < right && top < other.bottom && other.top < bottom
}

/**
 * Geometry of one card. [z0] and [z1] bound the content zone; [u] scales base px to canvas px and [v] shrinks
 * the vertical sizes when the zone is shorter than the Story's, so every format keeps the Story's budget.
 */
internal class ShareFrame(
    val w: Float,
    val h: Float,
    val z0: Float,
    val z1: Float,
    val basemap: Boolean,
) {
    val u: Float = min(w, h) / CARD_BASE
    val cx: Float = w / 2
    val cw: Float = CONTENT_W * u
    val left: Float = cx - cw / 2
    val right: Float = cx + cw / 2
    val height: Float = z1 - z0
    val v: Float = min(1f, height / (STORY_ZONE_H * u))

    /** Vertical base px to canvas px. */
    fun dy(base: Float): Float = base * u * v

    /** Horizontal base px to canvas px. */
    fun dx(base: Float): Float = base * u

    /** Absolute y of a base offset below [z0]. */
    fun y(base: Float): Float = z0 + dy(base)

    /** Text size of a base size: scaled, never below [MIN_TEXT] px. */
    fun size(base: Float): Float = max(MIN_TEXT * u, base * u * v)

    fun lockupWidth(height: Float): Float = height * LOCKUP_ASPECT

    /** Distance from the cap line of a value of [size] to the top of the next element under its label. */
    fun labelGap(size: Float): Float = max(dy(LABEL_GAP), LABEL_SHARE * size)

    /** Height of a figure block: cap line of the value down to the label baseline. */
    fun blockHeight(size: Float): Float = CAP_HEIGHT * size + labelGap(size)

    /** Height of a figure row (a band cell): padding above and below, then the block. */
    fun rowHeight(
        size: Float,
        pad: Float,
    ): Float = 2 * dy(pad) + CAP_HEIGHT * size + labelGap(size)

    /** RouteZone: a box inside the given edges, at most 62 percent of the card height, centred vertically. */
    fun routeBox(
        left: Float,
        right: Float,
        top: Float,
        bottom: Float,
    ): ShareRect {
        val room = max(0f, bottom - top)
        val h = min(room, height * ROUTE_SHARE)
        val y = top + (room - h) / 2
        return ShareRect(left, y, right, y + h)
    }

    companion object {
        /**
         * Frame of a card of [w] x [h] pixels whose safe edges are [top] and [bottom] (canvas px). Without a safe
         * band the content keeps a margin; on a map the bottom gives room for the credit line.
         */
        fun of(
            w: Float,
            h: Float,
            top: Float,
            bottom: Float,
            basemap: Boolean,
        ): ShareFrame {
            val u = min(w, h) / CARD_BASE
            val z0 = top + if (top > 0f) 0f else MARGIN * u
            val z1 = bottom - (if (bottom < h) 0f else MARGIN * u) - (if (basemap) CREDIT_RESERVE * u else 0f)
            return ShareFrame(w, h, z0, z1, basemap)
        }
    }
}
