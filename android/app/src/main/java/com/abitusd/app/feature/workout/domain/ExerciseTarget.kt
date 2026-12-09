package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import java.util.UUID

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
 * Pairs each exercise of the session with the planned row it was created from. The id of a session
 * exercise made from a routine is derived from the session and the planned row ([rowId]), so
 * reordering, removing or adding exercises never crosses targets. A row whose exercise was swapped
 * (or swapped differently by a travel plan) gets nothing: no target beats a wrong one.
 */
object TargetMatcher {
    /** Stable id of the session exercise made from [plannedId] in [sessionId] (a name-based UUID). */
    fun rowId(
        sessionId: String,
        plannedId: String,
    ): String = UUID.nameUUIDFromBytes("$sessionId:$plannedId".toByteArray()).toString()

    fun match(
        exercises: List<SessionExerciseEntity>,
        planned: List<RoutineExerciseEntity>,
    ): Map<String, RoutineExerciseEntity> {
        val sessionId = exercises.firstOrNull()?.sessionId ?: return emptyMap()
        val byRow = planned.associateBy { rowId(sessionId, it.id) }
        return exercises
            .mapNotNull { e -> byRow[e.id]?.takeIf { it.exerciseId == e.exerciseId }?.let { e.id to it } }
            .toMap()
    }
}
