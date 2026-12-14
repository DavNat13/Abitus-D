package com.abitusd.app.feature.settings.data

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

data class AppSettingsValues(
    val keepScreenOn: Boolean = false,
    val quietHours: Boolean = false,
    val quietStart: Int = QuietHours.DEFAULT_START,
    val quietEnd: Int = QuietHours.DEFAULT_END,
    val dayReminder: Boolean = true,
)

/** Quiet hours for reminders; the window may cross midnight (22 to 7). Pure. */
object QuietHours {
    const val DEFAULT_START = 22
    const val DEFAULT_END = 7

    fun contains(
        start: Int,
        end: Int,
        hour: Int,
    ): Boolean =
        when {
            start == end -> false
            start < end -> hour in start until end
            else -> hour >= start || hour < end
        }

    /** Read without injection, for the reminder receiver. */
    fun isQuiet(
        context: Context,
        now: LocalTime = LocalTime.now(),
    ): Boolean {
        val prefs = context.getSharedPreferences(AppSettings.PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(AppSettings.QUIET, false)) return false
        return contains(
            prefs.getInt(AppSettings.QUIET_START, DEFAULT_START),
            prefs.getInt(AppSettings.QUIET_END, DEFAULT_END),
            now.hour,
        )
    }
}

/** Device settings of Phase 9 that have no other home: screen during a session and quiet hours. */
@Singleton
class AppSettings
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private val mutable =
            MutableStateFlow(
                AppSettingsValues(
                    keepScreenOn = prefs.getBoolean(KEEP_ON, false),
                    quietHours = prefs.getBoolean(QUIET, false),
                    quietStart = prefs.getInt(QUIET_START, QuietHours.DEFAULT_START),
                    quietEnd = prefs.getInt(QUIET_END, QuietHours.DEFAULT_END),
                    dayReminder = prefs.getBoolean(DAY_REMINDER, true),
                ),
            )
        val values: StateFlow<AppSettingsValues> = mutable.asStateFlow()

        fun update(change: (AppSettingsValues) -> AppSettingsValues) {
            val v = change(mutable.value)
            prefs.edit {
                putBoolean(KEEP_ON, v.keepScreenOn)
                putBoolean(QUIET, v.quietHours)
                putInt(QUIET_START, v.quietStart)
                putInt(QUIET_END, v.quietEnd)
                putBoolean(DAY_REMINDER, v.dayReminder)
            }
            mutable.value = v
        }

        companion object {
            const val PREFS = "abitusd_preferences"
            const val KEEP_ON = "session_keep_screen_on"
            const val QUIET = "quiet_hours"
            const val QUIET_START = "quiet_start"
            const val QUIET_END = "quiet_end"
            const val DAY_REMINDER = "training_day_reminder"
        }
    }
