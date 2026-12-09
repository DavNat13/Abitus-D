package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType

/** Approach sets before the work sets: 50 percent for 8 reps and 70 percent for 5, in 2.5 kg steps. */
object WarmupPlan {
    private val STEPS = listOf(0.5 to 8, 0.7 to 5)
    private const val PLATE_STEP = 2.5

    fun sets(workKg: Double): List<Pair<Double, Int>> =
        STEPS
            .map { (fraction, reps) -> roundToStep(workKg * fraction) to reps }
            .filter { it.first > 0.0 && it.first < workKg }

    /** What pressing Warm-up does with these sets of one exercise; the screen says it out loud. */
    fun outcome(sets: List<SetEntity>): WarmupOutcome {
        val work = sets.firstOrNull { workKg(it) > 0.0 }
        val plan = work?.let { sets(workKg(it)) }.orEmpty()
        return when {
            sets.any { it.setType == SetType.WARMUP } -> WarmupOutcome.AlreadyThere
            work == null || plan.isEmpty() -> WarmupOutcome.NeedsLoad
            else -> WarmupOutcome.Add(plan, (work.loadKg ?: 0.0) <= 0.0)
        }
    }

    /** The load of a work set: the bar load, or the added load (lastre) of a bodyweight exercise. */
    private fun workKg(set: SetEntity) = set.loadKg?.takeIf { it > 0.0 } ?: set.addedLoadKg ?: 0.0

    private fun roundToStep(kg: Double): Double = Math.round(kg / PLATE_STEP) * PLATE_STEP
}

/** Result of asking for warm-up sets. */
sealed interface WarmupOutcome {
    /** [plan] holds load and reps per warm-up set; [added] means the load goes as lastre. */
    data class Add(
        val plan: List<Pair<Double, Int>>,
        val added: Boolean,
    ) : WarmupOutcome

    /** No work set has a load yet, so there is nothing to take percentages of. */
    data object NeedsLoad : WarmupOutcome

    /** The exercise already has warm-up sets; pressing again adds nothing. */
    data object AlreadyThere : WarmupOutcome
}
