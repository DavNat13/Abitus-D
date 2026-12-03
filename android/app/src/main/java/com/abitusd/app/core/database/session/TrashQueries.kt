package com.abitusd.app.core.database.session

import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** A deleted session or routine as listed in the trash. */
data class TrashItem(
    val id: String,
    val title: String,
    val deletedAt: Long,
)

/**
 * Trash of Phase 9 (30 days). Deleting stamps one deletedAt on the parent and its children, so
 * restoring brings back exactly what that delete removed. Exposed through WorkoutHistoryDao.
 * One query per table and step is how Room works, hence the many functions.
 */
@Suppress("TooManyFunctions")
interface TrashQueries {
    @Query("SELECT id, title, deletedAt FROM workout_sessions WHERE deletedAt >= :since ORDER BY deletedAt DESC")
    fun trashedSessions(since: Long): Flow<List<TrashItem>>

    @Query("SELECT id, name AS title, deletedAt FROM routines WHERE deletedAt >= :since ORDER BY deletedAt DESC")
    fun trashedRoutines(since: Long): Flow<List<TrashItem>>

    @Query(
        """UPDATE sets SET deletedAt = :at, updatedAt = :at, dirty = 1 WHERE deletedAt IS NULL
        AND sessionExerciseId IN (SELECT id FROM session_exercises WHERE sessionId = :id)""",
    )
    suspend fun trashSets(
        id: String,
        at: Long,
    )

    @Query(
        """UPDATE session_exercises SET deletedAt = :at, updatedAt = :at, dirty = 1
        WHERE sessionId = :id AND deletedAt IS NULL""",
    )
    suspend fun trashSessionExercises(
        id: String,
        at: Long,
    )

    @Query("UPDATE workout_sessions SET deletedAt = :at, updatedAt = :at, dirty = 1 WHERE id = :id")
    suspend fun trashSession(
        id: String,
        at: Long,
    )

    @Query(
        """UPDATE sets SET deletedAt = NULL, updatedAt = :now, dirty = 1 WHERE deletedAt = :at
        AND sessionExerciseId IN (SELECT id FROM session_exercises WHERE sessionId = :id)""",
    )
    suspend fun restoreSets(
        id: String,
        at: Long,
        now: Long,
    )

    @Query(
        """UPDATE session_exercises SET deletedAt = NULL, updatedAt = :now, dirty = 1
        WHERE sessionId = :id AND deletedAt = :at""",
    )
    suspend fun restoreSessionExercises(
        id: String,
        at: Long,
        now: Long,
    )

    @Query("UPDATE workout_sessions SET deletedAt = NULL, updatedAt = :now, dirty = 1 WHERE id = :id")
    suspend fun restoreSession(
        id: String,
        now: Long,
    )

    @Query(
        """UPDATE routine_exercises SET deletedAt = NULL, updatedAt = :now, dirty = 1
        WHERE routineId = :id AND deletedAt = :at""",
    )
    suspend fun restoreRoutineExercises(
        id: String,
        at: Long,
        now: Long,
    )

    @Query("UPDATE routines SET deletedAt = NULL, updatedAt = :now, dirty = 1 WHERE id = :id")
    suspend fun restoreRoutine(
        id: String,
        now: Long,
    )

    /** Local tombstones older than the trash window, once the server already has them. */
    @Query("DELETE FROM sets WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeSets(before: Long)

    @Query("DELETE FROM session_exercises WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeSessionExercises(before: Long)

    @Query("DELETE FROM workout_sessions WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeSessions(before: Long)

    @Query("DELETE FROM routine_exercises WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeRoutineExercises(before: Long)

    @Query("DELETE FROM routines WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeRoutines(before: Long)
}
