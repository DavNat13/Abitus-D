package com.abitusd.app.feature.progress.domain

import java.time.LocalDate

/** One scheduled workout: its date and whether a session completed it. */
data class PlannedDay(
    val date: LocalDate,
    val done: Boolean,
)

/** Planned against done in a range of days. */
data class Adherence(
    val planned: Int,
    val done: Int,
) {
    val percent: Int? get() = if (planned == 0) null else done * PERCENT / planned

    private companion object {
        const val PERCENT = 100
    }
}

object Compliance {
    /** Workouts planned in [from, to] (both included) and how many were done. Future days are left out. */
    fun between(
        days: List<PlannedDay>,
        from: LocalDate,
        to: LocalDate,
        today: LocalDate,
    ): Adherence {
        val end = if (to.isAfter(today)) today else to
        val inRange = days.filter { !it.date.isBefore(from) && !it.date.isAfter(end) }
        return Adherence(inRange.size, inRange.count { it.done })
    }
}
