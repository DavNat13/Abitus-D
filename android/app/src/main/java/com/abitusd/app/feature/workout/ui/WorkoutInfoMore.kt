package com.abitusd.app.feature.workout.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons

/** Extra cards of the active session and preview sheets: sets, removal, tool notices, plates, exit. */
internal object WorkoutInfoMore {
    val session: List<InfoSection> =
        listOf(
            InfoSection(
                SetIcons.Reps,
                R.string.ia_se_1_t,
                points =
                    listOf(
                        R.string.ia_se_1_p1,
                        R.string.ia_se_1_p2,
                        R.string.ia_se_1_p3,
                        R.string.ia_se_1_p4,
                        R.string.ia_se_1_p5,
                    ),
            ),
            InfoSection(
                AppIcons.Delete,
                R.string.ia_se_2_t,
                points = listOf(R.string.ia_se_2_p1, R.string.ia_se_2_p2, R.string.ia_se_2_p3),
            ),
            InfoSection(
                AppIcons.Tip,
                R.string.ia_se_3_t,
                points = listOf(R.string.ia_se_3_p1, R.string.ia_se_3_p2, R.string.ia_se_3_p3, R.string.ia_se_3_p4),
            ),
            InfoSection(
                AppIcons.Calculator,
                R.string.ia_se_4_t,
                points = listOf(R.string.ia_se_4_p1, R.string.ia_se_4_p2, R.string.ia_se_4_p3),
            ),
            InfoSection(
                AppIcons.Finish,
                R.string.ia_se_5_t,
                points = listOf(R.string.ia_se_5_p1, R.string.ia_se_5_p2, R.string.ia_se_5_p3),
            ),
        )

    val preview: List<InfoSection> =
        listOf(
            InfoSection(
                AppIcons.Progression,
                R.string.ia_pv_1_t,
                points = listOf(R.string.ia_pv_1_p1, R.string.ia_pv_1_p2, R.string.ia_pv_1_p3, R.string.ia_pv_1_p4),
            ),
            InfoSection(AppIcons.Pause, R.string.ia_pv_2_t, R.string.ia_pv_2_d),
        )
}
