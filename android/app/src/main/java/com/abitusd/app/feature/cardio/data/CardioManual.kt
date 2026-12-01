package com.abitusd.app.feature.cardio.data

import androidx.room3.withWriteTransaction
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.domain.CardioActivity
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** A cardio activity logged by hand (phase 7). Distance in m, duration in s. */
data class ManualCardio(
    val activity: CardioActivity,
    val title: String,
    val durationS: Int,
    val distanceM: Double?,
    val effort: Double?,
    val result: String,
    val notes: String,
)

/**
 * Saves manual activities. Distance activities get the catalog exercise, a completed set and a
 * track with source manual; free activities and matches are a session with duration, effort,
 * result and notes only, because they are not catalog exercises.
 */
@Singleton
class CardioManualSaver
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val sync: SyncScheduler,
    ) {
        /** Returns the session id and whether it has a track; null when the catalog lacks the exercise. */
        suspend fun save(entry: ManualCardio): Pair<String, Boolean>? {
            val now = System.currentTimeMillis()
            val session =
                WorkoutSessionEntity(
                    id = UUID.randomUUID().toString(),
                    title = entry.title,
                    startedAt = now - entry.durationS * MS_PER_S,
                    endedAt = now,
                    notes = entry.notes,
                    sessionRpe = entry.effort,
                    result = entry.result,
                    updatedAt = now,
                    dirty = true,
                )
            val slug = CardioExercises.SLUGS[entry.activity]
            val distance = entry.distanceM
            val exerciseId = if (slug != null && distance != null) exerciseId(slug) else null
            val missing = slug != null && distance != null && exerciseId == null
            if (!missing) {
                database.withWriteTransaction {
                    database.sessionDao().upsertSessions(listOf(session))
                    if (exerciseId != null &&
                        distance != null
                    ) {
                        writeRows(session.id, exerciseId, distance, entry.durationS, now)
                    }
                }
                sync.requestSync()
            }
            return if (missing) null else session.id to (exerciseId != null)
        }

        private suspend fun exerciseId(slug: String) =
            database
                .libraryDao()
                .idsBySlug(listOf(slug))
                .firstOrNull()
                ?.id

        private suspend fun writeRows(
            sessionId: String,
            exerciseId: String,
            distanceM: Double,
            durationS: Int,
            now: Long,
        ) {
            val exercise =
                SessionExerciseEntity(
                    UUID.randomUUID().toString(),
                    sessionId,
                    exerciseId,
                    0,
                    updatedAt = now,
                    dirty = true,
                )
            database.sessionDao().upsertSessionExercises(listOf(exercise))
            database.sessionDao().upsertSets(listOf(CardioRows.set(exercise, durationS, distanceM, now)))
            database.cardioDao().upsertTracks(listOf(CardioRows.manualTrack(exercise.id, distanceM, durationS, now)))
        }

        private companion object {
            const val MS_PER_S = 1000L
        }
    }
