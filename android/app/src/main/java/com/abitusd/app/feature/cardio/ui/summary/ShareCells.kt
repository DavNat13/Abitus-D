package com.abitusd.app.feature.cardio.ui.summary

import kotlin.math.max

/** A block of a stack: the figure, the size of its value and the base size of its label. */
internal class Stacked(
    val figure: ShareFigure,
    val size: Float,
    val labelBase: Float,
)

/** Base size of the labels under the figures (26; the hero figures take 30 or more). */
internal const val LABEL_BASE = 26f

private const val UNIT_RATIO = 0.42f
private const val UNIT_GAP = 14f
private const val LABEL_TRACK = 0.18f
private const val DIVIDER_INSET = 24f

/** Size of a unit next to a value: 0.42 of the value, never below 22 px. */
internal fun SceneBuilder.unitSize(size: Float): Float = max(frame.u * MIN_TEXT, UNIT_RATIO * size)

/** Width of a value with its unit, measured together. */
internal fun SceneBuilder.groupWidth(
    figure: ShareFigure,
    size: Float,
): Float {
    val value = width(figure.value, size, bold = true, numeric = true)
    return if (figure.unit.isEmpty()) value else value + frame.dx(UNIT_GAP) + width(figure.unit, unitSize(size))
}

/**
 * Value and unit on one baseline. [anchor] places the value by its centre or by one of its edges; the unit
 * hangs to the right of the value, so the number itself stays centred on [x] in centred layouts.
 */
internal fun SceneBuilder.valueGroup(
    figure: ShareFigure,
    size: Float,
    x: Float,
    baseline: Float,
    anchor: Anchor = Anchor.CENTER,
    plain: Boolean = false,
    unitTone: Tone = Tone.MUTED,
    tone: Tone = Tone.INK,
) {
    val left =
        when (anchor) {
            Anchor.LEFT -> x
            Anchor.CENTER -> x - groupWidth(figure, size) / 2
            Anchor.RIGHT -> x - groupWidth(figure, size)
        }
    val value = text(figure.value, left, baseline, size, Anchor.LEFT, tone, bold = true, numeric = true, plain = plain)
    if (figure.unit.isNotEmpty()) {
        text(
            figure.unit,
            value.right + frame.dx(UNIT_GAP),
            baseline,
            unitSize(size),
            Anchor.LEFT,
            unitTone,
            plain = plain,
        )
    }
}

/** Largest size, up to [maxBase] base px, at which the value and unit of every figure fit [maxWidth]. */
internal fun SceneBuilder.fitLevel(
    figures: List<ShareFigure>,
    maxBase: Float,
    maxWidth: Float,
): Float =
    largestFit(frame.size(maxBase), frame.u * MIN_TEXT) { s ->
        figures.all { groupWidth(it, s) <= maxWidth }
    }

/**
 * Figure block: the value centred on [cx] with its cap line at [top], the label under it. Returns the label
 * baseline, which is the bottom of the block.
 */
internal fun SceneBuilder.figureBlock(
    figure: ShareFigure,
    size: Float,
    labelBase: Float,
    cx: Float,
    top: Float,
    plain: Boolean = false,
): Float {
    val baseline = top + CAP_HEIGHT * size
    valueGroup(figure, size, cx, baseline, Anchor.CENTER, plain)
    val labelLine = baseline + frame.labelGap(size)
    text(
        figure.label.uppercase(),
        cx,
        labelLine,
        frame.size(labelBase),
        Anchor.CENTER,
        Tone.MUTED,
        tracking = LABEL_TRACK,
        plain = plain,
    )
    return labelLine
}

/** Stacks blocks one under another from [top]; [gap] runs from a label baseline to the next cap line. */
internal fun SceneBuilder.stack(
    items: List<Stacked>,
    gap: Float,
    top: Float,
    cx: Float,
    plain: Boolean = false,
) {
    var y = top
    items.forEach { y = figureBlock(it.figure, it.size, it.labelBase, cx, y, plain) + gap }
}

/** Height of a stack built with [stack]. */
internal fun SceneBuilder.stackHeight(
    items: List<Stacked>,
    gap: Float,
): Float = items.sumOf { frame.blockHeight(it.size).toDouble() }.toFloat() + gap * max(0, items.size - 1)

/**
 * A row of cells of [cellW] centred on the content, each with its figure block [pad] below [top]; dividers
 * run between the cells, inset from the top and bottom of the row.
 */
internal fun SceneBuilder.figureRow(
    figures: List<ShareFigure>,
    size: Float,
    pad: Float,
    cellW: Float,
    top: Float,
) {
    val left = frame.cx - figures.size * cellW / 2
    figures.forEachIndexed { i, figure ->
        figureBlock(figure, size, LABEL_BASE, left + (i + 0.5f) * cellW, top + frame.dy(pad))
    }
    val bottom = top + frame.rowHeight(size, pad)
    for (i in 1 until figures.size) {
        vRule(
            left + i * cellW,
            top + frame.dy(DIVIDER_INSET),
            bottom - frame.dy(DIVIDER_INSET),
            frame.dx(RULE_PX),
            Tone.RULE,
        )
    }
}
