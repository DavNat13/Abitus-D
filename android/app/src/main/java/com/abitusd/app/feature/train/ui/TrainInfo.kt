package com.abitusd.app.feature.train.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.PlanIcons

/** Information sheets of the Entrenar front page and its screens. */
object TrainInfo {
    val home =
        ScreenInfo(
            R.string.info_screen_train,
            AppIcons.Train,
            R.string.inf_tr_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Start,
                        R.string.inf_tr_1_t,
                        R.string.inf_tr_1_d,
                        points = listOf(R.string.inf_tr_1_p1, R.string.inf_tr_1_p2, R.string.inf_tr_1_p3),
                    ),
                    InfoSection(AppIcons.Reschedule, R.string.info_missed_t, R.string.info_missed_d),
                    InfoSection(
                        AppIcons.Add,
                        R.string.inf_tr_3_t,
                        points = listOf(R.string.inf_tr_3_p1, R.string.inf_tr_3_p2),
                    ),
                    InfoSection(
                        AppIcons.Week,
                        R.string.inf_tr_4_t,
                        R.string.inf_tr_4_d,
                        points =
                            listOf(
                                R.string.inf_tr_4_p1,
                                R.string.inf_tr_4_p2,
                                R.string.inf_tr_4_p3,
                                R.string.inf_tr_4_p4,
                            ),
                    ),
                ),
            notices = listOf(InfoNotice(R.string.inf_tr_n1)),
        )

    val programs =
        ScreenInfo(
            R.string.train_tab_programs,
            AppIcons.Week,
            R.string.inf_pg_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Week,
                        R.string.inf_pg_1_t,
                        points =
                            listOf(
                                R.string.inf_pg_1_p1,
                                R.string.inf_pg_1_p2,
                                R.string.inf_pg_1_p3,
                                R.string.ia_pgm_1_p4,
                            ),
                    ),
                    InfoSection(AppIcons.Progression, R.string.inf_pg_2_t, R.string.inf_pg_2_d),
                ),
            notices = listOf(InfoNotice(R.string.inf_pg_n1)),
        )

    val calendar =
        ScreenInfo(
            R.string.train_tab_calendar,
            AppIcons.Calendar,
            R.string.inf_cl_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Today,
                        R.string.inf_cl_1_t,
                        points = listOf(R.string.inf_cl_1_p1, R.string.inf_cl_1_p2, R.string.inf_cl_1_p3),
                    ),
                    InfoSection(
                        AppIcons.More,
                        R.string.inf_cl_2_t,
                        R.string.inf_cl_2_d,
                        points =
                            listOf(
                                R.string.inf_cl_2_p1,
                                R.string.inf_cl_2_p2,
                                R.string.inf_cl_2_p3,
                                R.string.inf_cl_2_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Week,
                        R.string.inf_cl_3_t,
                        points = listOf(R.string.inf_cl_3_p1, R.string.inf_cl_3_p2, R.string.inf_cl_3_p3),
                    ),
                    InfoSection(
                        AppIcons.Today,
                        R.string.ia_cl_5_t,
                        points =
                            listOf(
                                R.string.ia_cl_5_p1,
                                R.string.ia_cl_5_p2,
                                R.string.ia_cl_5_p3,
                                R.string.ia_cl_5_p4,
                            ),
                    ),
                    InfoSection(AppIcons.Share, R.string.inf_cl_4_t, R.string.inf_cl_4_d),
                ),
        )

    val templates =
        ScreenInfo(
            R.string.train_tile_templates,
            PlanIcons.Templates,
            R.string.inf_tp_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Steps,
                        R.string.inf_tp_1_t,
                        steps = listOf(R.string.inf_tp_1_s1, R.string.inf_tp_1_s2, R.string.inf_tp_1_s3),
                    ),
                    InfoSection(PlanIcons.Templates, R.string.ia_tp_2_t, R.string.ia_tp_2_d),
                ),
            notices = listOf(InfoNotice(R.string.inf_tp_n1, warning = true)),
        )
}
