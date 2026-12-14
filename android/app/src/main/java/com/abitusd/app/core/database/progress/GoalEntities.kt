package com.abitusd.app.core.database.progress

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert
import com.abitusd.app.core.database.planning.SyncRow
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/** A dated goal on one exercise, in SI units: estimated 1RM in kg, reps or seconds. */
@Serializable
@Entity(tableName = "goals", indices = [Index("dueOn"), Index("dirty")])
data class GoalEntity(
    @PrimaryKey override val id: String,
    val exerciseId: String,
    val target: Double,
    val startValue: Double,
    val startedOn: String,
    val dueOn: String,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
) : SyncRow

@Dao
interface GoalDao {
    @Upsert suspend fun upsert(rows: List<GoalEntity>)

    @Query("SELECT * FROM goals WHERE deletedAt IS NULL ORDER BY dueOn")
    fun goals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun find(id: String): GoalEntity?

    @Query("SELECT * FROM goals WHERE dirty = 1")
    suspend fun dirty(): List<GoalEntity>

    @Query("UPDATE goals SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun clean(
        id: String,
        at: Long,
    )

    @Query("DELETE FROM goals")
    suspend fun clear()
}
