package com.abitusd.app.core.database.planning

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * Exercises done together (19h). Exercises point to the group with their groupId, which holds
 * the [code]; a letter without a group row is a plain superset.
 */
@Serializable
@Entity(tableName = "routine_groups", indices = [Index("routineId"), Index("dirty")])
data class RoutineGroupEntity(
    @PrimaryKey override val id: String,
    val routineId: String,
    val code: String,
    val kind: String = GroupKind.SUPERSET,
    val rounds: Int? = null,
    val timeCapS: Int? = null,
    val restS: Int? = null,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
    val serverSeq: Long = 0,
) : SyncRow

/** The copy a session keeps, with the rounds done so far. */
@Serializable
@Entity(tableName = "session_groups", indices = [Index("sessionId"), Index("dirty")])
data class SessionGroupEntity(
    @PrimaryKey override val id: String,
    val sessionId: String,
    val code: String,
    val kind: String = GroupKind.SUPERSET,
    val rounds: Int? = null,
    val timeCapS: Int? = null,
    val restS: Int? = null,
    @ColumnInfo(defaultValue = "0") val roundsDone: Int = 0,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
    val serverSeq: Long = 0,
) : SyncRow

object GroupKind {
    const val SUPERSET = "superset"
    const val AMRAP = "amrap"
}
