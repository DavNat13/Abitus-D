package com.abitusd.app.feature.cardio.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons

/** Information sheets of the screens opened from the cardio front page. */
object CardioScreensInfo {
    val training =
        ScreenInfo(
            R.string.cardio_tile_training,
            AppIcons.Timer,
            R.string.inf_ct_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Timer,
                        R.string.inf_ct_1_t,
                        points =
                            listOf(
                                R.string.inf_ct_1_p1,
                                R.string.inf_ct_1_p2,
                                R.string.inf_ct_1_p3,
                                R.string.inf_ct_1_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Lap,
                        R.string.inf_ct_2_t,
                        points = listOf(R.string.inf_ct_2_p1, R.string.inf_ct_2_p2),
                    ),
                ),
            notices = listOf(InfoNotice(R.string.inf_ct_n1)),
        )

    val performance =
        ScreenInfo(
            R.string.cardio_tile_performance,
            AppIcons.Progression,
            R.string.inf_cf_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Progression,
                        R.string.inf_cf_1_t,
                        points = listOf(R.string.inf_cf_1_p1, R.string.inf_cf_1_p2),
                    ),
                    InfoSection(AppIcons.Calendar, R.string.inf_cf_2_t, R.string.inf_cf_2_d),
                    InfoSection(AppIcons.Lap, R.string.inf_cf_3_t, R.string.inf_cf_3_d),
                    InfoSection(AppIcons.Info, R.string.inf_cf_4_t, R.string.inf_cf_4_d),
                ),
        )

    val health =
        ScreenInfo(
            R.string.cardio_tile_health,
            AppIcons.Safety,
            R.string.inf_ch_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Rest,
                        R.string.inf_ch_1_t,
                        points = listOf(R.string.inf_ch_1_p1, R.string.inf_ch_1_p2),
                    ),
                    InfoSection(
                        AppIcons.Safety,
                        R.string.inf_ch_2_t,
                        points = listOf(R.string.inf_ch_2_p1, R.string.inf_ch_2_p2, R.string.inf_ch_2_p3),
                    ),
                ),
        )

    val history =
        ScreenInfo(
            R.string.cardio_tile_history,
            AppIcons.History,
            R.string.inf_chi_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Distance,
                        R.string.inf_chi_1_t,
                        points = listOf(R.string.inf_chi_1_p1, R.string.inf_chi_1_p2),
                    ),
                ),
        )

    val gear =
        ScreenInfo(
            R.string.cardio_tile_gear,
            CardioIcons.Settings,
            R.string.inf_cg_s,
            sections =
                listOf(
                    InfoSection(
                        CardioIcons.of("run"),
                        R.string.inf_cg_1_t,
                        points = listOf(R.string.inf_cg_1_p1, R.string.inf_cg_1_p2, R.string.inf_cg_1_p3),
                    ),
                    InfoSection(CardioIcons.Settings, R.string.info_cardio_settings_t, R.string.info_cardio_settings_d),
                    InfoSection(AppIcons.Progression, R.string.inf_cg_3_t, R.string.inf_cg_3_d),
                ),
        )
}
