package com.abitusd.app.feature.cardio.ui.summary

/** Horizontal placement of a text: its left edge, centre or right edge sits on the x of the text. */
internal enum class Anchor { LEFT, CENTER, RIGHT }

/** Colour role of an element: text tones are 100 or 70 percent; rules and tracks have their own opacities. */
internal enum class Tone { INK, MUTED, BRAND, BRAND_MUTED, ROUTE, ROUTE_SOFT, RULE, HAIRLINE, FAINT, WHITE }

/**
 * One element of a card, placed before it is painted. A text box runs from its cap line to its baseline
 * (rotated text runs upwards from [Text.y]); the painter draws what the layouts placed, nothing else.
 */
internal sealed interface Placed {
    val box: ShareRect

    data class Text(
        override val box: ShareRect,
        val value: String,
        val x: Float,
        val y: Float,
        val size: Float,
        val anchor: Anchor,
        val tone: Tone,
        val bold: Boolean,
        val tracking: Float,
        val numeric: Boolean,
        val plain: Boolean,
        val rotated: Boolean,
    ) : Placed

    data class Rule(
        override val box: ShareRect,
        val width: Float,
        val tone: Tone,
        val dashed: Boolean,
    ) : Placed

    data class Route(
        override val box: ShareRect,
        val faint: Boolean = false,
    ) : Placed

    data class Badge(
        override val box: ShareRect,
        val badge: ShareBadge,
        val tinted: Boolean,
        val routeTint: Boolean = false,
    ) : Placed

    data class Logo(
        override val box: ShareRect,
        val dark: Boolean,
        val fallback: String,
        val light: Boolean = false,
    ) : Placed

    data class Fill(
        override val box: ShareRect,
        val radius: Float,
    ) : Placed

    data class Bar(
        override val box: ShareRect,
        val radius: Float,
        val tone: Tone,
    ) : Placed

    data class Scrim(
        override val box: ShareRect,
    ) : Placed
}

