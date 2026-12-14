package com.abitusd.app.feature.cardio.ui.hub

import androidx.annotation.StringRes
import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.CardioWorkout
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import com.abitusd.app.feature.cardio.domain.plan.RunningPlan
import com.abitusd.app.feature.cardio.domain.plan.SessionType

/**
 * What a runner reads before starting: what the session is for, how hard it should feel and
 * how to get ready. Effort uses the 0 to 10 scale the app already records.
 */
data class WorkoutBrief(
    @param:StringRes val purpose: Int,
    @param:StringRes val effort: Int,
    val maximal: Boolean = false,
) {
    companion object {
        fun of(workout: CardioWorkout): WorkoutBrief =
            PlanSpec.parse(workout.key)?.let { plan(workout.key) } ?: when (workout.key) {
                "6x400" -> WorkoutBrief(R.string.brief_400_purpose, R.string.brief_400_effort)
                "5x1000" -> WorkoutBrief(R.string.brief_1000_purpose, R.string.brief_1000_effort)
                "8x1min" -> WorkoutBrief(R.string.brief_1min_purpose, R.string.brief_1min_effort)
                "fartlek" -> WorkoutBrief(R.string.brief_fartlek_purpose, R.string.brief_fartlek_effort)
                else -> WorkoutBrief(R.string.brief_plan_purpose, R.string.brief_plan_effort)
            }

        private fun plan(key: String): WorkoutBrief {
            val (spec, week, session) = requireNotNull(PlanSpec.parse(key))
            return when (RunningPlan.weeks(spec)[week][session].type) {
                SessionType.RUN_WALK -> WorkoutBrief(R.string.plan_runwalk_purpose, R.string.plan_runwalk_effort)
                SessionType.EASY -> WorkoutBrief(R.string.plan_easy_purpose, R.string.plan_easy_effort)
                SessionType.LONG -> WorkoutBrief(R.string.plan_long_purpose, R.string.plan_easy_effort)
                SessionType.INTERVALS -> WorkoutBrief(R.string.plan_intervals_purpose, R.string.plan_intervals_effort)
                SessionType.TEMPO -> WorkoutBrief(R.string.plan_tempo_purpose, R.string.plan_tempo_effort)
                SessionType.RACE -> WorkoutBrief(R.string.plan_race_purpose, R.string.plan_race_effort)
            }
        }

        fun of(test: FieldTest): WorkoutBrief =
            when (test) {
                FieldTest.COOPER -> {
                    WorkoutBrief(R.string.brief_cooper_purpose, R.string.brief_cooper_effort, maximal = true)
                }

                FieldTest.FIVE_K -> {
                    WorkoutBrief(R.string.brief_5k_purpose, R.string.brief_5k_effort, maximal = true)
                }
            }
    }
}
