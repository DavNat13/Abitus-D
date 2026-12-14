package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity

/** A value far above anything done before, with the earlier best that shows it. */
sealed interface UnusualValue {
    data class Load(
        val kg: Double,
        val bestKg: Double,
    ) : UnusualValue

    data class Reps(
        val reps: Int,
        val best: Int,
    ) : UnusualValue
}

/**
 * Catches typing slips (100 kg instead of 10) before a set is confirmed. Without earlier sets
 * there is nothing to compare with, so nothing is asked.
 */
object UnusualSet {
    private const val LOAD_FACTOR = 1.5
    private const val LOAD_GAP_KG = 10.0
    private const val REPS_FACTOR = 2
    private const val REPS_GAP = 10

    fun check(
        set: SetEntity,
        earlier: List<SetEntity>,
    ): UnusualValue? {
        val done = earlier.filter { it.id != set.id && it.completedAt != null && it.deletedAt == null && !it.failed }
        val bestKg = done.mapNotNull { load(it) }.maxOrNull()
        val kg = load(set)
        if (kg != null && bestKg != null && kg >= bestKg * LOAD_FACTOR && kg - bestKg >= LOAD_GAP_KG) {
            return UnusualValue.Load(kg, bestKg)
        }
        val best = done.mapNotNull { it.reps }.filter { it > 0 }.maxOrNull()
        val reps = set.reps
        return if (reps != null && best != null && reps >= best * REPS_FACTOR && reps - best >= REPS_GAP) {
            UnusualValue.Reps(reps, best)
        } else {
            null
        }
    }

    private fun load(set: SetEntity) = (set.loadKg ?: set.addedLoadKg)?.takeIf { it > 0.0 }
}
