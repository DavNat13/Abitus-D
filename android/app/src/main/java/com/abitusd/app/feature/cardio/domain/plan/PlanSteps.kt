package com.abitusd.app.feature.cardio.domain.plan

import com.abitusd.app.feature.cardio.domain.WorkoutStep
import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.REST
import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.WORK
import kotlin.math.roundToInt

enum class SessionType { RUN_WALK, EASY, LONG, INTERVALS, TEMPO, RACE }

/** One session of a plan: what it is for and its steps, warm up and cool down included. */
data class PlanSession(
    val type: SessionType,
    val steps: List<WorkoutStep>,
)

/** A run and walk block; one round means continuous running. */
internal data class Stage(
    val runS: Int,
    val walkS: Int,
    val rounds: Int,
)

/** Builders of the steps. Walking before and after follows the NHS Couch to 5K habit. */
internal object PlanSteps {
    private const val MIN = 60
    private const val HARD_WARM_S = 10 * MIN
    private const val JOG_S = 2 * MIN

    /** Metres rounded to half a kilometre, at least half. */
    private fun halfKm(km: Double) = (km * 2).roundToInt().coerceAtLeast(1) * 500.0

    private fun session(
        type: SessionType,
        main: List<WorkoutStep>,
        warmS: Int = RunningPlan.EASE_S,
    ) = PlanSession(
        type,
        listOf(WorkoutStep(REST, durationS = warmS)) + main + WorkoutStep(REST, durationS = RunningPlan.EASE_S),
    )

    private fun rounds(
        times: Int,
        work: WorkoutStep,
        restS: Int,
    ) = List(times) { listOf(work, WorkoutStep(REST, durationS = restS)) }.flatten().dropLast(1)

    fun runWalk(stage: Stage) =
        if (stage.rounds == 1) {
            session(SessionType.EASY, listOf(WorkoutStep(WORK, durationS = stage.runS)))
        } else {
            session(SessionType.RUN_WALK, rounds(stage.rounds, WorkoutStep(WORK, durationS = stage.runS), stage.walkS))
        }

    fun easy(km: Double) = session(SessionType.EASY, listOf(WorkoutStep(WORK, distanceM = halfKm(km))))

    fun long(km: Double) = session(SessionType.LONG, listOf(WorkoutStep(WORK, distanceM = halfKm(km))))

    fun intervals(
        times: Int,
        meters: Int,
    ) = session(
        SessionType.INTERVALS,
        rounds(times, WorkoutStep(WORK, distanceM = meters.toDouble()), JOG_S),
        HARD_WARM_S,
    )

    fun tempo(km: Double) = session(SessionType.TEMPO, listOf(WorkoutStep(WORK, distanceM = halfKm(km))), HARD_WARM_S)

    fun race(meters: Double) = session(SessionType.RACE, listOf(WorkoutStep(WORK, distanceM = meters)), HARD_WARM_S)
}
