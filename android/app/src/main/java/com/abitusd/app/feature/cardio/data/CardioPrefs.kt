package com.abitusd.app.feature.cardio.data

import android.content.Context
import androidx.core.content.edit
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CountdownChoice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Cardio choices on this device. The distance unit only changes what is shown (rule 13). */
data class CardioSettings(
    val unit: DistanceUnit = DistanceUnit.KM,
    val autoPause: Boolean = true,
    val batterySaver: Boolean = false,
    val voice: Boolean = true,
    val weather: Boolean = true,
    val mapStyle: String = "positron",
    /** Map picked on the live screen, per activity key. */
    val activityMaps: Map<String, String> = emptyMap(),
    val defaultShoe: String? = null,
    val weeklyGoalM: Double? = null,
    val swimYards: Boolean = false,
    /** Measured maximum and resting heart rate; null means estimated or unknown. */
    val hrMax: Int? = null,
    val hrRest: Int? = null,
    /** Seconds counted before recording starts; 0 starts at once. */
    val countdownS: Int = CountdownChoice.DEFAULT,
)

/** Remembers the cardio settings until the full Settings screen of phase 9 takes them over. */
@Singleton
class CardioPrefs
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences("abitusd_preferences", Context.MODE_PRIVATE)
        private val mutable =
            MutableStateFlow(
                CardioSettings(
                    unit =
                        if (prefs.getString(UNIT, null) ==
                            DistanceUnit.MI.name
                        ) {
                            DistanceUnit.MI
                        } else {
                            DistanceUnit.KM
                        },
                    autoPause = prefs.getBoolean(AUTO_PAUSE, true),
                    batterySaver = prefs.getBoolean(SAVER, false),
                    voice = prefs.getBoolean(VOICE, true),
                    weather = prefs.getBoolean(WEATHER, true),
                    mapStyle = prefs.getString(MAP_STYLE, null) ?: "positron",
                    activityMaps =
                        CardioActivity.entries
                            .mapNotNull { a -> prefs.getString(MAP_STYLE + a.key, null)?.let { a.key to it } }
                            .toMap(),
                    defaultShoe = prefs.getString(DEFAULT_SHOE, null),
                    weeklyGoalM = prefs.getFloat(WEEKLY_GOAL, 0f).takeIf { it > 0 }?.toDouble(),
                    swimYards = prefs.getBoolean(SWIM_YARDS, false),
                    hrMax = prefs.getInt(HR_MAX, 0).takeIf { it > 0 },
                    hrRest = prefs.getInt(HR_REST, 0).takeIf { it > 0 },
                    countdownS = CountdownChoice.of(prefs.getInt(COUNTDOWN, CountdownChoice.DEFAULT)),
                ),
            )
        val settings: StateFlow<CardioSettings> = mutable.asStateFlow()

        fun set(value: CardioSettings) {
            prefs.edit {
                putString(UNIT, value.unit.name)
                putBoolean(AUTO_PAUSE, value.autoPause)
                putBoolean(SAVER, value.batterySaver)
                putBoolean(VOICE, value.voice)
                putBoolean(WEATHER, value.weather)
                putString(MAP_STYLE, value.mapStyle)
                value.activityMaps.forEach { (activity, style) -> putString(MAP_STYLE + activity, style) }
                putString(DEFAULT_SHOE, value.defaultShoe)
                putFloat(WEEKLY_GOAL, value.weeklyGoalM?.toFloat() ?: 0f)
                putBoolean(SWIM_YARDS, value.swimYards)
                putInt(HR_MAX, value.hrMax ?: 0)
                putInt(HR_REST, value.hrRest ?: 0)
                putInt(COUNTDOWN, value.countdownS)
            }
            mutable.value = value
        }

        private companion object {
            const val UNIT = "cardio_distance_unit"
            const val AUTO_PAUSE = "cardio_auto_pause"
            const val SAVER = "cardio_battery_saver"
            const val VOICE = "cardio_voice"
            const val WEATHER = "cardio_weather"
            const val MAP_STYLE = "cardio_map_style"
            const val DEFAULT_SHOE = "cardio_default_shoe"
            const val WEEKLY_GOAL = "cardio_weekly_goal_m"
            const val SWIM_YARDS = "cardio_swim_yards"
            const val HR_MAX = "cardio_hr_max"
            const val HR_REST = "cardio_hr_rest"
            const val COUNTDOWN = "cardio_countdown_s"
        }
    }
