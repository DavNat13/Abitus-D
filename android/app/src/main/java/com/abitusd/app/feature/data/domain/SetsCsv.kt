package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetExportRow
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import java.time.Instant

/** Rows read from a sets CSV, grouped as the database stores them; ids make re-imports idempotent. */
data class SetsImport(
    val sessions: List<WorkoutSessionEntity>,
    val exercises: List<SessionExerciseEntity>,
    val sets: List<SetEntity>,
    val skipped: Int,
)

/** The sets CSV of Abitus-D: one line per set, SI units, ISO-8601 UTC times. Pure. */
object SetsCsv {
    val HEADER =
        listOf(
            "session_id",
            "session_title",
            "started_at",
            "ended_at",
            "session_exercise_id",
            "exercise_id",
            "position",
            "exercise_name",
            "set_id",
            "set_index",
            "set_type",
            "side",
            "reps",
            "load_kg",
            "added_load_kg",
            "duration_s",
            "distance_m",
            "rpe",
            "rir",
            "rest_s",
            "performed_at",
            "completed_at",
            "notes",
        )

    fun write(rows: List<SetExportRow>): String =
        buildString {
            append(Csv.line(HEADER)).append("\r\n")
            rows.forEach { r ->
                val values =
                    listOf(
                        r.sessionId,
                        r.sessionTitle,
                        iso(r.startedAt),
                        iso(r.endedAt),
                        r.sessionExerciseId,
                        r.exerciseId,
                        r.position,
                        r.exerciseName,
                        r.setId,
                        r.setIndex,
                        r.setType,
                        r.side,
                        r.reps,
                        r.loadKg,
                        r.addedLoadKg,
                        r.durationS,
                        r.distanceM,
                        r.rpe,
                        r.rir,
                        r.restS,
                        iso(r.performedAt),
                        iso(r.completedAt),
                        r.notes,
                    )
                append(Csv.line(values.map { it?.toString().orEmpty() })).append("\r\n")
            }
        }

    /** Null when the header is not ours; invalid lines are counted in [SetsImport.skipped]. */
    fun read(
        text: String,
        now: Long,
    ): SetsImport? = SetsCsvReader.read(text, now)

    private fun iso(ms: Long?): String = ms?.let { Instant.ofEpochMilli(it).toString() }.orEmpty()
}
