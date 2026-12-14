package com.abitusd.app.feature.workout.data

import android.content.Context
import androidx.core.content.edit
import com.abitusd.app.core.database.session.WorkoutHistoryDao
import com.abitusd.app.feature.workout.domain.ReturnPlan
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * How long ago the exercises of a routine were last trained, and which session took the lighter
 * loads. The choice stays on the device, like the rest log.
 */
@Singleton
class Comeback
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val history: WorkoutHistoryDao,
    ) {
        private val prefs = context.getSharedPreferences("abitusd_comeback", Context.MODE_PRIVATE)

        /** Days since the latest completed set of any of [exerciseIds]; null without history. */
        suspend fun days(
            exerciseIds: List<String>,
            today: LocalDate = LocalDate.now(),
        ): Long? {
            if (exerciseIds.isEmpty()) return null
            val last = history.completedSetsOf(exerciseIds, "").mapNotNull { it.completedAt }.maxOrNull()
            return last?.let {
                val day = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                ChronoUnit.DAYS.between(day, today)
            }
        }

        fun remember(
            sessionId: String,
            percent: Int,
        ) = prefs.edit {
            putString(SESSION, sessionId)
            putInt(PERCENT, percent)
        }

        /** Percent the session was started with, 0 for any other session. */
        fun percentOf(sessionId: String): Int =
            if (prefs.getString(SESSION, null) == sessionId) prefs.getInt(PERCENT, 0) else 0

        fun cutFor(days: Long?) = ReturnPlan.cut(days)

        private companion object {
            const val SESSION = "session"
            const val PERCENT = "percent"
        }
    }
