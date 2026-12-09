package com.abitusd.app.feature.workout.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.WeatherIcons

/** Information sheets of Inicio and Biblioteca. */
object BrowseInfo {
    val home =
        ScreenInfo(
            R.string.info_screen_home,
            AppIcons.Home,
            R.string.inf_ho_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Profile,
                        R.string.inf_ho_1_t,
                        points = listOf(R.string.inf_ho_1_p1, R.string.inf_ho_1_p2, R.string.inf_ho_1_p3),
                    ),
                    InfoSection(AppIcons.Sync, R.string.inf_ho_2_t, R.string.inf_ho_2_d),
                    InfoSection(AppIcons.Timer, R.string.inf_ho_3_t, R.string.inf_ho_3_d),
                    InfoSection(
                        AppIcons.Today,
                        R.string.info_today_t,
                        R.string.inf_ho_4_d,
                        points =
                            listOf(
                                R.string.inf_ho_4_p1,
                                R.string.inf_ho_4_p2,
                                R.string.inf_ho_4_p3,
                                R.string.inf_ho_4_p4,
                            ),
                    ),
                    InfoSection(AppIcons.Calendar, R.string.info_next_t, R.string.info_next_d),
                    InfoSection(
                        WeatherIcons.Temperature,
                        R.string.inf_ho_6_t,
                        R.string.inf_ho_6_d,
                        points =
                            listOf(
                                R.string.inf_ho_6_p1,
                                R.string.inf_ho_6_p2,
                                R.string.inf_ho_6_p3,
                                R.string.inf_ho_6_p4,
                                R.string.inf_ho_6_p5,
                                R.string.inf_ho_6_p6,
                                R.string.inf_ho_6_p7,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Week,
                        R.string.inf_ho_7_t,
                        points = listOf(R.string.inf_ho_7_p1, R.string.inf_ho_7_p2),
                    ),
                    InfoSection(AppIcons.Timer, R.string.info_clock_t, R.string.info_home_clock_d),
                ),
            notices = listOf(InfoNotice(R.string.inf_ho_n1)),
        )

    val library =
        ScreenInfo(
            R.string.info_screen_library,
            AppIcons.Library,
            R.string.inf_li_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Search, R.string.info_search_t, R.string.info_search_d),
                    InfoSection(AppIcons.FilterList, R.string.info_filters_t, R.string.info_filters_d),
                    InfoSection(AppIcons.Train, R.string.info_card_t, R.string.info_card_d),
                    InfoSection(AppIcons.Favorite, R.string.info_favorites_t, R.string.info_favorites_d),
                    InfoSection(AppIcons.Add, R.string.info_create_t, R.string.inf_li_5_d),
                    InfoSection(AppIcons.OwnExercise, R.string.inf_li_6_t, R.string.inf_li_6_d),
                ),
        )

    val weather =
        ScreenInfo(
            R.string.ia_wd_title,
            WeatherIcons.Temperature,
            R.string.ia_wd_s,
            sections =
                listOf(
                    InfoSection(WeatherIcons.Temperature, R.string.ia_wd_1_t, R.string.ia_wd_1_d),
                    InfoSection(AppIcons.Timer, R.string.ia_wd_2_t, R.string.ia_wd_2_d),
                    InfoSection(AppIcons.Calendar, R.string.ia_wd_3_t, R.string.ia_wd_3_d),
                    InfoSection(
                        WeatherIcons.Wind,
                        R.string.ia_wd_4_t,
                        R.string.ia_wd_4_d,
                        points = listOf(R.string.ia_wd_4_p1, R.string.ia_wd_4_p2, R.string.ia_wd_4_p3),
                    ),
                    InfoSection(
                        WeatherIcons.Place,
                        R.string.ia_wd_5_t,
                        points = listOf(R.string.ia_wd_5_p1, R.string.ia_wd_5_p2),
                    ),
                ),
        )
}
