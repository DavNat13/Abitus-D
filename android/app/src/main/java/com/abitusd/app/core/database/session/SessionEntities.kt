package com.abitusd.app.core.database.session

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.abitusd.app.core.database.planning.SyncRow
import kotlinx.serialization.Serializable

/**
 * Workout logging rows (08b, 10f Fase 4). Entity and wire row at once, like the planning rows;
 * instants are epoch milliseconds here and ISO 8601 on the wire (PlanningCodec). Units: kg, m, s.
 */
@Serializable
@Entity(tableName = "workout_sessions", indices = [Index("startedAt"), Index("dirty")])
data class WorkoutSessionEntity(
    @PrimaryKey override val id: String,
    val routineId: String? = null,
    val scheduledWorkoutId: String? = null,
    val title: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val notes: String = "",
    val sessionRpe: Double? = null,
    val sleepQuality: Int? = null,
    val energy: Int? = null,
    val bodyweightKg: Double? = null,
    /** Short comma-separated tags (phase 6b). */
    @ColumnInfo(defaultValue = "") val tags: String = "",
    /** Conditions noted by hand and a match result (phase 7). */
    val temperatureC: Double? = null,
    val humidityPct: Int? = null,
    val altitudeM: Int? = null,
    @ColumnInfo(defaultValue = "") val result: String = "",
    /** Weather at the start (Open-Meteo): wind in m/s and WMO weather code. */
    val windMps: Double? = null,
    val weatherCode: Int? = null,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
    val serverSeq: Long = 0,
) : SyncRow

@Serializable
@Entity(tableName = "session_exercises", indices = [Index("sessionId"), Index("dirty")])
data class SessionExerciseEntity(
    @PrimaryKey override val id: String,
    val sessionId: String,
    val exerciseId: String,
    val position: Int,
    val groupId: String = "",
    val notes: String = "",
    val discomfort: String = "",
    @ColumnInfo(defaultValue = "") val measures: String = "",
    @ColumnInfo(defaultValue = "") val loadType: String = "",
    val loadCount: Int? = null,
    @ColumnInfo(defaultValue = "0") val perSide: Boolean = false,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
    val serverSeq: Long = 0,
) : SyncRow

@Serializable
@Entity(
    tableName = "sets",
    indices = [Index("sessionExerciseId"), Index(value = ["exerciseId", "performedAt"]), Index("dirty")],
)
data class SetEntity(
    @PrimaryKey override val id: String,
    val sessionExerciseId: String,
    val exerciseId: String,
    val performedAt: Long,
    val setIndex: Int,
    val setType: String = SetType.NORMAL,
    val side: String = "both",
    val reps: Int? = null,
    val loadKg: Double? = null,
    val addedLoadKg: Double? = null,
    val durationS: Int? = null,
    val distanceM: Double? = null,
    val rpe: Double? = null,
    val rir: Int? = null,
    val restS: Int? = null,
    val tempo: String = "",
    val heightM: Double? = null,
    val calories: Int? = null,
    val speedMps: Double? = null,
    val paceSPerKm: Int? = null,
    val inclinePct: Double? = null,
    val completedAt: Long? = null,
    val notes: String = "",
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
    val serverSeq: Long = 0,
) : SyncRow

/** Set types accepted by the server (013_sessions.sql). */
object SetType {
    const val NORMAL = "normal"
    const val WARMUP = "warmup"
    const val DROP = "drop"
    const val AMRAP = "amrap"
    const val FAILURE = "failure"
    const val REST_PAUSE = "rest_pause"
    const val CLUSTER = "cluster"

    /** Lowering only, often above the maximum: it counts as volume but never as a record. */
    const val NEGATIVE = "negative"
    const val ISOMETRIC = "isometric"
    val ALL = listOf(NORMAL, WARMUP, DROP, AMRAP, FAILURE, REST_PAUSE, CLUSTER, NEGATIVE, ISOMETRIC)
}

/**
 * Local only: where the active session is, so it survives process death (09b).
 * The rest end is a wall-clock instant; the timer service converts it to its monotonic clock.
 */
@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val key: Int = 0,
    val sessionId: String,
    val exerciseIndex: Int = 0,
    val restEndsAt: Long? = null,
    val restTotalS: Int = 0,
)
