package com.abitusd.app.feature.cardio.data

import android.content.Context
import androidx.room3.withWriteTransaction
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.domain.GradePace
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Opens and closes the session rows of a GPS activity; raw fixes are deleted after summarizing. */
@Singleton
class CardioSaver
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val sync: SyncScheduler,
        private val weatherLog: WeatherLog,
        private val prefs: CardioPrefs,
        private val plan: PlanRepository,
    ) {
        private val dao = database.cardioDao()
        private val sessions = database.sessionDao()

        /** Fails when the catalog on the device does not have the exercise yet. */
        suspend fun open(
            activity: CardioActivity,
            autoPause: Boolean,
            batterySaver: Boolean,
            test: String = "",
            workout: String = "",
            brickOf: String? = null,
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
            val previous = brickOf?.let { sessions.session(it) }
            val position = brickOf?.let { sessions.sessionExercisesOnce(it).size } ?: 0
            val session =
                previous?.copy(endedAt = null, updatedAt = now, dirty = true) ?: WorkoutSessionEntity(
                    id = UUID.randomUUID().toString(),
                    title =
                        WorkoutLabels.title(context, workout)
                            ?: context.getString(FieldTest.of(test)?.label ?: CardioLabels.name(activity)),
                    result = FieldTest.of(test)?.let { FieldTest.RESULT_PREFIX + it.key }.orEmpty(),
                    startedAt = now,
                    updatedAt = now,
                    dirty = true,
                )
            val exercise =
                SessionExerciseEntity(
                    UUID.randomUUID().toString(),
                    session.id,
                    exerciseId,
                    position,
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
                    test = test,
                    workout = workout,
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
                dao.points(active.sessionExerciseId).map { it.toGeo() }
            val summary = CardioSummaries.summarize(points, activity)
            val now = System.currentTimeMillis()
            val exercise = sessions.sessionExercise(active.sessionExerciseId) ?: return
            val track =
                CardioRows
                    .track(
                        active.sessionExerciseId,
                        summary,
                        now,
                    ).copy(
                        weather = weatherLog.takeSamples(active.sessionExerciseId),
                        shoeId = CardioRows.shoeFor(activity, prefs.settings.value.defaultShoe),
                    ).withSteps(active)
            val set = CardioRows.set(exercise, summary.totals.movingS, summary.totals.distanceM, now)
            database.withWriteTransaction {
                dao.upsertTracks(listOf(track))
                sessions.upsertSets(listOf(set))
                sessions.session(active.sessionId)?.let {
                    sessions.upsertSessions(listOf(it.copy(endedAt = now, updatedAt = now, dirty = true)))
                }
                dao.deletePoints(active.sessionExerciseId)
                dao.clearActive()
                dao.clearWeather()
            }
            WorkoutTracker.decode(active.workout)?.let { plan.complete(it.key, active.sessionId) }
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
                dao.clearWeather()
            }
            sync.requestSync()
        }
    }
