package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import kotlin.math.roundToInt

/**
 * One-tap edits of a set in the session cards (rule 11). Loads step by 2.5 kg and drop to
 * nothing at zero; for bodyweight exercises the load edited is the added load (lastre).
 * RPE moves in half points from 6 to 10 and RIR from 0 to 5; going below the scale clears it.
 */
object SetSteps {
    const val LOAD_STEP = 2.5
    const val SECONDS_STEP = 5
    const val DEFAULT_RPE = 8.0
    const val DEFAULT_RIR = 2
    private const val MAX_LOAD = 2000.0
    private const val MAX_REPS = 1000
    private const val MAX_SECONDS = 36_000
    private const val MIN_RPE = 6.0
    private const val MAX_RPE = 10.0
    private const val RPE_STEP = 0.5
    private const val MAX_RIR = 5

    fun reps(
        set: SetEntity,
        delta: Int,
    ) = set.copy(reps = ((set.reps ?: 0) + delta).coerceIn(0, MAX_REPS))

    fun seconds(
        set: SetEntity,
        delta: Int,
    ) = set.copy(durationS = ((set.durationS ?: 0) + delta).coerceIn(0, MAX_SECONDS))

    fun load(
        set: SetEntity,
        delta: Double,
        added: Boolean,
    ): SetEntity {
        val current = if (added) set.addedLoadKg else set.loadKg
        val next = ((current ?: 0.0) + delta).coerceAtMost(MAX_LOAD).takeIf { it > 0.0 }
        return if (added) set.copy(addedLoadKg = next) else set.copy(loadKg = next)
    }

    /** Next RPE: an empty RPE starts at [start]; below 6 it becomes empty again. */
    fun rpe(
        set: SetEntity,
        up: Boolean,
        start: Double,
    ): SetEntity {
        val current = set.rpe ?: return set.copy(rpe = start)
        val halves = (current / RPE_STEP).roundToInt() + if (up) 1 else -1
        val next = halves * RPE_STEP
        return set.copy(rpe = if (next < MIN_RPE) null else next.coerceAtMost(MAX_RPE))
    }

    /** Next RIR: an empty RIR starts at [start]; below 0 it becomes empty again. */
    fun rir(
        set: SetEntity,
        up: Boolean,
        start: Int,
    ): SetEntity {
        val current = set.rir ?: return set.copy(rir = start)
        val next = current + if (up) 1 else -1
        return set.copy(rir = if (next < 0) null else next.coerceAtMost(MAX_RIR))
    }
}
