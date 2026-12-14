package com.abitusd.app.core.database.planning

import androidx.room3.Query

/** Keeps the calendar true to what was deleted or brought back elsewhere in the app. */
interface ScheduleCleanupQueries {
    /** Drops pending sessions of deleted routines, programs or weeks; finished ones stay as history. */
    @Query(
        "UPDATE scheduled_workouts SET deletedAt = :now, updatedAt = :now, dirty = 1 " +
            "WHERE deletedAt IS NULL AND status != 'done' AND (" +
            "programDayId IN (SELECT id FROM program_days WHERE deletedAt IS NOT NULL) OR " +
            "routineId IN (SELECT id FROM routines WHERE deletedAt IS NOT NULL))",
    )
    suspend fun dropOrphanedSchedule(now: Long): Int

    /** The finished workout went to the bin, so its day is pending again. The link is kept. */
    @Query(
        "UPDATE scheduled_workouts SET status = 'planned', updatedAt = :now, dirty = 1 " +
            "WHERE sessionId = :sessionId AND status = 'done' AND deletedAt IS NULL",
    )
    suspend fun reopenScheduled(
        sessionId: String,
        now: Long,
    )

    @Query(
        "UPDATE scheduled_workouts SET status = 'done', updatedAt = :now, dirty = 1 " +
            "WHERE sessionId = :sessionId AND status = 'planned' AND deletedAt IS NULL",
    )
    suspend fun closeScheduled(
        sessionId: String,
        now: Long,
    )
}
