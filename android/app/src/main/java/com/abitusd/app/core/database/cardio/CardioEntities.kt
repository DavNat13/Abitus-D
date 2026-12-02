package com.abitusd.app.core.database.cardio

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.abitusd.app.core.database.planning.SyncRow
import kotlinx.serialization.Serializable

/**
 * Cardio summary of one session exercise (phase 7, 08b). Units: m, s. The route is simplified
 * and encoded as a polyline; splits and best efforts are small JSON arrays computed at the end.
 */
@Serializable
@Entity(tableName = "cardio_tracks", indices = [Index("sessionExerciseId"), Index("dirty")])
data class CardioTrackEntity(
    @PrimaryKey override val id: String,
    val sessionExerciseId: String,
    val source: String,
    val distanceM: Double,
    val durationS: Int,
    val movingDurationS: Int,
    val avgPaceSPerKm: Double? = null,
    val elevationGainM: Double? = null,
    val elevationLossM: Double? = null,
    val avgHr: Int? = null,
    val maxHr: Int? = null,
    val polyline: String = "",
    val pointsCount: Int = 0,
    val splits: String = "[]",
    val bestEfforts: String = "[]",
    /** Samples for the pace and elevation charts (migration 020). */
    @ColumnInfo(defaultValue = "[]") val profile: String = "[]",
    /** Weather samples during the activity (migration 021). */
    @ColumnInfo(defaultValue = "[]") val weather: String = "[]",
    /** Shoe used in the activity (migration 022). */
    val shoeId: String? = null,
    /** Steps and average cadence from the step counter (migration 023). */
    val steps: Int? = null,
    val avgCadenceSpm: Int? = null,
    /** Pool swimming (migration 024): lengths, pool length in m and equipment keys. */
    @ColumnInfo(defaultValue = "[]") val swimLaps: String = "[]",
    val poolLengthM: Double? = null,
    @ColumnInfo(defaultValue = "") val equipment: String = "",
    /** Seconds in each of the 5 heart rate zones (migration 025). */
    @ColumnInfo(defaultValue = "[]") val hrZones: String = "[]",
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
) : SyncRow

/**
 * Raw GPS fix while an activity runs. Local only: never synced, deleted once the track is
 * summarized. Time is epoch milliseconds from the fix.
 */
@Entity(tableName = "gps_points", indices = [Index(value = ["sessionExerciseId", "timeMs"])])
data class GpsPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionExerciseId: String,
    val timeMs: Long,
    val lat: Double,
    val lon: Double,
    val altitudeM: Double? = null,
    val accuracyM: Float,
    val paused: Boolean = false,
    @ColumnInfo(defaultValue = "0") val autoPaused: Boolean = false,
)

/**
 * The cardio activity in progress (single row), so it survives process death. Times are
 * epoch milliseconds; pausedMs accumulates manual and automatic pauses already closed.
 */
@Entity(tableName = "active_cardio")
data class ActiveCardioEntity(
    @PrimaryKey val slot: Int = 0,
    val sessionId: String,
    val sessionExerciseId: String,
    val activity: String,
    val startedAtMs: Long,
    val pausedMs: Long = 0,
    val pausedSinceMs: Long? = null,
    val autoPause: Boolean = true,
    val batterySaver: Boolean = false,
    /** Field test in progress: "", "cooper" (ends at 12 minutes) or "5k" (ends at 5 km). */
    @ColumnInfo(defaultValue = "") val test: String = "",
    /** Workout in progress as JSON (intervals, fartlek or plan session), or empty. */
    @ColumnInfo(defaultValue = "") val workout: String = "",
    /** Step counter value at the start and the latest one (counts since boot). */
    val stepBase: Int? = null,
    val stepLast: Int? = null,
)

/** Weather samples of the activity in progress (local only), moved to the track when it ends. */
@Entity(tableName = "active_weather")
data class ActiveWeatherEntity(
    @PrimaryKey val sessionExerciseId: String,
    val samples: String = "[]",
    val askedMs: Long? = null,
)

/** A track with the session it belongs to, for the history and the summary. */
data class CardioHistoryRow(
    @Embedded val track: CardioTrackEntity,
    val sessionId: String,
    val title: String,
    val startedAt: Long,
    val exerciseId: String = "",
)

/** Best efforts of one activity, for the running records. */
data class EffortRow(
    val sessionId: String,
    val startedAt: Long,
    val bestEfforts: String,
)
