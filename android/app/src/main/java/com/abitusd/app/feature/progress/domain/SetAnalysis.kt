package com.abitusd.app.feature.progress.domain

/** Effort band of a set from its RPE or RIR (phase 6b, distribución de intensidad). */
enum class EffortBand { NEAR_FAILURE, MODERATE, EASY, UNKNOWN }

/** Best load lifted for one rep count (strength-rep curve). */
data class RepBest(
    val reps: Int,
    val loadKg: Double,
)

/**
 * Pure per-set analysis: near failure is RPE 9 or more, or RIR 1 or less; moderate is RPE 7
 * to 8.5, or RIR 2 to 3; easier is below that. RPE wins when both are logged.
 */
object SetAnalysis {
    private const val NEAR_RPE = 9.0
    private const val MODERATE_RPE = 7.0
    private const val NEAR_RIR = 1
    private const val MODERATE_RIR = 3
    const val MAX_CURVE_REPS = 12

    fun band(set: WorkSet): EffortBand {
        val rpe = set.rpe
        val rir = set.rir
        return when {
            rpe != null && rpe >= NEAR_RPE -> EffortBand.NEAR_FAILURE
            rpe != null && rpe >= MODERATE_RPE -> EffortBand.MODERATE
            rpe != null -> EffortBand.EASY
            rir != null && rir <= NEAR_RIR -> EffortBand.NEAR_FAILURE
            rir != null && rir <= MODERATE_RIR -> EffortBand.MODERATE
            rir != null -> EffortBand.EASY
            else -> EffortBand.UNKNOWN
        }
    }

    /** Count of sets per band, every band present so the screen can show zeros too. */
    fun distribution(sets: List<WorkSet>): Map<EffortBand, Int> =
        EffortBand.entries.associateWith { b -> sets.count { band(it) == b } }

    /** Heaviest load for each rep count from 1 to [MAX_CURVE_REPS], only where a set exists. */
    fun repCurve(sets: List<WorkSet>): List<RepBest> =
        sets
            .filter { (it.reps ?: 0) in 1..MAX_CURVE_REPS && (it.loadKg ?: 0.0) > 0.0 }
            .groupBy { it.reps!! }
            .map { (reps, list) -> RepBest(reps, list.maxOf { it.loadKg!! }) }
            .sortedBy { it.reps }
}
