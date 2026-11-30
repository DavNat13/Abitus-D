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

/** Periodic assessment (phase 6b): test results as a small JSON object in SI units. */
@Serializable
@Entity(tableName = "assessments", indices = [Index("assessedOn"), Index("dirty")])
data class AssessmentEntity(
    @PrimaryKey override val id: String,
    val assessedOn: String,
    val results: String = "{}",
    val note: String = "",
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
) : SyncRow

/** Days the athlete pauses training (travel, illness); the tolerant streak skips them. */
@Serializable
@Entity(tableName = "training_pauses", indices = [Index("startsOn"), Index("dirty")])
data class TrainingPauseEntity(
    @PrimaryKey override val id: String,
    val startsOn: String,
    val endsOn: String,
    val reason: String = "",
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
) : SyncRow

@Dao
interface AssessmentDao {
    @Upsert suspend fun upsertAssessments(rows: List<AssessmentEntity>)

    @Query("SELECT * FROM assessments WHERE deletedAt IS NULL ORDER BY assessedOn DESC")
    fun assessments(): Flow<List<AssessmentEntity>>

    @Query("SELECT * FROM assessments WHERE id = :id")
    suspend fun findAssessment(id: String): AssessmentEntity?

    @Query("SELECT * FROM assessments WHERE dirty = 1")
    suspend fun dirtyAssessments(): List<AssessmentEntity>

    @Query("UPDATE assessments SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun cleanAssessment(
        id: String,
        at: Long,
    )

    @Upsert suspend fun upsertPauses(rows: List<TrainingPauseEntity>)

    @Query("SELECT * FROM training_pauses WHERE deletedAt IS NULL ORDER BY startsOn DESC")
    fun pauses(): Flow<List<TrainingPauseEntity>>

    @Query("SELECT * FROM training_pauses WHERE id = :id")
    suspend fun findPause(id: String): TrainingPauseEntity?

    @Query("SELECT * FROM training_pauses WHERE dirty = 1")
    suspend fun dirtyPauses(): List<TrainingPauseEntity>

    @Query("UPDATE training_pauses SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun cleanPause(
        id: String,
        at: Long,
    )

    @Query("DELETE FROM assessments")
    suspend fun clearAssessments()

    @Query("DELETE FROM training_pauses")
    suspend fun clearPauses()
}
