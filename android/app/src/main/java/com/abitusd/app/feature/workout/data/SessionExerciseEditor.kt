package com.abitusd.app.feature.workout.data

import androidx.room3.withWriteTransaction
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.SessionFactory
import com.abitusd.app.feature.workout.domain.SessionGuards
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exercises of an active session: add, reorder, remove and swap. Positions are rewritten in
 * order and the exercise on screen is followed, so reordering never changes what the user sees.
 */
@Singleton
class SessionExerciseEditor
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val syncScheduler: SyncScheduler,
    ) {
        private val dao get() = database.sessionDao()
        private val factory = SessionFactory()

        suspend fun add(
            sessionId: String,
            exerciseId: String,
        ) {
            val now = System.currentTimeMillis()
            val position = dao.sessionExercisesOnce(sessionId).size
            val exercise =
                factory.exercise(sessionId, exerciseId, position, now).copy(measures = proposed(exerciseId))
            database.withWriteTransaction {
                dao.upsertSessionExercises(listOf(exercise))
                dao.upsertSets((0 until NEW_EXERCISE_SETS).map { factory.plannedSet(exercise, it, now) })
            }
            syncScheduler.requestSync()
        }

        /** Moves the exercise at [from] to [to] (drag or buttons) and keeps the visible one. */
        suspend fun move(
            sessionId: String,
            from: Int,
            to: Int,
        ) {
            val list = dao.sessionExercisesOnce(sessionId)
            if (from !in list.indices || to !in list.indices || from == to) return
            val moved = list.toMutableList().apply { add(to, removeAt(from)) }
            val now = System.currentTimeMillis()
            database.withWriteTransaction {
                val rows = moved.mapIndexed { i, e -> e.copy(position = i, updatedAt = now, dirty = true) }
                dao.upsertSessionExercises(rows)
                dao.active()?.let {
                    dao.setActive(it.copy(exerciseIndex = SessionGuards.followIndex(it.exerciseIndex, from, to)))
                }
            }
            syncScheduler.requestSync()
        }

        /** Removes one exercise and its sets (tombstones, synced); the rest close the gap. */
        suspend fun remove(
            sessionId: String,
            rowId: String,
        ) {
            val list = dao.sessionExercisesOnce(sessionId)
            val index = list.indexOfFirst { it.id == rowId }
            if (index < 0) return
            val now = System.currentTimeMillis()
            val sets = dao.setsOfSessionOnce(sessionId).filter { it.sessionExerciseId == rowId }
            val rest = list.filterIndexed { i, _ -> i != index }
            database.withWriteTransaction {
                dao.upsertSessionExercises(
                    listOf(list[index].copy(deletedAt = now, updatedAt = now, dirty = true)) +
                        rest.mapIndexed { i, e -> e.copy(position = i, updatedAt = now, dirty = true) },
                )
                dao.upsertSets(sets.map { it.copy(deletedAt = now, updatedAt = now, dirty = true) })
                dao.active()?.let {
                    val next = SessionGuards.indexAfterRemoval(it.exerciseIndex, index, list.size)
                    dao.setActive(it.copy(exerciseIndex = next))
                }
            }
            syncScheduler.requestSync()
        }

        /** Swaps the exercise for a related one; sets already done keep their original exercise. */
        suspend fun replace(
            sessionExerciseId: String,
            exerciseId: String,
        ) {
            val row = dao.sessionExercise(sessionExerciseId) ?: return
            val now = System.currentTimeMillis()
            val pending =
                dao.setsOfSessionOnce(row.sessionId).filter {
                    it.sessionExerciseId == sessionExerciseId && it.completedAt == null
                }
            val bodyweight = database.libraryDao().sessionFacts(listOf(exerciseId)).any { it.usesBodyweight }
            database.withWriteTransaction {
                val swapped =
                    row.copy(
                        exerciseId = exerciseId,
                        measures = proposed(exerciseId),
                        loadType = "",
                        loadCount = null,
                        updatedAt = now,
                        dirty = true,
                    )
                dao.upsertSessionExercises(listOf(swapped))
                dao.upsertSets(pending.map { SessionGuards.swapped(it, exerciseId, bodyweight, now) })
            }
            syncScheduler.requestSync()
        }

        /** The measures the catalog proposes for an exercise added or swapped in mid-session. */
        private suspend fun proposed(exerciseId: String): String {
            val metric =
                database
                    .libraryDao()
                    .sessionFacts(listOf(exerciseId))
                    .firstOrNull()
                    ?.metricType
            return Measures.encode(Measures.defaults(metric))
        }

        private companion object {
            const val NEW_EXERCISE_SETS = 3
        }
    }
