package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity

/** What the session asks before finishing: how many sets are pending and how many are done. */
data class FinishCheck(
    val done: Int,
    val pending: Int,
) {
    /** True when some sets are still pending; they are dropped when the session is saved. */
    val incomplete get() = pending > 0
}

/**
 * When the active session asks before acting (19e, task E2). Pure, so every rule is tested:
 * destructive or irreversible actions confirm, reversible ones show a notice with Undo.
 */
object SessionGuards {
    /** Default rest after a set without its own rest: the exercise default, else 90 s. */
    const val FALLBACK_REST_S = 90

    fun finishCheck(sets: List<SetEntity>): FinishCheck {
        val live = sets.filter { it.deletedAt == null }
        val done = live.count { it.completedAt != null }
        return FinishCheck(done = done, pending = live.size - done)
    }

    /** A session without any set done can be discarded when leaving it. */
    fun canOfferDiscard(sets: List<SetEntity>) = sets.none { it.deletedAt == null && it.completedAt != null }

    /** Removing a set asks only when it is done or holds values; otherwise it goes with Undo. */
    fun removeSetNeedsConfirm(set: SetEntity) =
        set.completedAt != null ||
            listOf(set.reps, set.loadKg, set.addedLoadKg, set.durationS, set.distanceM, set.rpe)
                .any { it != null && it.toDouble() > 0.0 } ||
            set.rir != null ||
            set.notes.isNotBlank()

    /** Swapping the exercise asks only when some sets are already done (they keep the old exercise). */
    fun swapNeedsConfirm(sets: List<SetEntity>) = sets.any { it.completedAt != null }

    /**
     * Rest started when a set is confirmed: the set's own rest (0 means none), else the exercise
     * default of the catalog, else [FALLBACK_REST_S]. A free session therefore always rests.
     */
    fun restSeconds(
        setRest: Int?,
        exerciseDefault: Int?,
    ): Int = setRest ?: exerciseDefault?.takeIf { it > 0 } ?: FALLBACK_REST_S

    /**
     * Index of the exercise on screen after moving the item at [from] to [to], so reordering
     * never changes the exercise the user is looking at.
     */
    fun followIndex(
        current: Int,
        from: Int,
        to: Int,
    ): Int =
        when {
            current == from -> to
            current in (from + 1)..to -> current - 1
            current in to until from -> current + 1
            else -> current
        }

    /**
     * A pending set after swapping its exercise: the load of the other kind (external vs added
     * load of a bodyweight exercise) is cleared, since it would mean something else.
     */
    fun swapped(
        set: SetEntity,
        exerciseId: String,
        bodyweight: Boolean,
        now: Long,
    ): SetEntity =
        set.copy(
            exerciseId = exerciseId,
            loadKg = set.loadKg.takeUnless { bodyweight },
            addedLoadKg = set.addedLoadKg.takeIf { bodyweight },
            updatedAt = now,
            dirty = true,
        )

    /** Index on screen after removing the exercise at [removed] from a list of [size] items. */
    fun indexAfterRemoval(
        current: Int,
        removed: Int,
        size: Int,
    ): Int {
        val next = if (current > removed) current - 1 else current
        return next.coerceIn(0, (size - 2).coerceAtLeast(0))
    }
}
