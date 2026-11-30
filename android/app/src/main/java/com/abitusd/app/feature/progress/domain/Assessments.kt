package com.abitusd.app.feature.progress.domain

import java.time.LocalDate

/** One result of a periodic assessment and its change against the previous one. */
data class AssessmentDelta(
    val key: String,
    val value: Double,
    val previous: Double?,
) {
    val change: Double? get() = previous?.let { value - it }
}

/**
 * Periodic assessments (phase 6b): a battery every 4 to 8 weeks. Results are a flat map of
 * key to SI value (weight in kg, perimeters in m, estimated 1RM in kg, isometrics in s).
 */
object Assessments {
    const val MIN_WEEKS = 4L
    const val DEFAULT_WEEKS = 6L
    const val MAX_WEEKS = 8L

    /** Each result of [current] with the value of the same key in [previous], if any. */
    fun compare(
        current: Map<String, Double>,
        previous: Map<String, Double>?,
    ): List<AssessmentDelta> = current.map { (k, v) -> AssessmentDelta(k, v, previous?.get(k)) }

    /** Date of the next assessment: [DEFAULT_WEEKS] after the last one, or today when there is none. */
    fun nextDue(
        last: LocalDate?,
        today: LocalDate,
    ): LocalDate = last?.plusWeeks(DEFAULT_WEEKS) ?: today

    /** True when the last assessment is [MIN_WEEKS] old or more, so a new one makes sense. */
    fun isDue(
        last: LocalDate?,
        today: LocalDate,
    ): Boolean = last == null || !today.isBefore(last.plusWeeks(MIN_WEEKS))
}
