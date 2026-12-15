package com.abitusd.app.feature.progress.ui.screens

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.feature.progress.ui.home.ProgressSection
import com.abitusd.app.feature.progress.ui.home.ProgressSection.ASSESS
import com.abitusd.app.feature.progress.ui.home.ProgressSection.BALANCE
import com.abitusd.app.feature.progress.ui.home.ProgressSection.BODY
import com.abitusd.app.feature.progress.ui.home.ProgressSection.EXERCISES
import com.abitusd.app.feature.progress.ui.home.ProgressSection.GOALS
import com.abitusd.app.feature.progress.ui.home.ProgressSection.HABITS
import com.abitusd.app.feature.progress.ui.home.ProgressSection.HISTORY
import com.abitusd.app.feature.progress.ui.home.ProgressSection.LOAD
import com.abitusd.app.feature.progress.ui.home.ProgressSection.MEASURES
import com.abitusd.app.feature.progress.ui.home.ProgressSection.RECORDS
import com.abitusd.app.feature.progress.ui.home.ProgressSection.SKILLS
import com.abitusd.app.feature.progress.ui.home.ProgressSection.SUMMARY
import com.abitusd.app.feature.progress.ui.home.ProgressSection.TRENDS

/** Information sheet of each Progreso screen: what it shows, in the points the old tabs explained. */
internal object ProgressSectionInfo {
    fun of(section: ProgressSection): ScreenInfo =
        ScreenInfo(
            section.title,
            section.icon,
            section.subtitle,
            sections = listOf(InfoSection(section.icon, card(section), points = points(section))),
        )

    private fun card(section: ProgressSection): Int =
        when (section) {
            SUMMARY -> R.string.summary_period
            EXERCISES -> R.string.progress_evolution
            BODY -> R.string.body_map
            else -> section.title
        }

    private fun points(section: ProgressSection): List<Int> =
        when (section) {
            SUMMARY -> listOf(R.string.ia_pg_1_p1)
            EXERCISES -> listOf(R.string.ia_pg_2_p1, R.string.ia_pg_2_p2)
            TRENDS -> listOf(R.string.ia_pg_1_p5)
            RECORDS -> listOf(R.string.ia_pg_2_p3, R.string.ia_pg_2_p4, R.string.ia_pg_2_p5)
            GOALS -> listOf(R.string.goals_info_1, R.string.goals_info_2)
            SKILLS -> listOf(R.string.skills_info_1, R.string.skills_info_2)
            HABITS -> listOf(R.string.ia_pg_1_p2)
            LOAD -> listOf(R.string.ia_pg_1_p3, R.string.ia_pg_1_p4)
            HISTORY -> listOf(R.string.pg_inf_history_p1, R.string.pg_inf_history_p2)
            BODY -> listOf(R.string.ia_pg_3_p1, R.string.ia_pg_3_p2)
            BALANCE -> listOf(R.string.ia_pg_3_p1, R.string.ia_pg_3_p3, R.string.ia_pg_3_p4)
            MEASURES -> listOf(R.string.ia_pg_4_p1, R.string.ia_pg_4_p2, R.string.ia_pg_4_p6)
            ASSESS -> listOf(R.string.ia_pg_4_p3, R.string.ia_pg_4_p4, R.string.ia_pg_4_p5)
        }
}
