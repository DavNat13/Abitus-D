package com.abitusd.app.core.designsystem.component

/**
 * Arithmetic of drag to reorder in a column of items with different heights. Pure, so it is
 * tested without a device. Heights and [gap] are in pixels.
 */
object ReorderMath {
    /** Position and remaining offset of the dragged item after one drag step. */
    data class Step(
        val index: Int,
        val offset: Float,
    )

    /**
     * The dragged item at [index] has moved [offset] pixels from its slot. It swaps with a
     * neighbour once it passes half of that neighbour (plus the gap); the offset is then
     * measured from the new slot so the item stays under the finger.
     */
    fun step(
        index: Int,
        offset: Float,
        heights: List<Int>,
        gap: Float,
    ): Step {
        var i = index
        var rest = offset
        while (true) {
            val next = heights.getOrNull(i + 1)
            val previous = heights.getOrNull(i - 1)
            if (rest > 0 && next != null && rest > next / 2f + gap) {
                rest -= next + gap
                i++
            } else if (rest < 0 && previous != null && -rest > previous / 2f + gap) {
                rest += previous + gap
                i--
            } else {
                return Step(i, rest)
            }
        }
    }

    /** [list] with the item at [from] placed at [to]; unchanged when either is out of range. */
    fun <T> moved(
        list: List<T>,
        from: Int,
        to: Int,
    ): List<T> {
        if (from !in list.indices || to !in list.indices || from == to) return list
        return list.toMutableList().apply { add(to, removeAt(from)) }
    }
}
