package com.abitusd.app.feature.train.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.train.domain.WeeklyPlan
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps the calendar in step with the training days of each routine. */
@Singleton
class RoutineSchedule
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val syncScheduler: SyncScheduler,
    ) {
        /** After a routine changes; [previous] is how it was stored before. */
        suspend fun apply(
            previous: RoutineEntity?,
            routine: RoutineEntity,
        ) = write(routine.id, active(routine), previous?.let(::active) ?: 0)

        /** Adds the weeks that entered the window since the last time. */
        suspend fun refill() {
            // Also clears what older deletions, here or on another device, left in the calendar.
            val dropped = database.planningDao().dropOrphanedSchedule(System.currentTimeMillis())
            if (dropped > 0) syncScheduler.requestSync()
            database.planningDao().routines().first().forEach {
                if (active(it) != 0) write(it.id, active(it), active(it))
            }
        }

        private fun active(routine: RoutineEntity) =
            if (routine.archived || routine.deletedAt != null) 0 else routine.weekdays

        private suspend fun write(
            routineId: String,
            mask: Int,
            previousMask: Int,
        ) {
            val dao = database.planningDao()
            val rows =
                WeeklyPlan.changes(
                    routineId,
                    mask,
                    previousMask,
                    dao.scheduledOfRoutine(routineId),
                    LocalDate.now(),
                    System.currentTimeMillis(),
                )
            if (rows.isEmpty()) return
            dao.upsertScheduled(rows)
            syncScheduler.requestSync()
        }
    }
