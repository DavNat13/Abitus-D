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
interface WorkoutHistoryDao :
    TrashQueries,
    SearchQueries {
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

    /** Every live set with its session and exercise, for the CSV export (Phase 9). */
    @Query(
        """
        SELECT w.id AS sessionId, w.title AS sessionTitle, w.startedAt AS startedAt, w.endedAt AS endedAt,
        e.id AS sessionExerciseId, e.exerciseId AS exerciseId, e.position AS position,
        COALESCE((SELECT t.name FROM exercise_texts t WHERE t.exerciseId = e.exerciseId AND t.locale = :locale),
            (SELECT t.name FROM exercise_texts t WHERE t.exerciseId = e.exerciseId AND t.locale = 'en'), '') AS exerciseName,
        s.id AS setId, s.setIndex AS setIndex, s.setType AS setType, s.side AS side, s.reps AS reps,
        s.loadKg AS loadKg, s.addedLoadKg AS addedLoadKg, s.durationS AS durationS, s.distanceM AS distanceM,
        s.rpe AS rpe, s.rir AS rir, s.restS AS restS, s.performedAt AS performedAt, s.completedAt AS completedAt,
        s.notes AS notes
        FROM sets s JOIN session_exercises e ON e.id = s.sessionExerciseId JOIN workout_sessions w ON w.id = e.sessionId
        WHERE s.deletedAt IS NULL AND e.deletedAt IS NULL AND w.deletedAt IS NULL
        ORDER BY w.startedAt, e.position, s.setIndex
        """,
    )
    suspend fun exportSets(locale: String): List<SetExportRow>
}
