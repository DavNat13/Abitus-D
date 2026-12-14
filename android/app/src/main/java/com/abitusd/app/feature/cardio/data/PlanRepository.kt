package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.feature.cardio.domain.plan.DatedSession
import com.abitusd.app.feature.train.data.CalendarRepository
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** The running plan as calendar days; there is one active plan at a time. */
@Singleton
class PlanRepository
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val calendar: CalendarRepository,
    ) {
        val days get() = database.planningDao().cardioDays()

        /** Replaces whatever was pending; days already done stay as history. */
        suspend fun accept(sessions: List<DatedSession>) {
            cancel()
            val done =
                days
                    .first()
                    .filter { it.status != PLANNED }
                    .map { it.id }
                    .toSet()
            val rows =
                sessions.map {
                    ScheduledWorkoutEntity(
                        id = UUID.nameUUIDFromBytes("cardio|${it.key}|${it.date}".toByteArray()).toString(),
                        date = it.date.toString(),
                        cardioKey = it.key,
                        updatedAt = 0,
                    )
                }
            calendar.write(rows.filterNot { it.id in done })
        }

        suspend fun cancel() {
            val now = System.currentTimeMillis()
            calendar.write(days.first().filter { it.status == PLANNED }.map { it.copy(deletedAt = now) })
        }

        /** Finishing the activity of a session marks its day as done. */
        suspend fun complete(
            key: String,
            sessionId: String,
        ) {
            val day = days.first().firstOrNull { it.cardioKey == key && it.status == PLANNED } ?: return
            calendar.markDone(day.id, sessionId)
        }

        private companion object {
            const val PLANNED = "planned"
        }
    }
