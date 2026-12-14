package com.abitusd.app.feature.cardio.ui.plan

import com.abitusd.app.core.database.athlete.AthleteProfileEntity
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.domain.plan.PlanCalendar
import com.abitusd.app.feature.cardio.domain.plan.PlanPaces
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

/** What the runner is choosing before seeing the plan. */
data class PlanAnswers(
    val distance: Int = 5,
    val improve: Boolean = false,
    /** Goal code of a recent mark, or null without one. */
    val mark: Int? = null,
    val markSeconds: Int = 0,
    val continuousMin: Int = 0,
    val weekdays: Set<DayOfWeek> = PlanCalendar.defaultDays(3),
    val target: LocalDate? = null,
) {
    val hasMark get() = mark != null && markSeconds >= MIN_MARK_S

    fun enoughDays() = weekdays.size >= PlanSpec.minDays(distance)

    fun pace(profile: AthleteProfileEntity): Int =
        mark?.takeIf { hasMark }?.let { PlanPaces.fiveKPace(PlanSpec.meters(it), markSeconds.toDouble()) }
            ?: PlanPaces.assumed(profile.level)

    fun spec(profile: AthleteProfileEntity) =
        PlanSpec(distance, improve, continuousMin, weekdays.size, gentle(profile), pace(profile))

    companion object {
        private const val GENTLE_AGE = 55
        private const val MIN_MARK_S = 150

        /** Distances a recent mark can be given in. */
        val MARKS = listOf(3, 5, 10, 21, 42)

        /** Steps offered for the minutes of continuous running. */
        val MINUTES = listOf(0, 1, 2, 3, 5, 8, 10, 12, 15, 20, 25, 30, 40, 50, 60, 75, 90, 120)

        fun complete(p: AthleteProfileEntity?): Boolean =
            p != null && p.birthYear != null && p.level != null && p.daysPerWeek != null &&
                p.sessionDurationS != null && p.healthLimited != null

        fun needsCare(p: AthleteProfileEntity) = p.healthLimited == true || p.injuries.isNotBlank()

        private fun gentle(p: AthleteProfileEntity) =
            p.level == "beginner" || LocalDate.now().year - (p.birthYear ?: 0) >= GENTLE_AGE

        /** Starting answers from the profile and the longest record offered as a mark. */
        fun from(
            profile: AthleteProfileEntity,
            records: List<RunRecord>,
        ): PlanAnswers {
            val best =
                records
                    .mapNotNull { r ->
                        MARKS.firstOrNull { PlanSpec.meters(it) == r.distanceM }?.let { it to r.seconds }
                    }.maxByOrNull { it.first }
            val minutes = best?.let { (_, s) -> MINUTES.last { it <= s / 60 } } ?: 0
            val count = (profile.daysPerWeek ?: 3).coerceIn(PlanSpec.DAYS)
            return PlanAnswers(
                mark = best?.first,
                markSeconds = best?.second?.roundToInt() ?: 0,
                continuousMin = minutes,
                weekdays = PlanCalendar.defaultDays(count),
            )
        }
    }
}
