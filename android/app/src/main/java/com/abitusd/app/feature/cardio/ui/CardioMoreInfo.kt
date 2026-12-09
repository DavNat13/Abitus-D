package com.abitusd.app.feature.cardio.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons

/** Information sheets of the cardio screens with GPS, summary and manual entry. */
object CardioMoreInfo {
    val live =
        ScreenInfo(
            R.string.info_screen_cardio_live,
            AppIcons.Timer,
            R.string.inf_cv_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Timer, R.string.info_cardio_live_t, R.string.info_cardio_live_d),
                    InfoSection(AppIcons.Pause, R.string.info_cardio_pause_t, R.string.info_cardio_pause_d),
                    InfoSection(CardioIcons.Route, R.string.info_cardio_map_t, R.string.info_cardio_map_d),
                    InfoSection(AppIcons.Info, R.string.info_cardio_screen_off_t, R.string.info_cardio_screen_off_d),
                ),
        )

    val summary =
        ScreenInfo(
            R.string.info_screen_cardio_summary,
            AppIcons.Progression,
            R.string.inf_cr_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Progression, R.string.info_cardio_charts_t, R.string.info_cardio_charts_d),
                    InfoSection(AppIcons.Lap, R.string.info_cardio_splits_t, R.string.info_cardio_splits_d),
                    InfoSection(AppIcons.Favorite, R.string.info_cardio_efforts_t, R.string.info_cardio_efforts_d),
                    InfoSection(AppIcons.Info, R.string.info_cardio_weather_t, R.string.info_cardio_weather_d),
                    InfoSection(AppIcons.Safety, R.string.inf_cr_5_t, R.string.inf_cr_5_d),
                ),
        )

    val manual =
        ScreenInfo(
            R.string.info_screen_cardio_manual,
            AppIcons.Edit,
            R.string.inf_cf2_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Edit, R.string.info_cardio_manual_t, R.string.info_cardio_manual_form_d),
                    InfoSection(AppIcons.Progression, R.string.info_cardio_effort_t, R.string.info_cardio_effort_d),
                    InfoSection(
                        AppIcons.Notes,
                        R.string.ia_mf_1_t,
                        points =
                            listOf(
                                R.string.ia_mf_1_p1,
                                R.string.ia_mf_1_p2,
                                R.string.ia_mf_1_p3,
                                R.string.ia_mf_1_p4,
                                R.string.ia_mf_1_p5,
                            ),
                    ),
                ),
            notices = listOf(InfoNotice(R.string.ia_mf_n1, warning = true), InfoNotice(R.string.ia_mf_n2)),
        )
}
