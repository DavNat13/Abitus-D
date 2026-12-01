package com.abitusd.app.feature.cardio.data

import android.content.Context
import androidx.room3.withWriteTransaction
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.ui.CardioLabels
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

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

/** Opens and closes the session rows of a GPS activity; raw fixes are deleted after summarizing. */
@Singleton
class CardioSaver
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val sync: SyncScheduler,
    ) {
        private val dao = database.cardioDao()
        private val sessions = database.sessionDao()

        /** Fails when the catalog on the device does not have the exercise yet. */
        suspend fun open(
            activity: CardioActivity,
            autoPause: Boolean,
            batterySaver: Boolean,
        ): ActiveCardioEntity {
            val slug = CardioExercises.SLUGS.getValue(activity)
            val exerciseId =
                database
                    .libraryDao()
                    .idsBySlug(listOf(slug))
                    .firstOrNull()
                    ?.id
            checkNotNull(exerciseId) { "catalog without $slug" }
            val now = System.currentTimeMillis()
            val session =
                WorkoutSessionEntity(
                    id = UUID.randomUUID().toString(),
                    title = context.getString(CardioLabels.name(activity)),
                    startedAt = now,
                    updatedAt = now,
                    dirty = true,
                )
            val exercise =
                SessionExerciseEntity(
                    UUID.randomUUID().toString(),
                    session.id,
                    exerciseId,
                    0,
                    updatedAt = now,
                    dirty = true,
                )
            val active =
                ActiveCardioEntity(
                    0,
                    session.id,
                    exercise.id,
                    activity.key,
                    now,
                    autoPause = autoPause,
                    batterySaver = batterySaver,
                )
            database.withWriteTransaction {
                sessions.upsertSessions(listOf(session))
                sessions.upsertSessionExercises(listOf(exercise))
                dao.setActive(active)
            }
            return active
        }

        suspend fun finish(active: ActiveCardioEntity) {
            val activity = CardioActivity.of(active.activity)
            val points =
                dao.points(active.sessionExerciseId).map {
                    GeoPoint(it.timeMs, it.lat, it.lon, it.altitudeM, it.accuracyM, it.paused)
                }
            val summary = CardioSummaries.summarize(points, activity)
            val now = System.currentTimeMillis()
            val exercise = sessions.sessionExercise(active.sessionExerciseId) ?: return
            val track =
                CardioTrackEntity(
                    id = UUID.randomUUID().toString(),
                    sessionExerciseId = active.sessionExerciseId,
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
            val set =
                SetEntity(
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
            database.withWriteTransaction {
                dao.upsertTracks(listOf(track))
                sessions.upsertSets(listOf(set))
                sessions.session(active.sessionId)?.let {
                    sessions.upsertSessions(listOf(it.copy(endedAt = now, updatedAt = now, dirty = true)))
                }
                dao.deletePoints(active.sessionExerciseId)
                dao.clearActive()
            }
            sync.requestSync()
        }

        suspend fun discard(active: ActiveCardioEntity) {
            val now = System.currentTimeMillis()
            database.withWriteTransaction {
                sessions.session(active.sessionId)?.let {
                    sessions.upsertSessions(
                        listOf(it.copy(endedAt = now, deletedAt = now, updatedAt = now, dirty = true)),
                    )
                }
                sessions.sessionExercise(active.sessionExerciseId)?.let {
                    sessions.upsertSessionExercises(listOf(it.copy(deletedAt = now, updatedAt = now, dirty = true)))
                }
                dao.deletePoints(active.sessionExerciseId)
                dao.clearActive()
            }
            sync.requestSync()
        }
    }
