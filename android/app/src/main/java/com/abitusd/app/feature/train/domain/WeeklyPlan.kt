package com.abitusd.app.feature.train.domain

import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

/** The calendar rows a routine with fixed training days asks for (19j). */
object WeeklyPlan {
    private const val DAYS_AHEAD = 56L

    /** Older than any real write, so what another device already did with the day wins. */
    private const val GENERATED_AT = 1L

    fun has(
        mask: Int,
        day: DayOfWeek,
    ) = mask and (1 shl day.ordinal) != 0

    fun toggle(
        mask: Int,
        day: DayOfWeek,
    ) = mask xor (1 shl day.ordinal)

    /** The same routine and date give the same id on every device. */
    fun id(
        routineId: String,
        date: LocalDate,
    ) = UUID.nameUUIDFromBytes("$routineId|$date".toByteArray()).toString()

    /**
     * Rows to write. [existing] are all rows of the routine, deleted ones included; a deleted day
     * comes back only when its weekday was not in [previousMask].
     */
    fun changes(
        routineId: String,
        mask: Int,
        previousMask: Int,
        existing: List<ScheduledWorkoutEntity>,
        today: LocalDate,
        now: Long,
    ): List<ScheduledWorkoutEntity> {
        val byId = existing.associateBy { it.id }
        val added =
            (0 until DAYS_AHEAD)
                .map { today.plusDays(it) }
                .filter { has(mask, it.dayOfWeek) }
                .mapNotNull { date ->
                    val key = id(routineId, date)
                    val row = byId[key]
                    when {
                        row == null ->
                            ScheduledWorkoutEntity(
                                id = key,
                                date = date.toString(),
                                routineId = routineId,
                                updatedAt = GENERATED_AT,
                                dirty = true,
                            )
                        row.deletedAt != null && !has(previousMask, date.dayOfWeek) ->
                            row.copy(deletedAt = null, status = "planned", updatedAt = now, dirty = true)
                        else -> null
                    }
                }
        val removed =
            existing
                .filter { it.deletedAt == null && it.status == "planned" && it.rescheduledFrom == null }
                .filter {
                    val date = LocalDate.parse(it.date)
                    date >= today && it.id == id(routineId, date) && !has(mask, date.dayOfWeek)
                }.map { it.copy(deletedAt = now, updatedAt = now, dirty = true) }
        return added + removed
    }
}
