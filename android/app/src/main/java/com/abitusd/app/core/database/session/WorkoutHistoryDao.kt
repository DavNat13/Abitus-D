package com.abitusd.app.core.database.session

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** Completed sets of one session, for the history list. */
data class SessionSetCount(
    val sessionId: String,
    val sets: Int,
)

/** History reads: previous bests for records and per-session counts. */
@Dao
interface WorkoutHistoryDao {
    /** Completed sets of these exercises in every other session (for personal records). */
    @Query(
        """
        SELECT s.* FROM sets s JOIN session_exercises e ON e.id = s.sessionExerciseId
        WHERE s.exerciseId IN (:exerciseIds) AND e.sessionId != :sessionId
          AND s.deletedAt IS NULL AND s.completedAt IS NOT NULL
        """,
    )
    suspend fun completedSetsOf(
        exerciseIds: List<String>,
        sessionId: String,
    ): List<SetEntity>

    @Query(
        """
        SELECT e.sessionId AS sessionId, COUNT(s.id) AS sets FROM session_exercises e
        JOIN sets s ON s.sessionExerciseId = e.id
        WHERE s.deletedAt IS NULL AND s.completedAt IS NOT NULL AND e.deletedAt IS NULL
        GROUP BY e.sessionId
        """,
    )
    fun setCounts(): Flow<List<SessionSetCount>>

    /**
     * Finished sessions whose title, notes, tags, discomfort or exercise names contain [pattern]
     * (already wrapped in %; parameterized, never concatenated). Phase 6b search.
     */
    @Query(
        """
        SELECT DISTINCT w.id FROM workout_sessions w
        LEFT JOIN session_exercises e ON e.sessionId = w.id AND e.deletedAt IS NULL
        LEFT JOIN exercise_texts t ON t.exerciseId = e.exerciseId
        WHERE w.deletedAt IS NULL AND w.endedAt IS NOT NULL
          AND (w.title LIKE :pattern OR w.notes LIKE :pattern OR w.tags LIKE :pattern
            OR e.notes LIKE :pattern OR e.discomfort LIKE :pattern OR t.searchName LIKE :pattern)
        """,
    )
    suspend fun search(pattern: String): List<String>
}
