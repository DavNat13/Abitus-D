package com.abitusd.app.core.database.planning

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Upsert suspend fun upsertRoutineGroups(rows: List<RoutineGroupEntity>)

    @Query("SELECT * FROM routine_groups WHERE routineId = :id AND deletedAt IS NULL ORDER BY code")
    suspend fun routineGroups(id: String): List<RoutineGroupEntity>

    @Query("SELECT * FROM routine_groups WHERE id = :id")
    suspend fun routineGroup(id: String): RoutineGroupEntity?

    @Query("SELECT * FROM routine_groups WHERE dirty = 1")
    suspend fun dirtyRoutineGroups(): List<RoutineGroupEntity>

    @Query("UPDATE routine_groups SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun cleanRoutineGroup(
        id: String,
        at: Long,
    )

    @Query("DELETE FROM routine_groups WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeRoutineGroups(before: Long)

    @Upsert suspend fun upsertSessionGroups(rows: List<SessionGroupEntity>)

    @Query("SELECT * FROM session_groups WHERE sessionId = :id AND deletedAt IS NULL ORDER BY code")
    suspend fun sessionGroups(id: String): List<SessionGroupEntity>

    @Query("SELECT * FROM session_groups WHERE id = :id")
    suspend fun sessionGroup(id: String): SessionGroupEntity?

    @Query("SELECT * FROM session_groups WHERE dirty = 1")
    suspend fun dirtySessionGroups(): List<SessionGroupEntity>

    @Query("UPDATE session_groups SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun cleanSessionGroup(
        id: String,
        at: Long,
    )

    @Query("DELETE FROM session_groups WHERE deletedAt < :before AND dirty = 0")
    suspend fun purgeSessionGroups(before: Long)

    @Query("SELECT * FROM session_groups WHERE sessionId = :id AND deletedAt IS NULL ORDER BY code")
    fun observeSessionGroups(id: String): Flow<List<SessionGroupEntity>>
}
