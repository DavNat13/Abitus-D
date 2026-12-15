package com.abitusd.app.feature.cardio.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons

/** Information sheets of the Cardio tab and its screens. */
object CardioInfo {
    val hub =
        ScreenInfo(
            R.string.info_screen_cardio,
            CardioIcons.Route,
            R.string.inf_ca_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Timer, R.string.inf_ca_1_t, R.string.inf_ca_1_d),
                    InfoSection(AppIcons.Week, R.string.inf_ca_2_t, R.string.inf_ca_2_d),
                    InfoSection(
                        CardioIcons.Route,
                        R.string.inf_ca_3_t,
                        points =
                            listOf(
                                R.string.inf_ca_3_p1,
                                R.string.inf_ca_3_p2,
                                R.string.inf_ca_3_p3,
                                R.string.inf_ca_3_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Steps,
                        R.string.inf_ca_4_t,
                        points =
                            listOf(
                                R.string.inf_ca_4_p1,
                                R.string.inf_ca_4_p2,
                                R.string.inf_ca_4_p3,
                                R.string.inf_ca_4_p4,
                                R.string.inf_ca_4_p5,
                            ),
                    ),
                    InfoSection(AppIcons.Safety, R.string.info_cardio_privacy_t, R.string.info_cardio_privacy_d),
                ),
            notices = listOf(InfoNotice(R.string.inf_ca_n1)),
        )

    val week =
        ScreenInfo(
            R.string.cardio_this_week,
            AppIcons.Week,
            R.string.inf_cw_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Calendar,
                        R.string.inf_cw_1_t,
                        points = listOf(R.string.inf_cw_1_p1, R.string.inf_cw_1_p2),
                    ),
                    InfoSection(AppIcons.Week, R.string.inf_cw_2_t, R.string.inf_cw_2_d),
                    InfoSection(CardioIcons.of("walk"), R.string.inf_cw_3_t, R.string.inf_cw_3_d),
                ),
        )

    val pool =
        ScreenInfo(
            R.string.swim_pool,
            CardioIcons.of("pool"),
            R.string.inf_cp_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Steps,
                        R.string.inf_cp_1_t,
                        steps = listOf(R.string.inf_cp_1_s1, R.string.inf_cp_1_s2, R.string.inf_cp_1_s3),
                    ),
                    InfoSection(
                        AppIcons.Setup,
                        R.string.ia_po_2_t,
                        points =
                            listOf(
                                R.string.ia_po_2_p1,
                                R.string.ia_po_2_p2,
                                R.string.ia_po_2_p3,
                                R.string.ia_po_2_p4,
                            ),
                    ),
                    InfoSection(
                        CardioIcons.of("pool"),
                        R.string.ia_po_1_t,
                        points =
                            listOf(
                                R.string.ia_po_1_p1,
                                R.string.ia_po_1_p2,
                                R.string.ia_po_1_p3,
                                R.string.ia_po_1_p4,
                                R.string.ia_po_1_p5,
                                R.string.ia_po_1_p6,
                            ),
                    ),
                    InfoSection(AppIcons.Timer, R.string.ia_po_3_t, R.string.ia_po_3_d),
                ),
            notices = listOf(InfoNotice(R.string.inf_cp_n1), InfoNotice(R.string.ia_po_n1)),
        )

    val manualList =
        ScreenInfo(
            R.string.cardio_manual,
            AppIcons.Edit,
            R.string.inf_cm_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Steps,
                        R.string.inf_cm_1_t,
                        steps = listOf(R.string.inf_cm_1_s1, R.string.inf_cm_1_s2),
                    ),
                ),
        )
}
