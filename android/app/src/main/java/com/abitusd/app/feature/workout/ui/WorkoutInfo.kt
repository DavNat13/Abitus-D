package com.abitusd.app.feature.workout.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons

/** Information sheets of the workout screens. */
object WorkoutInfo {
    val session =
        ScreenInfo(
            R.string.info_screen_session,
            AppIcons.Start,
            R.string.inf_se_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Train,
                        R.string.inf_se_1_t,
                        points =
                            listOf(
                                R.string.inf_se_1_p1,
                                R.string.inf_se_1_p2,
                                R.string.inf_se_1_p3,
                                R.string.inf_se_1_p4,
                            ),
                    ),
                    InfoSection(
                        SetIcons.Reps,
                        R.string.inf_se_2_t,
                        points =
                            listOf(
                                R.string.inf_se_2_p1,
                                R.string.inf_se_2_p2,
                                R.string.inf_se_2_p3,
                                R.string.inf_se_2_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Check,
                        R.string.inf_se_3_t,
                        points = listOf(R.string.inf_se_3_p1, R.string.inf_se_3_p2),
                    ),
                    InfoSection(
                        AppIcons.Steps,
                        R.string.inf_se_4_t,
                        R.string.inf_se_4_d,
                        points = listOf(R.string.inf_se_4_p1, R.string.inf_se_4_p2, R.string.inf_se_4_p3),
                    ),
                    InfoSection(
                        AppIcons.Tip,
                        R.string.inf_se_5_t,
                        points =
                            listOf(
                                R.string.inf_se_5_p1,
                                R.string.inf_se_5_p2,
                                R.string.inf_se_5_p3,
                                R.string.inf_se_5_p4,
                            ),
                    ),
                    InfoSection(AppIcons.Undo, R.string.inf_se_6_t, R.string.inf_se_6_d),
                    InfoSection(
                        AppIcons.Timer,
                        R.string.inf_se_7_t,
                        points = listOf(R.string.info_time_d, R.string.info_session_clock_d),
                    ),
                    InfoSection(
                        AppIcons.Finish,
                        R.string.inf_se_8_t,
                        points = listOf(R.string.inf_se_8_p1, R.string.inf_se_8_p2, R.string.inf_se_8_p3),
                    ),
                ) + WorkoutInfoMore.session,
        )

    val preview =
        ScreenInfo(
            R.string.info_screen_preview,
            AppIcons.Steps,
            R.string.inf_pv_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Steps, R.string.routine_exercises, R.string.info_preview_list_d),
                    InfoSection(AppIcons.Progression, R.string.plan_title, R.string.plan_progression_applied),
                    InfoSection(AppIcons.Alternative, R.string.plan_travel, R.string.info_travel_d),
                    InfoSection(AppIcons.Rest, R.string.info_readiness_t, R.string.info_readiness_d),
                    InfoSection(AppIcons.Start, R.string.info_start_t, R.string.info_start_d),
                ) + WorkoutInfoMore.preview,
            notices = listOf(InfoNotice(R.string.inf_pv_n1)),
        )

    val summary =
        ScreenInfo(
            R.string.info_screen_summary,
            AppIcons.Check,
            R.string.inf_sm_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Timer, R.string.info_metrics_t, R.string.info_metrics_d),
                    InfoSection(AppIcons.Progression, R.string.info_records_t, R.string.info_records_d),
                    InfoSection(AppIcons.Train, R.string.inf_sm_3_t, R.string.inf_sm_3_d),
                    InfoSection(
                        AppIcons.Notes,
                        R.string.inf_sm_4_t,
                        points = listOf(R.string.inf_sm_4_p1, R.string.inf_sm_4_p2),
                    ),
                    InfoSection(AppIcons.Check, R.string.info_save_t, R.string.info_save_d),
                    InfoSection(AppIcons.Start, R.string.inf_sm_6_t, R.string.inf_sm_6_d),
                ),
        )

    val history =
        ScreenInfo(
            R.string.info_screen_history,
            AppIcons.History,
            R.string.inf_hi_s,
            sections =
                listOf(
                    InfoSection(AppIcons.History, R.string.info_screen_history, R.string.info_history_d),
                    InfoSection(
                        AppIcons.Search,
                        R.string.inf_hi_2_t,
                        points = listOf(R.string.inf_hi_2_p1, R.string.inf_hi_2_p2),
                    ),
                    InfoSection(AppIcons.Calendar, R.string.inf_hi_3_t, R.string.inf_hi_3_d),
                ),
        )
}
