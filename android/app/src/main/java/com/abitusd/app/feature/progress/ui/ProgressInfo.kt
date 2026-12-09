package com.abitusd.app.feature.progress.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.ProgressIcons

/** Information sheet of the progress front page. */
object ProgressInfo {
    val progress =
        ScreenInfo(
            R.string.nav_progress,
            AppIcons.Progress,
            R.string.inf_pg2_s,
            sections =
                listOf(
                    InfoSection(ProgressIcons.Trends, R.string.pg_inf_hero_t, R.string.pg_inf_hero_d),
                    InfoSection(AppIcons.Add, R.string.pg_inf_quick_t, R.string.pg_inf_quick_d),
                    InfoSection(
                        AppIcons.Progress,
                        R.string.pg_inf_grid_t,
                        R.string.pg_inf_grid_d,
                        points =
                            listOf(
                                R.string.pg_inf_grid_p1,
                                R.string.pg_inf_grid_p2,
                                R.string.pg_inf_grid_p3,
                                R.string.pg_inf_grid_p4,
                                R.string.pg_inf_grid_p5,
                                R.string.pg_inf_grid_p6,
                                R.string.pg_inf_grid_p7,
                                R.string.pg_inf_grid_p8,
                                R.string.pg_inf_grid_p9,
                                R.string.pg_inf_grid_p10,
                                R.string.pg_inf_grid_p11,
                            ),
                    ),
                    InfoSection(AppIcons.Filter, R.string.progress_tab_settings, R.string.progress_info_settings),
                ),
        )
}
