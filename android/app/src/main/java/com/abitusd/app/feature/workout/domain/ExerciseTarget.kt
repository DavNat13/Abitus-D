package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity

/**
 * What the routine asks of one exercise today, after the block progression (19e Tarea E).
 * For bodyweight exercises [loadKg] is added load (lastre) and [addedLoad] is true.
 */
data class ExerciseTarget(
    val loadKg: Double? = null,
    val addedLoad: Boolean = false,
    val repsLow: Int? = null,
    val repsHigh: Int? = null,
    val rpe: Double? = null,
    val rir: Int? = null,
    val durationS: Int? = null,
    val notes: String = "",
) {
    companion object {
        /** The target of a planned exercise, or null when the routine sets nothing to show. */
        fun of(
            planned: RoutineExerciseEntity,
            bodyweight: Boolean,
        ): ExerciseTarget? {
            val low = planned.targetRepsMin ?: planned.targetRepsMax
            val high = planned.targetRepsMax ?: planned.targetRepsMin
            val target =
                ExerciseTarget(
                    loadKg = planned.targetLoadKg?.takeIf { it > 0.0 },
                    addedLoad = bodyweight,
                    repsLow = low?.let { minOf(it, high ?: it) },
                    repsHigh = high?.let { maxOf(it, low ?: it) },
                    rpe = planned.targetRpe,
                    rir = planned.targetRir,
                    durationS = planned.targetDurationS?.takeIf { it > 0 },
                    notes = planned.notes.trim(),
                )
            val empty =
                target.loadKg == null && target.repsLow == null && target.rpe == null &&
                    target.rir == null && target.durationS == null && target.notes.isEmpty()
            return target.takeUnless { empty }
        }
    }
}

/**
 * Pairs each exercise of the session with its planned row: the n-th time an exercise appears in
 * the session (by position) takes its n-th appearance in the routine. Added or swapped exercises
 * that are not in the routine get nothing.
 */
object TargetMatcher {
    fun match(
        exercises: List<SessionExerciseEntity>,
        planned: List<RoutineExerciseEntity>,
    ): Map<String, RoutineExerciseEntity> {
        val byExercise = planned.sortedBy { it.position }.groupBy { it.exerciseId }
        val seen = mutableMapOf<String, Int>()
        return exercises
            .sortedBy { it.position }
            .mapNotNull { e ->
                val n = seen.getOrDefault(e.exerciseId, 0)
                seen[e.exerciseId] = n + 1
                byExercise[e.exerciseId]?.getOrNull(n)?.let { e.id to it }
            }.toMap()
    }
}
