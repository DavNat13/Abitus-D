package com.abitusd.app.core.database.session

import androidx.room3.Query

/** One result of the global search. */
data class SearchHit(
    val id: String,
    val title: String,
    val detail: String,
    val time: Long = 0,
    val isOwn: Boolean = false,
)

/**
 * Global search of Phase 9 over exercises, routines and finished sessions (titles, notes, tags
 * and exercise names). [raw] is a LIKE pattern of the typed text; [folded] the same text without
 * accents and in lower case, matched against the exercise search names. Exposed through
 * WorkoutHistoryDao.
 */
interface SearchQueries {
    @Query(
        """SELECT e.id AS id, COALESCE(t1.name, t2.name, '') AS title, '' AS detail, 0 AS time, e.isOwn AS isOwn FROM exercises e
        LEFT JOIN exercise_texts t1 ON t1.exerciseId = e.id AND t1.locale = :locale
        LEFT JOIN exercise_texts t2 ON t2.exerciseId = e.id AND t2.locale = 'en'
        WHERE e.deletedAt IS NULL AND (t1.searchName LIKE :folded OR t2.searchName LIKE :folded)
        ORDER BY e.isOwn DESC, title COLLATE NOCASE LIMIT 20""",
    )
    suspend fun searchExercises(
        locale: String,
        folded: String,
    ): List<SearchHit>

    @Query(
        """SELECT id, name AS title, notes AS detail, 0 AS time, 0 AS isOwn FROM routines
        WHERE deletedAt IS NULL AND (name LIKE :raw OR notes LIKE :raw) ORDER BY name COLLATE NOCASE LIMIT 20""",
    )
    suspend fun searchRoutines(raw: String): List<SearchHit>

    @Query(
        """SELECT DISTINCT w.id AS id, w.title AS title, w.notes AS detail, w.startedAt AS time, 0 AS isOwn FROM workout_sessions w
        LEFT JOIN session_exercises e ON e.sessionId = w.id AND e.deletedAt IS NULL
        LEFT JOIN exercise_texts t ON t.exerciseId = e.exerciseId
        WHERE w.deletedAt IS NULL AND w.endedAt IS NOT NULL
          AND (w.title LIKE :raw OR w.notes LIKE :raw OR w.tags LIKE :raw OR e.notes LIKE :raw
               OR t.searchName LIKE :folded)
        ORDER BY w.startedAt DESC LIMIT 30""",
    )
    suspend fun searchSessions(
        raw: String,
        folded: String,
    ): List<SearchHit>
}
