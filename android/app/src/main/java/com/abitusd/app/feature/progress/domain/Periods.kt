package com.abitusd.app.feature.progress.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Length of a summary period (phase 6b: weekly and monthly summaries). */
enum class PeriodUnit { WEEK, MONTH }

/** A period as local days, [start] inclusive and [end] exclusive. */
data class Period(
    val start: LocalDate,
    val end: LocalDate,
)

/** Calendar periods and the change between two figures, without Android types. */
object Periods {
    /** The period containing [today] moved [offset] periods back (0 = current). Weeks start Monday. */
    fun of(
        unit: PeriodUnit,
        today: LocalDate,
        offset: Int,
    ): Period =
        when (unit) {
            PeriodUnit.WEEK -> {
                val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(offset.toLong())
                Period(monday, monday.plusWeeks(1))
            }

            PeriodUnit.MONTH -> {
                val first = today.withDayOfMonth(1).minusMonths(offset.toLong())
                Period(first, first.plusMonths(1))
            }
        }

    /** Program blocks as day ranges from the program start, in block order. */
    fun blocks(
        programStart: LocalDate,
        blocks: List<BlockSpecRange>,
    ): List<Period> {
        var start = programStart
        return blocks.map { b -> Period(start, start.plusWeeks(b.weeks.toLong())).also { start = it.end } }
    }

    /** Percent change from [before] to [now]; null when there is no base to compare. */
    fun percent(
        before: Double,
        now: Double,
    ): Double? = if (before <= 0.0) null else (now - before) / before * PERCENT

    private const val PERCENT = 100.0
}

/** Only what [Periods.blocks] needs from a block: its length in weeks. */
data class BlockSpecRange(
    val weeks: Int,
)
