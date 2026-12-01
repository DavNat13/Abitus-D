package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummary
import java.util.UUID

/** Catalog exercise behind each GPS activity (database/seeds/exercises/running.jsonl and others). */
object CardioExercises {
    val SLUGS =
        mapOf(
            CardioActivity.RUN to "easy_run",
            CardioActivity.WALK to "outdoor_walk",
            CardioActivity.HIKE to "hiking",
            CardioActivity.RIDE to "road_cycling",
            CardioActivity.ROW to "rowing_machine",
        )
}

/** Rows written when a GPS activity ends: the track summary and one completed set (m, s). */
object CardioRows {
    fun track(
        sessionExerciseId: String,
        summary: CardioSummary,
        now: Long,
    ) = CardioTrackEntity(
        id = UUID.randomUUID().toString(),
        sessionExerciseId = sessionExerciseId,
        source = "gps",
        distanceM = summary.totals.distanceM,
        durationS = summary.totals.durationS,
        movingDurationS = summary.totals.movingS,
        avgPaceSPerKm = summary.avgPaceSPerKm,
        elevationGainM = summary.totals.gainM,
        elevationLossM = summary.totals.lossM,
        polyline = summary.polyline,
        pointsCount = summary.pointsCount,
        splits = summary.splitsJson,
        bestEfforts = summary.bestEffortsJson,
        updatedAt = now,
        dirty = true,
    )

    fun set(
        exercise: SessionExerciseEntity,
        summary: CardioSummary,
        now: Long,
    ) = SetEntity(
        id = UUID.randomUUID().toString(),
        sessionExerciseId = exercise.id,
        exerciseId = exercise.exerciseId,
        performedAt = now,
        setIndex = 0,
        durationS = summary.totals.movingS,
        distanceM = summary.totals.distanceM,
        completedAt = now,
        updatedAt = now,
        dirty = true,
    )
}
