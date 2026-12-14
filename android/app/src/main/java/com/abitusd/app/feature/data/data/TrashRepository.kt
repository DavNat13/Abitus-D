package com.abitusd.app.feature.data.data

import com.abitusd.app.feature.train.data.RoutineSchedule
import androidx.room3.withWriteTransaction
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.session.TrashItem
import com.abitusd.app.core.sync.SyncScheduler
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 30-day trash for sessions and routines (Phase 9). Restoring marks the rows dirty with a newer
 * time, so the server brings them back too (an upsert clears its deleted_at).
 */
@Singleton
class TrashRepository
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val syncScheduler: SyncScheduler,
        private val schedule: RoutineSchedule,
    ) {
        private val dao get() = database.workoutHistoryDao()

        private fun since() = System.currentTimeMillis() - WINDOW_MS

        fun sessions(): Flow<List<TrashItem>> = dao.trashedSessions(since())

        fun routines(): Flow<List<TrashItem>> = dao.trashedRoutines(since())

        suspend fun trashSession(id: String) {
            val at = System.currentTimeMillis()
            database.withWriteTransaction {
                dao.trashSets(id, at)
                dao.trashSessionExercises(id, at)
                dao.trashSession(id, at)
                database.planningDao().reopenScheduled(id, at)
            }
            syncScheduler.requestSync()
        }

        suspend fun restoreSession(item: TrashItem) {
            val now = System.currentTimeMillis()
            database.withWriteTransaction {
                dao.restoreSets(item.id, item.deletedAt, now)
                dao.restoreSessionExercises(item.id, item.deletedAt, now)
                dao.restoreSession(item.id, now)
                database.planningDao().closeScheduled(item.id, now)
            }
            syncScheduler.requestSync()
        }

        suspend fun restoreRoutine(item: TrashItem) {
            val now = System.currentTimeMillis()
            database.withWriteTransaction {
                dao.restoreRoutineExercises(item.id, item.deletedAt, now)
                dao.restoreRoutine(item.id, now)
            }
            // Its training days come back to the calendar with it.
            database.planningDao().routine(item.id)?.let { schedule.apply(it.copy(deletedAt = now), it) }
            syncScheduler.requestSync()
        }

        /** Removes local tombstones past the window that were already sent. */
        suspend fun purge() {
            val before = since()
            database.withWriteTransaction {
                dao.purgeSets(before)
                dao.purgeSessionExercises(before)
                dao.purgeSessions(before)
                dao.purgeRoutineExercises(before)
                dao.purgeRoutines(before)
                database.groupDao().purgeRoutineGroups(before)
                database.groupDao().purgeSessionGroups(before)
            }
        }

        companion object {
            const val DAYS = 30L
            val WINDOW_MS = TimeUnit.DAYS.toMillis(DAYS)
        }
    }
