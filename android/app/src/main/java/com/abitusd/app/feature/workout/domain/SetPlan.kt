package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** The objective of one planned set. Units: kg, s, m, m/s, s/km, percent. */
@Serializable
data class PlannedSet(
    val type: String = "normal",
    val repsMin: Int? = null,
    val repsMax: Int? = null,
    val loadKg: Double? = null,
    val durationS: Int? = null,
    val distanceM: Double? = null,
    val heightM: Double? = null,
    val calories: Int? = null,
    val speedMps: Double? = null,
    val paceSPerKm: Int? = null,
    val inclinePct: Double? = null,
    val tempo: String = "",
    val rpe: Double? = null,
    val rir: Int? = null,
    val restS: Int? = null,
)

/** Per-set objectives of a planned exercise, kept as JSON text in its routine row. */
object SetPlan {
    const val MAX_SETS = 50
    private const val DEFAULT_SETS = 3
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(PlannedSet.serializer())

    /** Empty when there is no plan or the text cannot be read. */
    fun decode(text: String): List<PlannedSet> =
        if (text.isBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString(serializer, text) }.getOrDefault(emptyList()).take(MAX_SETS)
        }

    fun encode(sets: List<PlannedSet>): String =
        if (sets.isEmpty()) "" else json.encodeToString(serializer, sets.take(MAX_SETS))

    /** The set that stands for the whole exercise: the first that is not a warm-up. */
    fun summary(sets: List<PlannedSet>): PlannedSet? = sets.firstOrNull { it.type != "warmup" } ?: sets.firstOrNull()

    /** The common targets of the row as one set. */
    fun fromTargets(row: RoutineExerciseEntity) =
        PlannedSet(
            repsMin = row.targetRepsMin,
            repsMax = row.targetRepsMax,
            loadKg = row.targetLoadKg,
            durationS = row.targetDurationS,
            distanceM = row.targetDistanceM,
            rpe = row.targetRpe,
            rir = row.targetRir,
            restS = row.restSeconds,
        )

    /**
     * The sets to perform today. Without a plan they copy the common targets. With one, a
     * progression or deload that changed the common targets of [row] is carried to every set:
     * loads are scaled, reps and time shifted, effort replaced.
     */
    fun expand(row: RoutineExerciseEntity): List<PlannedSet> {
        val plan = decode(row.setPlan)
        val base = summary(plan) ?: return List(row.targetSets ?: DEFAULT_SETS) { fromTargets(row) }
        return List(row.targetSets ?: plan.size) { adjust(plan.getOrElse(it) { plan.last() }, base, row) }
    }

    private fun adjust(
        set: PlannedSet,
        base: PlannedSet,
        row: RoutineExerciseEntity,
    ): PlannedSet {
        val reps = shift(row.targetRepsMax, base.repsMax)
        val seconds = shift(row.targetDurationS, base.durationS)
        val baseLoad = base.loadKg?.takeIf { it > 0.0 }
        val factor = if (baseLoad != null) (row.targetLoadKg ?: baseLoad) / baseLoad else 1.0
        return set.copy(
            repsMin = set.repsMin?.let { (it + reps).coerceAtLeast(0) },
            repsMax = set.repsMax?.let { (it + reps).coerceAtLeast(0) },
            durationS = set.durationS?.let { (it + seconds).coerceAtLeast(0) },
            loadKg = set.loadKg?.let { Math.round(it * factor * HUNDRED) / HUNDRED },
            rpe = if (row.targetRpe != base.rpe) row.targetRpe else set.rpe,
            rir = if (row.targetRir != base.rir) row.targetRir else set.rir,
        )
    }

    private fun shift(
        now: Int?,
        before: Int?,
    ) = if (now != null && before != null) now - before else 0

    private const val HUNDRED = 100.0
}
