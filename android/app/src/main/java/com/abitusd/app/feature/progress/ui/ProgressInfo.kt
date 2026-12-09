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
                    InfoSection(AppIcons.Today, R.string.progress_tab_summary, R.string.progress_info_summary),
                    InfoSection(AppIcons.Progress, R.string.progress_tab_exercises, R.string.progress_info_exercises),
                    InfoSection(AppIcons.Muscles, R.string.progress_tab_body, R.string.progress_info_body),
                    InfoSection(AppIcons.Weight, R.string.progress_tab_measures, R.string.progress_info_measures),
                    InfoSection(AppIcons.Filter, R.string.progress_tab_settings, R.string.progress_info_settings),
                ),
        )
}
