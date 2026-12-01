package com.abitusd.app.feature.cardio.domain

import com.abitusd.app.feature.clock.domain.PhaseKind
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One step of a running workout, by time ([durationS]) or by GPS distance ([distanceM]). */
@Serializable
data class WorkoutStep(
    val kind: String,
    val durationS: Int? = null,
    val distanceM: Double? = null,
)

/** Intervals, fartlek or a plan session (11c); [key] names the template. */
@Serializable
data class CardioWorkout(
    val key: String,
    val steps: List<WorkoutStep>,
)

/** Current step and what is left of it, in s or m depending on the step. */
data class WorkoutStatus(
    val index: Int,
    val step: WorkoutStep,
    val remaining: Double,
    val done: Boolean,
)

/**
 * Follows a workout with the phase kinds of the clock (PhaseKind). Stateful: each step starts
 * where the previous one ended, so "400 m then 90 s" is exact. Fed with elapsed seconds and
 * distance after every fix; the recorder rebuilds it by replaying the stored fixes.
 */
class WorkoutTracker(
    private val workout: CardioWorkout,
) {
    private var index = 0
    private var startS = 0.0
    private var startM = 0.0

    fun update(
        elapsedS: Double,
        distanceM: Double,
    ): WorkoutStatus {
        while (index < workout.steps.size && left(workout.steps[index], elapsedS, distanceM) <= 0) {
            val step = workout.steps[index]
            startS = step.durationS?.let { startS + it } ?: elapsedS
            startM = step.distanceM?.let { startM + it } ?: distanceM
            index++
        }
        val done = index >= workout.steps.size
        val i = index.coerceAtMost(workout.steps.lastIndex)
        val step = workout.steps[i]
        return WorkoutStatus(i, step, if (done) 0.0 else left(step, elapsedS, distanceM), done)
    }

    private fun left(
        step: WorkoutStep,
        elapsedS: Double,
        distanceM: Double,
    ): Double = step.durationS?.let { startS + it - elapsedS } ?: (startM + (step.distanceM ?: 0.0) - distanceM)

    companion object {
        val WORK = PhaseKind.WORK
        val REST = PhaseKind.REST
        private val json = Json { ignoreUnknownKeys = true }

        fun encode(w: CardioWorkout): String = json.encodeToString(w)

        fun decode(text: String): CardioWorkout? =
            if (text.isBlank()) null else runCatching { json.decodeFromString<CardioWorkout>(text) }.getOrNull()
    }
}
