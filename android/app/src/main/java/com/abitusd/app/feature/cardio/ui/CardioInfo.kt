package com.abitusd.app.feature.cardio.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoEntry
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons

/** Contents of the information sheet of each cardio screen (same pattern as WorkoutInfo). */
object CardioInfo {
    val hub =
        listOf(
            InfoEntry(CardioIcons.Route, R.string.info_cardio_gps_t, R.string.info_cardio_gps_d),
            InfoEntry(AppIcons.Edit, R.string.info_cardio_manual_t, R.string.info_cardio_manual_d),
            InfoEntry(CardioIcons.Settings, R.string.info_cardio_settings_t, R.string.info_cardio_settings_d),
            InfoEntry(AppIcons.Safety, R.string.info_cardio_privacy_t, R.string.info_cardio_privacy_d),
        )

    val live =
        listOf(
            InfoEntry(AppIcons.Timer, R.string.info_cardio_live_t, R.string.info_cardio_live_d),
            InfoEntry(AppIcons.Pause, R.string.info_cardio_pause_t, R.string.info_cardio_pause_d),
            InfoEntry(CardioIcons.Route, R.string.info_cardio_map_t, R.string.info_cardio_map_d),
            InfoEntry(AppIcons.Info, R.string.info_cardio_screen_off_t, R.string.info_cardio_screen_off_d),
        )

    val summary =
        listOf(
            InfoEntry(AppIcons.Progression, R.string.info_cardio_charts_t, R.string.info_cardio_charts_d),
            InfoEntry(AppIcons.Lap, R.string.info_cardio_splits_t, R.string.info_cardio_splits_d),
            InfoEntry(AppIcons.Favorite, R.string.info_cardio_efforts_t, R.string.info_cardio_efforts_d),
            InfoEntry(AppIcons.Info, R.string.info_cardio_weather_t, R.string.info_cardio_weather_d),
        )

    val manual =
        listOf(
            InfoEntry(AppIcons.Edit, R.string.info_cardio_manual_t, R.string.info_cardio_manual_form_d),
            InfoEntry(AppIcons.Progression, R.string.info_cardio_effort_t, R.string.info_cardio_effort_d),
        )
}
