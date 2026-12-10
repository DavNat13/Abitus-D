package com.abitusd.app.feature.cardio.ui.summary

/**
 * One figure of the card: its label, its value and its unit. The unit is kept apart so it can sit beside the
 * number on the same baseline; an empty unit means the value already carries its own text.
 */
data class ShareFigure(
    val label: String,
    val value: String,
    val unit: String = "",
) {
    /** Value and unit as one line: "5.00 km", "5:30/km", "21:29". */
    val text: String
        get() =
            when {
                unit.isEmpty() -> value
                unit.startsWith("/") -> value + unit
                else -> "$value $unit"
            }
}
