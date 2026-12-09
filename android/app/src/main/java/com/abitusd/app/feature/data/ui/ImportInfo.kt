package com.abitusd.app.feature.data.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoExample
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.PlanIcons
import com.abitusd.app.core.designsystem.icon.SetIcons

/** Information sheets of Rutinas and Importar rutina, with the routine file format. */
object ImportInfo {
    private val formatSections =
        listOf(
            InfoSection(
                AppIcons.Steps,
                R.string.inf_im1_t,
                steps = listOf(R.string.inf_im1_s1, R.string.inf_im1_s2, R.string.inf_im1_s3, R.string.inf_im1_s4),
            ),
            InfoSection(
                AppIcons.Notes,
                R.string.inf_im2_t,
                points = listOf(R.string.inf_im2_p1, R.string.inf_im2_p2, R.string.inf_im2_p3, R.string.inf_im2_p4),
            ),
            InfoSection(
                AppIcons.Train,
                R.string.inf_im3_t,
                points =
                    listOf(
                        R.string.inf_im3_p1,
                        R.string.inf_im3_p2,
                        R.string.inf_im3_p3,
                        R.string.inf_im3_p4,
                        R.string.inf_im3_p5,
                    ),
            ),
            InfoSection(
                AppIcons.Muscles,
                R.string.inf_im4_t,
                points = listOf(R.string.inf_im4_p1, R.string.inf_im4_p2, R.string.inf_im4_p3, R.string.inf_im4_p4),
            ),
            InfoSection(
                SetIcons.Target,
                R.string.inf_im5_t,
                R.string.inf_im5_d,
                points =
                    listOf(
                        R.string.inf_im5_p1,
                        R.string.inf_im5_p2,
                        R.string.inf_im5_p3,
                        R.string.inf_im5_p4,
                        R.string.inf_im5_p5,
                        R.string.inf_im5_p6,
                    ),
            ),
            InfoSection(
                AppIcons.Info,
                R.string.inf_im6_t,
                points = listOf(R.string.inf_im6_p1, R.string.inf_im6_p2, R.string.inf_im6_p3, R.string.inf_im6_p4),
            ),
            InfoSection(
                AppIcons.Mistake,
                R.string.inf_im7_t,
                points =
                    listOf(
                        R.string.inf_im7_p1,
                        R.string.inf_im7_p2,
                        R.string.inf_im7_p3,
                        R.string.inf_im7_p4,
                        R.string.inf_im7_p5,
                        R.string.inf_im7_p6,
                    ),
            ),
        )

    private val formatNotices =
        listOf(InfoNotice(R.string.inf_im_n1, warning = true))

    private val formatExample =
        InfoExample(R.string.info_example, R.string.inf_imx_x, R.string.inf_imx_xc)

    val routines =
        ScreenInfo(
            R.string.train_tab_routines,
            AppIcons.Train,
            R.string.inf_rt_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Train,
                        R.string.inf_rt_1_t,
                        points =
                            listOf(
                                R.string.inf_rt_1_p1,
                                R.string.inf_rt_1_p2,
                                R.string.ia_rt_1_p3,
                                R.string.ia_rt_1_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Add,
                        R.string.inf_rt_2_t,
                        points = listOf(R.string.inf_rt_2_p1, R.string.inf_rt_2_p2),
                    ),
                    InfoSection(
                        AppIcons.Share,
                        R.string.inf_rt_3_t,
                        steps = listOf(R.string.inf_rt_3_s1, R.string.inf_rt_3_s2, R.string.inf_rt_3_s3),
                    ),
                ) + formatSections,
            notices = formatNotices,
            example = formatExample,
        )

    val importRoutine =
        ScreenInfo(
            R.string.train_tile_import,
            PlanIcons.Import,
            R.string.inf_im_s,
            sections = formatSections,
            notices = formatNotices,
            example = formatExample,
        )
}
