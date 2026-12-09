package com.abitusd.app.feature.cardio.domain

import com.abitusd.app.core.i18n.WeekStart
import java.time.LocalDate
import java.util.Locale

/** Steps of one day; [steps] is null for days that have not come yet. */
data class StepDay(
    val date: LocalDate,
    val steps: Long?,
)

/** The steps of the week of the card, first day first, with today's figure and the weekly total. */
data class StepsWeek(
    val days: List<StepDay>,
    val today: Long,
    val total: Long,
)

/** Whether Health Connect can be used on this phone: absent, installable or ready. */
enum class HealthAccess {
    UNAVAILABLE,
    INSTALL,
    AVAILABLE,
    ;

    companion object {
        /** Maps `HealthConnectClient.getSdkStatus`: 3 available, 2 needs install or update, else absent. */
        fun of(sdkStatus: Int): HealthAccess =
            when (sdkStatus) {
                SDK_AVAILABLE -> AVAILABLE
                SDK_UPDATE_REQUIRED -> INSTALL
                else -> UNAVAILABLE
            }

        private const val SDK_AVAILABLE = 3
        private const val SDK_UPDATE_REQUIRED = 2
    }
}

/** What the steps card shows (19e, task D). */
sealed interface StepsState {
    data object Loading : StepsState

    data object Unavailable : StepsState

    data object InstallNeeded : StepsState

    data object NeedsPermission : StepsState

    data object NoData : StepsState

    data class Data(
        val week: StepsWeek,
    ) : StepsState
}

/** Daily steps grouped by the week of the card (Monday to Sunday by default, local time). */
object StepsLogic {
    /** The seven days of the week of [today]; days after [today] stay empty. Missing days count 0. */
    fun week(
        counts: Map<LocalDate, Long>,
        today: LocalDate,
    ): StepsWeek {
        val start = WeekStart.of(today)
        val days =
            (0L until DAYS_PER_WEEK).map { start.plusDays(it) }.map { date ->
                StepDay(date, if (date.isAfter(today)) null else counts[date]?.coerceAtLeast(0L) ?: 0L)
            }
        return StepsWeek(days, days.firstOrNull { it.date == today }?.steps ?: 0L, days.sumOf { it.steps ?: 0L })
    }

    /** First day of the week of [today], to start the read. */
    fun weekStart(today: LocalDate): LocalDate = WeekStart.of(today)

    /** The state to show: [counts] is null when nothing could be read. */
    fun state(
        access: HealthAccess,
        granted: Boolean,
        counts: Map<LocalDate, Long>?,
        today: LocalDate,
    ): StepsState =
        when {
            access == HealthAccess.UNAVAILABLE -> StepsState.Unavailable
            access == HealthAccess.INSTALL -> StepsState.InstallNeeded
            !granted -> StepsState.NeedsPermission
            counts == null -> StepsState.NoData
            else -> week(counts, today).let { if (it.total == 0L) StepsState.NoData else StepsState.Data(it) }
        }

    /** Whether every permission the steps need is among the [granted] ones. */
    fun hasAccess(
        granted: Set<String>,
        required: Set<String>,
    ): Boolean = required.isNotEmpty() && granted.containsAll(required)

    /** Short figure for a bar: 8 430 becomes "8,4k". */
    fun compact(
        steps: Long,
        locale: Locale,
    ): String = if (steps >= THOUSAND) String.format(locale, "%.1fk", steps / THOUSAND.toDouble()) else steps.toString()

    private const val DAYS_PER_WEEK = 7L
    private const val THOUSAND = 1000L
}
