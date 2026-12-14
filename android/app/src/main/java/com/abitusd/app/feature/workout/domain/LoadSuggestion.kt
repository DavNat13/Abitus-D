package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import kotlin.math.roundToInt

/** A load for the next pending set, with the facts that justify it. */
data class Suggestion(
    val setId: String,
    val kg: Double,
    /** Reps in reserve of the last set and of the plan; null when only missed reps count. */
    val reserve: Int?,
    val planned: Int?,
    val missedReps: Int = 0,
    val failed: Boolean = false,
    /** The last load was added weight (lastre), so the proposal is too. */
    val added: Boolean = false,
)

/**
 * Autoregulation by reps in reserve. Each point away from the target moves the load 4 percent,
 * and each missed rep counts as one point, as in the protocol of Helms et al. (2018,
 * doi 10.3389/fphys.2018.00247). The 10 percent cap is our own safety limit. It only proposes.
 */
object LoadSuggestion {
    private const val PER_POINT = 0.04
    private const val CAP = 0.10
    private const val STEP_KG = 2.5
    private const val RPE_TOP = 10

    fun next(
        sets: List<SetEntity>,
        target: ExerciseTarget?,
    ): Suggestion? {
        if (target == null) return null
        val work = sets.filter { it.setType == SetType.NORMAL && it.deletedAt == null }
        val last = work.filter { it.completedAt != null }.maxByOrNull { it.completedAt!! } ?: return null
        val pending =
            work.sortedBy { it.setIndex }.firstOrNull { it.completedAt == null && it.side == last.side }
                ?: return null
        val planned = target.rir ?: target.rpe?.let { reserveOf(it) }
        val reserve = last.rir ?: last.rpe?.let { reserveOf(it) }
        val missed = missed(last, target)
        val spare = if (planned != null && reserve != null) reserve - planned else 0
        val points = if (missed > 0) minOf(spare, 0) - missed else spare
        val used = load(last)
        if (points == 0 || used == null) return null
        val change = (points * PER_POINT).coerceIn(-CAP, CAP)
        val kg = (used * (1 + change) / STEP_KG).roundToInt() * STEP_KG
        // Rounding to plates must not turn a small change into none or into the opposite one.
        if (kg <= 0.0 || (kg - used) * points <= 0.0 || kg == load(pending)) return null
        return Suggestion(pending.id, kg, reserve.takeIf { planned != null }, planned, missed, last.failed, last.loadKg == null)
    }

    private fun missed(
        set: SetEntity,
        target: ExerciseTarget,
    ): Int {
        val low = target.repsLow ?: return if (set.failed) 1 else 0
        val reps = set.reps ?: return 0
        return (low - reps).coerceAtLeast(0)
    }

    private fun reserveOf(rpe: Double) = (RPE_TOP - rpe).roundToInt()

    /** Bar load or added load; assistance (negative) is left to the person. */
    private fun load(set: SetEntity) = (set.loadKg ?: set.addedLoadKg)?.takeIf { it > 0.0 }
}
