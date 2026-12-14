package com.abitusd.app.feature.cardio.domain

import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.REST
import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.WORK

/** Running workout templates (11c): classic intervals and fartlek by feel. Plans are in domain/plan. */
object WorkoutTemplates {
    private const val MIN = 60
    private const val WARM_UP_S = 10 * MIN
    private const val COOL_DOWN_S = 5 * MIN

    private fun warm() = WorkoutStep(REST, durationS = WARM_UP_S)

    private fun cool() = WorkoutStep(REST, durationS = COOL_DOWN_S)

    private fun repeat(
        times: Int,
        vararg steps: WorkoutStep,
    ) = List(times) { steps.toList() }.flatten()

    val presets: List<CardioWorkout> =
        listOf(
            CardioWorkout(
                "6x400",
                listOf(warm()) + repeat(6, WorkoutStep(WORK, distanceM = 400.0), WorkoutStep(REST, durationS = 90)) +
                    cool(),
            ),
            CardioWorkout(
                "5x1000",
                listOf(warm()) +
                    repeat(5, WorkoutStep(WORK, distanceM = 1000.0), WorkoutStep(REST, durationS = 2 * MIN)) +
                    cool(),
            ),
            CardioWorkout(
                "8x1min",
                listOf(warm()) + repeat(8, WorkoutStep(WORK, durationS = MIN), WorkoutStep(REST, durationS = MIN)) +
                    cool(),
            ),
            CardioWorkout(
                "fartlek",
                listOf(warm()) + repeat(6, WorkoutStep(WORK, durationS = MIN), WorkoutStep(REST, durationS = 2 * MIN)) +
                    cool(),
            ),
        )
}
