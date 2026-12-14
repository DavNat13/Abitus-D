package com.abitusd.app.feature.cardio.ui

import android.content.Context
import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.StepRole
import com.abitusd.app.feature.cardio.domain.WorkoutOutline
import com.abitusd.app.feature.cardio.domain.WorkoutStep
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import com.abitusd.app.feature.cardio.ui.plan.PlanFormat
import java.util.Locale

/** Names and step texts of running workouts. Distances in m, times in s. */
object WorkoutLabels {
    private val PRESETS =
        mapOf(
            "6x400" to R.string.workout_6x400,
            "5x1000" to R.string.workout_5x1000,
            "8x1min" to R.string.workout_8x1min,
            "fartlek" to R.string.workout_fartlek,
        )
    private val PLAN = Regex("plan(\\d+)-w(\\d+)")

    fun name(
        context: Context,
        key: String,
    ): String {
        val m = PLAN.matchEntire(key)
        val session = PlanSpec.parse(key)
        return when {
            session != null -> {
                val (spec, week, index) = session
                val goal = PlanFormat.goal(context, spec.distance)
                context.getString(R.string.plan_session_name, goal, week + 1, index + 1)
            }

            PRESETS[key] != null -> {
                context.getString(PRESETS.getValue(key))
            }

            m != null -> {
                context.getString(
                    R.string.workout_plan_session,
                    m.groupValues[1].toInt(),
                    m.groupValues[2].toInt(),
                )
            }

            else -> {
                key
            }
        }
    }

    /** Keys of the workouts the app names itself: the presets and old plan weeks. */
    fun automaticKeys(): List<String> =
        PRESETS.keys.toList() +
            listOf(FIVE_K, TEN_K).flatMap { distance -> (1..OLD_WEEKS).map { "plan$distance-w$it" } }

    /** True for the name the app gives a plan session, in the language of [context]. */
    fun isPlanName(
        context: Context,
        title: String,
    ): Boolean =
        PlanSpec.DISTANCES.any { distance ->
            val goal = PlanFormat.goal(context, distance)
            val pattern = context.getString(R.string.plan_session_name, goal, FIRST_MARK, SECOND_MARK)
            val (start, rest) = pattern.split(FIRST_MARK.toString(), limit = 2)
            val (middle, end) = rest.split(SECOND_MARK.toString(), limit = 2)
            Regex(Regex.escape(start) + "\\d+" + Regex.escape(middle) + "\\d+" + Regex.escape(end)).matches(title)
        }

    private const val OLD_WEEKS = 8
    private const val KM_M = 1000.0
    private const val FIVE_K = 5
    private const val TEN_K = 10
    private const val FIRST_MARK = 991
    private const val SECOND_MARK = 992

    /** Session title for a workout JSON, or null when there is none. */
    fun title(
        context: Context,
        workout: String,
    ): String? = WorkoutTracker.decode(workout)?.let { name(context, it.key) }

    /** Spoken and shown text of step [index] of [total]: "Trabajo, 400 m" or "Calentamiento, 10:00". */
    fun step(
        context: Context,
        step: WorkoutStep,
        index: Int,
        total: Int,
    ): String {
        val kind =
            context.getString(
                when (WorkoutOutline.role(index, total, step.kind)) {
                    StepRole.WARM_UP -> R.string.workout_warm_up
                    StepRole.WORK -> R.string.workout_work
                    StepRole.RECOVERY -> R.string.workout_easy
                    StepRole.COOL_DOWN -> R.string.workout_cool_down
                },
            )
        val meters = step.distanceM ?: 0.0
        val amount =
            step.durationS?.let { CardioFormat.duration(it.toLong()) }
                ?: if (meters >= KM_M) {
                    context.getString(R.string.plan_km_step, String.format(Locale.getDefault(), "%.1f", meters / KM_M))
                } else {
                    context.getString(R.string.cardio_meters, meters.toInt())
                }
        return context.getString(R.string.workout_step, kind, amount)
    }
}
