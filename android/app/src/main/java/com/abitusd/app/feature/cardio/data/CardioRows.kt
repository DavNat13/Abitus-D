package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummary
import com.abitusd.app.feature.cardio.domain.GradePace
import com.abitusd.app.feature.cardio.domain.TrackMetrics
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
            CardioActivity.SWIM to "open_water_swim",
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
        profile = summary.profileJson,
        updatedAt = now,
        dirty = true,
    )

    fun manualTrack(
        sessionExerciseId: String,
        distanceM: Double,
        durationS: Int,
        now: Long,
    ) = CardioTrackEntity(
        id = UUID.randomUUID().toString(),
        sessionExerciseId = sessionExerciseId,
        source = "manual",
        distanceM = distanceM,
        durationS = durationS,
        movingDurationS = durationS,
        avgPaceSPerKm = TrackMetrics.paceSPerKm(distanceM, durationS.toDouble())?.coerceIn(MIN_PACE, MAX_PACE),
        updatedAt = now,
        dirty = true,
    )

    fun set(
        exercise: SessionExerciseEntity,
        durationS: Int,
        distanceM: Double,
        now: Long,
    ) = SetEntity(
        id = UUID.randomUUID().toString(),
        sessionExerciseId = exercise.id,
        exerciseId = exercise.exerciseId,
        performedAt = now,
        setIndex = 0,
        durationS = durationS,
        distanceM = distanceM,
        completedAt = now,
        updatedAt = now,
        dirty = true,
    )

    private const val MIN_PACE = 60.0
    private const val MAX_PACE = 36_000.0

    private val FOOT = setOf(CardioActivity.RUN, CardioActivity.WALK, CardioActivity.HIKE)

    /** Default shoe for foot activities; rides and rowing have none. */
    fun shoeFor(
        activity: CardioActivity,
        defaultShoe: String?,
    ) = defaultShoe.takeIf { activity in FOOT }
}

/** Steps and cadence from the step counter readings kept in the active row. */
fun CardioTrackEntity.withSteps(a: ActiveCardioEntity): CardioTrackEntity {
    val base = a.stepBase ?: return this
    val steps = (a.stepLast ?: base) - base
    return if (steps <= 0) this else copy(steps = steps, avgCadenceSpm = GradePace.cadence(steps, movingDurationS))
}
