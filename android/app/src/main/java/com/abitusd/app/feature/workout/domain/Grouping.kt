package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.GroupKind

/** Rules of the superset and AMRAP groups. */
object Grouping {
    /** The first letter no group uses yet. */
    fun nextCode(used: Set<String>): String = ('A'..'Z').map { it.toString() }.firstOrNull { it !in used } ?: "Z"

    /** Gives the item at [index] the group [code] and places it after the last one of that group. */
    fun <T> join(
        items: List<T>,
        index: Int,
        code: String,
        codeOf: (T) -> String,
        with: (T, String) -> T,
    ): List<T> {
        val moved = with(items[index], code)
        val others = items.filterIndexed { i, _ -> i != index }
        val last = if (code.isEmpty()) -1 else others.indexOfLast { codeOf(it) == code }
        // Leaving a group from its middle would split it: the item goes after the group.
        val old = codeOf(items[index])
        val after = others.indexOfLast { old.isNotEmpty() && codeOf(it) == old }
        val at =
            when {
                last >= 0 -> last + 1
                code != old && after >= index -> after + 1
                else -> index
            }
        return others.toMutableList().apply { add(at, moved) }
    }

    /**
     * Rest after a set: inside an AMRAP none; in a superset only after its [lastMember], the
     * [groupRest] when it has one; otherwise the exercise's [own] rest.
     */
    fun restSeconds(
        kind: String?,
        lastMember: Boolean,
        groupRest: Int?,
        own: Int,
    ): Int =
        when {
            kind == null -> own
            kind == GroupKind.AMRAP || !lastMember -> 0
            else -> groupRest ?: own
        }
}
