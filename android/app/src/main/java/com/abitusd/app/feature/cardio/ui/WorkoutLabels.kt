package com.abitusd.app.feature.cardio.ui

import android.content.Context
import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.StepRole
import com.abitusd.app.feature.cardio.domain.WorkoutOutline
import com.abitusd.app.feature.cardio.domain.WorkoutStep
import com.abitusd.app.feature.cardio.domain.WorkoutTemplates
import com.abitusd.app.feature.cardio.domain.WorkoutTracker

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
        return when {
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

    /** Keys of the workouts the app names itself: the presets and the plan sessions of every target and week. */
    fun automaticKeys(): List<String> =
        PRESETS.keys.toList() +
            listOf(WorkoutTemplates.FIVE_K, WorkoutTemplates.TEN_K).flatMap { target ->
                (1..WorkoutTemplates.PLAN_WEEKS).map { "plan$target-w$it" }
            }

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
        val amount =
            step.durationS?.let { CardioFormat.duration(it.toLong()) }
                ?: context.getString(R.string.cardio_meters, (step.distanceM ?: 0.0).toInt())
        return context.getString(R.string.workout_step, kind, amount)
    }
}
