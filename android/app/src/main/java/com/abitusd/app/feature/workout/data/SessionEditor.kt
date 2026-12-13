package com.abitusd.app.feature.workout.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.workout.domain.SessionFactory
import com.abitusd.app.feature.workout.domain.WarmupOutcome
import com.abitusd.app.feature.workout.domain.WarmupPlan
import javax.inject.Inject
import javax.inject.Singleton

/** Edits of the sets inside an active session. Each write is one fast Room upsert. */
@Singleton
class SessionEditor
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val syncScheduler: SyncScheduler,
    ) {
        private val dao get() = database.sessionDao()
        private val factory = SessionFactory()

        /** Writes one set as it is (confirm, edit, undo); the caller decides completedAt. */
        suspend fun saveSet(set: SetEntity) {
            dao.upsertSets(listOf(set.copy(updatedAt = System.currentTimeMillis(), dirty = true)))
            syncScheduler.requestSync()
        }

        /** Adds a pending set copying the values of the last set of that exercise. */
        suspend fun addSet(
            sessionExerciseId: String,
            last: SetEntity?,
        ) {
            val exercise = dao.sessionExercise(sessionExerciseId) ?: return
            val base = factory.plannedSet(exercise, (last?.setIndex ?: -1) + 1, System.currentTimeMillis())
            val copy =
                last?.let {
                    base.copy(
                        reps = it.reps,
                        loadKg = it.loadKg,
                        addedLoadKg = it.addedLoadKg,
                        durationS = it.durationS,
                        distanceM = it.distanceM,
                        tempo = it.tempo,
                        heightM = it.heightM,
                        calories = it.calories,
                        speedMps = it.speedMps,
                        paceSPerKm = it.paceSPerKm,
                        inclinePct = it.inclinePct,
                        side = it.side,
                        rpe = it.rpe,
                        rir = it.rir,
                        restS = it.restS,
                    )
                }
            saveSet(copy ?: base)
        }

        suspend fun removeSet(set: SetEntity) = saveSet(set.copy(deletedAt = System.currentTimeMillis()))

        /** Notes and discomfort zone of one exercise of the session. */
        suspend fun annotate(
            sessionExerciseId: String,
            notes: String,
            discomfort: String,
        ) {
            val row = dao.sessionExercise(sessionExerciseId) ?: return
            val now = System.currentTimeMillis()
            dao.upsertSessionExercises(
                listOf(row.copy(notes = notes, discomfort = discomfort, updatedAt = now, dirty = true)),
            )
            syncScheduler.requestSync()
        }

        /**
         * Adds warm-up sets at 50 and 70 percent of the first work load before the work sets
         * (10f: approach sets). Returns what happened so the screen can say it (19e, F).
         */
        suspend fun addWarmups(sessionExerciseId: String): WarmupOutcome {
            val exercise = dao.sessionExercise(sessionExerciseId)
            val sets =
                exercise?.let { e -> dao.setsOfSessionOnce(e.sessionId).filter { it.sessionExerciseId == e.id } }
            val outcome = sets?.let(WarmupPlan::outcome) ?: WarmupOutcome.NeedsLoad
            if (exercise == null || sets == null || outcome !is WarmupOutcome.Add) return outcome
            val now = System.currentTimeMillis()
            val warmups =
                outcome.plan.mapIndexed { i, (load, reps) ->
                    factory.plannedSet(exercise, i, now).copy(
                        setType = SetType.WARMUP,
                        loadKg = load.takeUnless { outcome.added },
                        addedLoadKg = load.takeIf { outcome.added },
                        reps = reps,
                        restS = WARMUP_REST,
                    )
                }
            val shifted = sets.map { it.copy(setIndex = it.setIndex + warmups.size, updatedAt = now, dirty = true) }
            dao.upsertSets(warmups + shifted)
            syncScheduler.requestSync()
            return outcome
        }

        private companion object {
            const val WARMUP_REST = 60
        }
    }
