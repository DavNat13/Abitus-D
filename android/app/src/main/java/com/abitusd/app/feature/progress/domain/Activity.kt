package com.abitusd.app.feature.progress.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** When the athlete trains (phase 6b, mapa por hora y mejor día). */
data class TimePattern(
    val byWeekday: Map<DayOfWeek, Int>,
    val byBlock: Map<HourBlock, Int>,
    val bestDay: DayOfWeek?,
    val bestBlock: HourBlock?,
)

/** Hour blocks of the day: 5-12 morning, 12-17 afternoon, 17-22 evening, rest night. */
enum class HourBlock { MORNING, AFTERNOON, EVENING, NIGHT }

object Activity {
    private const val MORNING = 5
    private const val NOON = 12
    private const val AFTERNOON_END = 17
    private const val EVENING_END = 22

    fun block(hour: Int): HourBlock =
        when (hour) {
            in MORNING until NOON -> HourBlock.MORNING
            in NOON until AFTERNOON_END -> HourBlock.AFTERNOON
            in AFTERNOON_END until EVENING_END -> HourBlock.EVENING
            else -> HourBlock.NIGHT
        }

    /** Counts per weekday and hour block; the best is the most frequent (earliest on ties). */
    fun pattern(
        starts: List<Long>,
        zone: ZoneId,
    ): TimePattern {
        val times = starts.map { Instant.ofEpochMilli(it).atZone(zone) }
        val days = DayOfWeek.entries.associateWith { d -> times.count { it.dayOfWeek == d } }
        val blocks = HourBlock.entries.associateWith { b -> times.count { block(it.hour) == b } }
        return TimePattern(
            days,
            blocks,
            days.entries
                .filter { it.value > 0 }
                .maxByOrNull { it.value }
                ?.key,
            blocks.entries
                .filter { it.value > 0 }
                .maxByOrNull { it.value }
                ?.key,
        )
    }

    /** Sessions per day for the annual calendar (HeatGrid). */
    fun perDay(
        starts: List<Long>,
        zone: ZoneId,
    ): Map<LocalDate, Int> = starts.groupingBy { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }.eachCount()

    /** Tags as typed: trimmed, lower case, no empties, no duplicates. */
    fun tags(text: String): List<String> =
        text
            .split(',')
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()
}
