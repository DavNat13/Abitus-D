package com.abitusd.app.core.database

import androidx.room3.Dao
import androidx.room3.Query

/**
 * Marks health rows to be pushed again once the data key exists, so rows uploaded in clear
 * before Phase 9 are replaced by sealed ones. One millisecond more wins the server's
 * last-write rule, where ties keep the stored row.
 */
@Dao
interface HealthResealDao {
    @Query("UPDATE body_measurements SET dirty = 1, updatedAt = updatedAt + 1 WHERE deletedAt IS NULL")
    suspend fun measurements()

    @Query("UPDATE cardio_tracks SET dirty = 1, updatedAt = updatedAt + 1 WHERE deletedAt IS NULL")
    suspend fun cardio()

    @Query("UPDATE athlete_profiles SET dirty = 1, updatedAt = updatedAt + 1 WHERE deletedAt IS NULL")
    suspend fun athlete()
}
