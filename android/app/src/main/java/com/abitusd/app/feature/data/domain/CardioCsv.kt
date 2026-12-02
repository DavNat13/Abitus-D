package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.cardio.CardioHistoryRow
import java.time.Instant

/** Activities as CSV: one line per activity, SI units, ISO-8601 UTC start. Pure. */
object CardioCsv {
    val HEADER =
        listOf(
            "session_id",
            "title",
            "started_at",
            "source",
            "distance_m",
            "duration_s",
            "moving_s",
            "avg_pace_s_per_km",
            "elevation_gain_m",
            "elevation_loss_m",
            "avg_hr",
            "max_hr",
            "steps",
        )

    fun write(rows: List<CardioHistoryRow>): String =
        buildString {
            append(Csv.line(HEADER)).append("\r\n")
            rows.sortedBy { it.startedAt }.forEach { r ->
                val t = r.track
                val values =
                    listOf(
                        r.sessionId,
                        r.title,
                        Instant.ofEpochMilli(r.startedAt).toString(),
                        t.source,
                        t.distanceM,
                        t.durationS,
                        t.movingDurationS,
                        t.avgPaceSPerKm,
                        t.elevationGainM,
                        t.elevationLossM,
                        t.avgHr,
                        t.maxHr,
                        t.steps,
                    )
                append(Csv.line(values.map { it?.toString().orEmpty() })).append("\r\n")
            }
        }
}
