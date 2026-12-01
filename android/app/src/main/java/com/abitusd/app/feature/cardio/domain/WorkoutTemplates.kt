package com.abitusd.app.feature.cardio.domain

import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.REST
import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.WORK

/**
 * Running workout templates (11c): classic intervals, fartlek by feel and progressive run-walk
 * plans for 5 and 10 km. The plans are generic progressions (run time grows, walk breaks shrink),
 * not a named method; PENDIENTE de revisión humana (03, regla 16) before calling them a program.
 */
object WorkoutTemplates {
    private const val MIN = 60
    private const val WARM_UP_S = 10 * MIN
    private const val COOL_DOWN_S = 5 * MIN
    const val PLAN_WEEKS = 8
    const val SESSIONS_PER_WEEK = 3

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

    /**
     * Session of a run-walk plan. 5 km: run 1 to 8 minutes with 2 then 1 minute walks, about 30
     * minutes. 10 km: from 10 to 45 minutes of continuous running in eight weeks.
     */
    fun plan(
        target: Int,
        week: Int,
    ): CardioWorkout {
        val w = week.coerceIn(1, PLAN_WEEKS)
        val steps =
            if (target == TEN_K) {
                listOf(warm(), WorkoutStep(WORK, durationS = (TEN_K_START + (w - 1) * TEN_K_STEP) * MIN), cool())
            } else {
                val run = w * MIN
                val walk = if (w <= HALF_PLAN) 2 * MIN else MIN
                val rounds = (FIVE_K_BLOCK_S / (run + walk)).coerceAtLeast(2)
                listOf(
                    warm(),
                ) + repeat(rounds, WorkoutStep(WORK, durationS = run), WorkoutStep(REST, durationS = walk)) +
                    cool()
            }
        return CardioWorkout("plan$target-w$w", steps)
    }

    const val FIVE_K = 5
    const val TEN_K = 10
    private const val HALF_PLAN = 4
    private const val FIVE_K_BLOCK_S = 20 * MIN
    private const val TEN_K_START = 10
    private const val TEN_K_STEP = 5
}
