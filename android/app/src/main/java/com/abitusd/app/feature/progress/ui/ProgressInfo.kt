package com.abitusd.app.feature.progress.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons

/** Information sheet of the progress tab. */
object ProgressInfo {
    val progress =
        ScreenInfo(
            R.string.nav_progress,
            AppIcons.Progress,
            R.string.inf_pg2_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Today,
                        R.string.progress_tab_summary,
                        R.string.progress_info_summary,
                        points =
                            listOf(
                                R.string.ia_pg_1_p1,
                                R.string.ia_pg_1_p2,
                                R.string.ia_pg_1_p3,
                                R.string.ia_pg_1_p4,
                                R.string.ia_pg_1_p5,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Progress,
                        R.string.progress_tab_exercises,
                        R.string.progress_info_exercises,
                        points =
                            listOf(
                                R.string.ia_pg_2_p1,
                                R.string.ia_pg_2_p2,
                                R.string.ia_pg_2_p3,
                                R.string.ia_pg_2_p4,
                                R.string.ia_pg_2_p5,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Muscles,
                        R.string.progress_tab_body,
                        R.string.progress_info_body,
                        points =
                            listOf(
                                R.string.ia_pg_3_p1,
                                R.string.ia_pg_3_p2,
                                R.string.ia_pg_3_p3,
                                R.string.ia_pg_3_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Weight,
                        R.string.progress_tab_measures,
                        R.string.progress_info_measures,
                        points =
                            listOf(
                                R.string.ia_pg_4_p1,
                                R.string.ia_pg_4_p2,
                                R.string.ia_pg_4_p3,
                                R.string.ia_pg_4_p4,
                                R.string.ia_pg_4_p5,
                                R.string.ia_pg_4_p6,
                            ),
                    ),
                    InfoSection(AppIcons.Filter, R.string.progress_tab_settings, R.string.progress_info_settings),
                ),
        )
}
