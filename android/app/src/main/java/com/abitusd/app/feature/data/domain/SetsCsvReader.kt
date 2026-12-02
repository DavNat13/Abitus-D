package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import java.time.Instant

/** Reads the sets CSV back into rows marked for sync; values out of range become empty. Pure. */
internal object SetsCsvReader {
    private val UUID = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    private const val MAX_TEXT = 500
    private const val MAX_SIDE = 10
    private const val MAX_REPS = 1000
    private const val MAX_KG = 1000.0
    private const val MAX_RPE = 10.0
    private val IDS = listOf("session_id", "session_exercise_id", "exercise_id", "set_id")

    fun read(
        text: String,
        now: Long,
    ): SetsImport? {
        val lines = Csv.parse(text)
        val header = lines.firstOrNull()?.takeIf { it.containsAll(SetsCsv.HEADER) } ?: return null
        val col = SetsCsv.HEADER.associateWith { header.indexOf(it) }
        val sessions = linkedMapOf<String, WorkoutSessionEntity>()
        val exercises = linkedMapOf<String, SessionExerciseEntity>()
        val sets = linkedMapOf<String, SetEntity>()
        var skipped = 0
        lines.drop(1).map { Line(it, col, now) }.forEach { line ->
            if (!line.valid()) {
                skipped++
            } else {
                sessions.getOrPut(line["session_id"]) { line.session() }
                exercises.getOrPut(line["session_exercise_id"]) { line.exercise() }
                sets[line["set_id"]] = line.set()
            }
        }
        return SetsImport(sessions.values.toList(), exercises.values.toList(), sets.values.toList(), skipped)
    }

    private class Line(
        val cells: List<String>,
        val col: Map<String, Int>,
        val now: Long,
    ) {
        operator fun get(name: String): String = cells.getOrNull(col.getValue(name)).orEmpty().trim()

        fun time(name: String): Long? = runCatching { Instant.parse(get(name)).toEpochMilli() }.getOrNull()

        private fun int(name: String): Int? = get(name).toIntOrNull()

        private fun num(name: String): Double? = get(name).toDoubleOrNull()

        fun valid(): Boolean = IDS.all { UUID.matches(get(it)) } && time("started_at") != null

        fun session() =
            WorkoutSessionEntity(
                id = get("session_id"),
                title = get("session_title").take(MAX_TEXT),
                startedAt = time("started_at") ?: 0,
                endedAt = time("ended_at"),
                updatedAt = now,
                dirty = true,
            )

        fun exercise() =
            SessionExerciseEntity(
                id = get("session_exercise_id"),
                sessionId = get("session_id"),
                exerciseId = get("exercise_id"),
                position = int("position") ?: 0,
                updatedAt = now,
                dirty = true,
            )

        fun set() =
            SetEntity(
                id = get("set_id"),
                sessionExerciseId = get("session_exercise_id"),
                exerciseId = get("exercise_id"),
                performedAt = time("performed_at") ?: time("started_at") ?: 0,
                setIndex = int("set_index") ?: 0,
                setType = get("set_type").takeIf { it in SetType.ALL } ?: SetType.NORMAL,
                side = get("side").ifEmpty { "both" }.take(MAX_SIDE),
                reps = int("reps")?.takeIf { it in 0..MAX_REPS },
                loadKg = num("load_kg")?.takeIf { it in 0.0..MAX_KG },
                addedLoadKg = num("added_load_kg")?.takeIf { it in -MAX_KG..MAX_KG },
                durationS = int("duration_s")?.takeIf { it >= 0 },
                distanceM = num("distance_m")?.takeIf { it >= 0 },
                rpe = num("rpe")?.takeIf { it in 0.0..MAX_RPE },
                rir = int("rir")?.takeIf { it in 0..MAX_REPS },
                restS = int("rest_s")?.takeIf { it >= 0 },
                completedAt = time("completed_at"),
                notes = get("notes").take(MAX_TEXT),
                updatedAt = now,
                dirty = true,
            )
    }
}
