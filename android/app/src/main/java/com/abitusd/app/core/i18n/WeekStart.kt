package com.abitusd.app.core.i18n

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

/**
 * First day of the week for weekly views and totals (Phase 9 settings). Global so pure domain
 * code can use it; programs keep their own day numbering, so changing it never moves data.
 */
object WeekStart {
    @Volatile var first: DayOfWeek = DayOfWeek.MONDAY

    fun of(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(first))

    /** The seven days in display order. */
    fun days(): List<DayOfWeek> = (0L until DAYS).map { first.plus(it) }

    /** Position of [day] in the displayed week, 0 to 6. */
    fun index(day: DayOfWeek): Int = (day.value - first.value + DAYS.toInt()) % DAYS.toInt()

    private const val DAYS = 7L
}

/** Remembers the first day of the week on this device and applies it to [WeekStart]. */
@Singleton
class WeekStartPreference
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences("abitusd_preferences", Context.MODE_PRIVATE)
        private val mutable =
            MutableStateFlow(
                DayOfWeek.entries.firstOrNull { it.name == prefs.getString(KEY, null) } ?: DayOfWeek.MONDAY,
            ).also { WeekStart.first = it.value }
        val day: StateFlow<DayOfWeek> = mutable.asStateFlow()

        fun set(value: DayOfWeek) {
            prefs.edit { putString(KEY, value.name) }
            WeekStart.first = value
            mutable.value = value
        }

        private companion object {
            const val KEY = "week_start"
        }
    }
