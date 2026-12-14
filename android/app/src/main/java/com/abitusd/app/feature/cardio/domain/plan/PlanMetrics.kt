package com.abitusd.app.feature.cardio.domain.plan

import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.WORK

/** Approximate distance (m) and time (s) of a session or a week. */
data class PlanAmount(
    val distanceM: Double,
    val seconds: Double,
) {
    operator fun plus(other: PlanAmount) = PlanAmount(distanceM + other.distanceM, seconds + other.seconds)
}

object PlanMetrics {
    /** The pace the running steps of a session are meant to be run at. */
    fun pace(
        session: PlanSession,
        paces: PlanPaces,
    ): Int =
        when (session.type) {
            SessionType.RUN_WALK, SessionType.EASY -> paces.easy
            SessionType.LONG -> paces.long
            SessionType.TEMPO -> paces.tempo
            SessionType.INTERVALS -> paces.interval
            SessionType.RACE -> paces.race(session.steps.first { it.kind == WORK }.distanceM ?: 0.0)
        }

    fun of(
        session: PlanSession,
        paces: PlanPaces,
    ): PlanAmount {
        val run = pace(session, paces)
        return session.steps.fold(PlanAmount(0.0, 0.0)) { total, step ->
            val pace = if (step.kind == WORK) run else PlanPaces.WALK
            val meters = step.distanceM ?: (step.durationS!! * 1000.0 / pace)
            total + PlanAmount(meters, step.durationS?.toDouble() ?: (meters / 1000 * pace))
        }
    }

    fun week(
        sessions: List<PlanSession>,
        paces: PlanPaces,
    ) = sessions.map { of(it, paces) }.reduce(PlanAmount::plus)
}
