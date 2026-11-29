package com.abitusd.app.feature.progress.domain

import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId

/** Training level by time spent training; [NONE] when there is no evidence at all. */
enum class TrainingLevel { NONE, BEGINNER, INTERMEDIATE, ADVANCED }

/**
 * Level and training age with the data behind them (phase 6): months since the first logged
 * session, the years the athlete reported, and sessions per week over the last weeks.
 */
data class TrainingAge(
    val level: TrainingLevel,
    val loggedMonths: Int?,
    val reportedYears: Int?,
    val firstSession: LocalDate?,
    val perWeek: Double,
)

/**
 * Common convention by training age, not strength standards: under 6 months beginner, 6 to 24
 * intermediate, over 24 advanced. The basis is the longer of logged and reported time.
 */
object TrainingAgeCalc {
    const val WINDOW_WEEKS = 8
    private const val INTERMEDIATE_MONTHS = 6
    private const val ADVANCED_MONTHS = 24
    private const val MONTHS_PER_YEAR = 12
    private const val DAY_MS = 86_400_000L
    private const val DAYS_PER_WEEK = 7

    fun of(
        sessionStarts: List<Long>,
        reportedYears: Int?,
        now: Long,
        zone: ZoneId,
    ): TrainingAge {
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val first = sessionStarts.minOrNull()?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
        val logged = first?.let { Period.between(it, today).toTotalMonths().toInt() }
        val windowStart = now - WINDOW_WEEKS * DAYS_PER_WEEK * DAY_MS
        val perWeek = sessionStarts.count { it in windowStart..now }.toDouble() / WINDOW_WEEKS
        val basis = listOfNotNull(logged, reportedYears?.times(MONTHS_PER_YEAR)).maxOrNull()
        val level =
            when {
                basis == null -> TrainingLevel.NONE
                basis < INTERMEDIATE_MONTHS -> TrainingLevel.BEGINNER
                basis <= ADVANCED_MONTHS -> TrainingLevel.INTERMEDIATE
                else -> TrainingLevel.ADVANCED
            }
        return TrainingAge(level, logged, reportedYears, first, perWeek)
    }
}
