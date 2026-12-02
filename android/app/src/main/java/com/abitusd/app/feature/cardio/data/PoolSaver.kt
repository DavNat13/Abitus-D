package com.abitusd.app.feature.cardio.data

import android.content.Context
import androidx.room3.withWriteTransaction
import com.abitusd.app.R
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.domain.PoolSwim
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Saves a pool swim as a session with the catalog exercise of the main stroke, one completed set
 * (m, s) and a track with source "pool", the lengths, pool length and equipment. Returns the
 * session id, or null when there are no lengths or the catalog lacks the stroke.
 */
@Singleton
class PoolSaver
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val sync: SyncScheduler,
    ) {
        suspend fun save(
            s: PoolState,
            now: Long = System.currentTimeMillis(),
        ): String? {
            val totals = PoolSwim.totals(s.laps, s.poolM)
            val exerciseId =
                if (s.laps.isEmpty()) {
                    null
                } else {
                    database
                        .libraryDao()
                        .idsBySlug(
                            listOf(PoolSwim.mainStroke(s.laps)),
                        ).firstOrNull()
                        ?.id
                }
            if (exerciseId == null) return null
            val session =
                WorkoutSessionEntity(
                    id = UUID.randomUUID().toString(),
                    title = context.getString(R.string.swim_pool),
                    startedAt = s.startedMs,
                    endedAt = now,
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
            val swimS = totals.swimS.toInt()
            val track =
                CardioTrackEntity(
                    id = UUID.randomUUID().toString(),
                    sessionExerciseId = exercise.id,
                    source = SOURCE,
                    distanceM = totals.distanceM,
                    durationS = ((now - s.startedMs) / MS_PER_S).toInt().coerceAtLeast(swimS),
                    movingDurationS = swimS,
                    swimLaps = PoolSwim.encode(s.laps),
                    poolLengthM = s.poolM,
                    equipment = s.equipment.joinToString(","),
                    updatedAt = now,
                    dirty = true,
                )
            database.withWriteTransaction {
                database.sessionDao().upsertSessions(listOf(session))
                database.sessionDao().upsertSessionExercises(listOf(exercise))
                database.sessionDao().upsertSets(listOf(CardioRows.set(exercise, swimS, totals.distanceM, now)))
                database.cardioDao().upsertTracks(listOf(track))
            }
            sync.requestSync()
            return session.id
        }

        companion object {
            const val SOURCE = "pool"
            private const val MS_PER_S = 1000L
        }
    }
