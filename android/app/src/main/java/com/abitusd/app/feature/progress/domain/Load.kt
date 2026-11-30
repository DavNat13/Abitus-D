package com.abitusd.app.feature.progress.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.sqrt

/** One finished session for internal load: start, end and session RPE (0-10). */
data class LoadSession(
    val startedAt: Long,
    val endedAt: Long?,
    val rpe: Double?,
)

/** Weekly internal load (Foster): sum of sRPE, monotony = daily mean / daily SD, strain = load x monotony. */
data class WeekLoad(
    val load: Int,
    val monotony: Double?,
    val strain: Int?,
    val rated: Int,
    val unrated: Int,
)

object Load {
    private const val DAYS = 7
    private const val MS_PER_MIN = 60_000L

    /** sRPE = session RPE x minutes; null when the RPE or the end is missing. */
    fun srpe(s: LoadSession): Int? {
        val minutes = s.endedAt?.let { (it - s.startedAt) / MS_PER_MIN } ?: 0
        return if (s.rpe == null || minutes <= 0) null else (s.rpe * minutes).toInt()
    }

    /** Load of the 7 days starting at [monday]; rest days count as zero for the monotony. */
    fun week(
        sessions: List<LoadSession>,
        monday: LocalDate,
        zone: ZoneId,
    ): WeekLoad {
        val inWeek =
            sessions.filter {
                val d = Instant.ofEpochMilli(it.startedAt).atZone(zone).toLocalDate()
                !d.isBefore(monday) && d.isBefore(monday.plusDays(DAYS.toLong()))
            }
        val daily = IntArray(DAYS)
        var rated = 0
        inWeek.forEach { s ->
            val v = srpe(s) ?: return@forEach
            rated++
            val d = Instant.ofEpochMilli(s.startedAt).atZone(zone).toLocalDate()
            daily[(d.toEpochDay() - monday.toEpochDay()).toInt()] += v
        }
        val load = daily.sum()
        val mean = load.toDouble() / DAYS
        val sd = sqrt(daily.sumOf { (it - mean) * (it - mean) } / DAYS)
        val monotony = if (load == 0 || sd == 0.0) null else mean / sd
        return WeekLoad(load, monotony, monotony?.let { (load * it).toInt() }, rated, inWeek.size - rated)
    }
}
