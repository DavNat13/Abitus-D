package com.abitusd.app.core.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import com.abitusd.app.feature.settings.data.AppSettings
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

/**
 * Two daily alarms (19j): 8:00 says what is planned today, 15:00 repeats it only while it is
 * still pending. Inexact alarms, so no new permission; the app start arms them again.
 */
object DayReminders {
    private val HOURS = listOf(8, 15)

    fun next(
        hour: Int,
        now: LocalDateTime,
    ): LocalDateTime {
        val today = now.toLocalDate().atTime(LocalTime.of(hour, 0))
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    fun arm(context: Context) {
        val manager = context.getSystemService(AlarmManager::class.java)
        HOURS.forEach { hour ->
            val pending =
                PendingIntent.getBroadcast(
                    context,
                    hour,
                    Intent(context, DayReminderReceiver::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            val at = next(hour, LocalDateTime.now()).atZone(ZoneId.systemDefault()).toInstant()
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), pending)
        }
    }
}

@AndroidEntryPoint
class DayReminderReceiver : BroadcastReceiver() {
    @Inject lateinit var database: AbitusDatabase

    @Inject lateinit var settings: AppSettings

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        DayReminders.arm(context)
        if (!settings.values.value.dayReminder) return
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                pendingNames(context).takeIf { it.isNotEmpty() }?.let {
                    WorkoutReminders.show(context, it.joinToString(", "))
                }
            } finally {
                result.finish()
            }
        }
    }

    private suspend fun pendingNames(context: Context): List<String> {
        val today = LocalDate.now()
        val since = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val started = database.sessionDao().routinesStartedSince(since).toSet()
        val planning = database.planningDao()
        val rows =
            planning
                .scheduledBetweenOnce(today.toString(), today.toString())
                .filter { it.status == "planned" && (it.routineId == null || it.routineId !in started) }
        val routines =
            rows
                .mapNotNull { row -> row.routineId?.let { planning.routine(it) } }
                .filter { it.deletedAt == null }
                .map { it.name }
        val runs = rows.mapNotNull { row -> row.cardioKey?.let { WorkoutLabels.name(context, it) } }
        return (routines + runs).distinct()
    }
}
