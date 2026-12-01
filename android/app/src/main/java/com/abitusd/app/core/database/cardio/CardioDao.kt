package com.abitusd.app.core.database.cardio

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
@Suppress("TooManyFunctions")
interface CardioDao {
    @Upsert suspend fun upsertTracks(rows: List<CardioTrackEntity>)

    @Query("SELECT * FROM cardio_tracks WHERE id = :id")
    suspend fun findTrack(id: String): CardioTrackEntity?

    @Query("SELECT * FROM cardio_tracks WHERE sessionExerciseId = :sessionExerciseId AND deletedAt IS NULL")
    fun trackFor(sessionExerciseId: String): Flow<CardioTrackEntity?>

    @Query("SELECT * FROM cardio_tracks WHERE dirty = 1")
    suspend fun dirtyTracks(): List<CardioTrackEntity>

    @Query("UPDATE cardio_tracks SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun cleanTrack(
        id: String,
        at: Long,
    )

    @Insert suspend fun insertPoint(point: GpsPointEntity)

    @Query("SELECT * FROM gps_points WHERE sessionExerciseId = :sessionExerciseId ORDER BY timeMs")
    suspend fun points(sessionExerciseId: String): List<GpsPointEntity>

    @Query("SELECT COUNT(*) FROM gps_points WHERE sessionExerciseId = :sessionExerciseId")
    suspend fun pointCount(sessionExerciseId: String): Int

    @Query("DELETE FROM gps_points WHERE sessionExerciseId = :sessionExerciseId")
    suspend fun deletePoints(sessionExerciseId: String)

    @Upsert suspend fun setActive(active: ActiveCardioEntity)

    @Query("SELECT * FROM active_cardio WHERE slot = 0")
    suspend fun active(): ActiveCardioEntity?

    @Query("SELECT * FROM active_cardio WHERE slot = 0")
    fun activeFlow(): Flow<ActiveCardioEntity?>

    @Query("DELETE FROM active_cardio")
    suspend fun clearActive()

    @Query(
        """SELECT t.*, s.id AS sessionId, s.title AS title, s.startedAt AS startedAt, e.exerciseId AS exerciseId
        FROM cardio_tracks t
        JOIN session_exercises e ON e.id = t.sessionExerciseId JOIN workout_sessions s ON s.id = e.sessionId
        WHERE t.deletedAt IS NULL AND s.deletedAt IS NULL ORDER BY s.startedAt DESC""",
    )
    fun history(): Flow<List<CardioHistoryRow>>

    @Query(
        """SELECT t.*, s.id AS sessionId, s.title AS title, s.startedAt AS startedAt, e.exerciseId AS exerciseId
        FROM cardio_tracks t
        JOIN session_exercises e ON e.id = t.sessionExerciseId JOIN workout_sessions s ON s.id = e.sessionId
        WHERE s.id = :sessionId AND t.deletedAt IS NULL ORDER BY e.position""",
    )
    fun bySession(sessionId: String): Flow<List<CardioHistoryRow>>

    @Upsert suspend fun setWeather(row: ActiveWeatherEntity)

    @Query("SELECT * FROM active_weather WHERE sessionExerciseId = :sessionExerciseId")
    suspend fun weather(sessionExerciseId: String): ActiveWeatherEntity?

    @Query("DELETE FROM active_weather")
    suspend fun clearWeather()

    @Query("SELECT * FROM cardio_tracks WHERE sessionExerciseId = :sessionExerciseId AND deletedAt IS NULL LIMIT 1")
    suspend fun trackOnce(sessionExerciseId: String): CardioTrackEntity?

    /** Best efforts of every activity done with one of [exerciseIds], newest first. */
    @Query(
        """SELECT s.id AS sessionId, s.startedAt AS startedAt, t.bestEfforts AS bestEfforts
        FROM cardio_tracks t JOIN session_exercises e ON e.id = t.sessionExerciseId JOIN workout_sessions s ON s.id = e.sessionId
        WHERE t.deletedAt IS NULL AND s.deletedAt IS NULL AND e.exerciseId IN (:exerciseIds)
        ORDER BY s.startedAt DESC""",
    )
    fun efforts(exerciseIds: List<String>): Flow<List<EffortRow>>

    @Query("DELETE FROM cardio_tracks")
    suspend fun clearTracks()

    @Query("DELETE FROM gps_points")
    suspend fun clearPoints()
}
