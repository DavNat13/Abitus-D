package com.abitusd.app.feature.data.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoExample
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons

/** Information sheets of Ajustes (with the sets CSV format) and Papelera. */
object DataInfo {
    val settings =
        ScreenInfo(
            R.string.settings_title,
            AppIcons.Setup,
            R.string.inf_st_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Language, R.string.settings_general, R.string.settings_general_about),
                    InfoSection(AppIcons.Distance, R.string.settings_units, R.string.settings_units_about),
                    InfoSection(AppIcons.Train, R.string.settings_training, R.string.settings_training_about),
                    InfoSection(AppIcons.Timer, R.string.settings_notifications, R.string.settings_notifications_about),
                    InfoSection(AppIcons.Safety, R.string.settings_privacy, R.string.settings_privacy_about),
                    InfoSection(AppIcons.Archive, R.string.settings_storage, R.string.settings_storage_about),
                    InfoSection(AppIcons.Safety, R.string.settings_security, R.string.settings_security_about),
                    InfoSection(AppIcons.Share, R.string.settings_your_data, R.string.settings_your_data_about),
                    InfoSection(AppIcons.Sync, R.string.backup_title, R.string.backup_about),
                    InfoSection(
                        AppIcons.Steps,
                        R.string.inf_cs1_t,
                        steps = listOf(R.string.inf_cs1_s1, R.string.inf_cs1_s2, R.string.inf_cs1_s3),
                    ),
                    InfoSection(
                        AppIcons.Notes,
                        R.string.inf_cs2_t,
                        points =
                            listOf(R.string.inf_cs2_p1, R.string.inf_cs2_p2, R.string.inf_cs2_p3, R.string.inf_cs2_p4),
                    ),
                    InfoSection(
                        AppIcons.Library,
                        R.string.inf_cs3_t,
                        R.string.inf_cs3_d,
                        points =
                            listOf(R.string.inf_cs3_p1, R.string.inf_cs3_p2, R.string.inf_cs3_p3, R.string.inf_cs3_p4),
                    ),
                    InfoSection(
                        SetIcons.Load,
                        R.string.inf_cs4_t,
                        R.string.inf_cs4_d,
                        points =
                            listOf(
                                R.string.inf_cs4_p1,
                                R.string.inf_cs4_p2,
                                R.string.inf_cs4_p3,
                                R.string.inf_cs4_p4,
                                R.string.inf_cs4_p5,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Info,
                        R.string.inf_cs5_t,
                        points =
                            listOf(R.string.inf_cs5_p1, R.string.inf_cs5_p2, R.string.inf_cs5_p3, R.string.inf_cs5_p4),
                    ),
                    InfoSection(
                        AppIcons.Mistake,
                        R.string.inf_cs6_t,
                        points = listOf(R.string.inf_cs6_p1, R.string.inf_cs6_p2, R.string.inf_cs6_p3),
                    ),
                ),
            example = InfoExample(R.string.info_example, R.string.inf_csx_x, R.string.inf_csx_xc),
        )

    val trash =
        ScreenInfo(
            R.string.trash_title,
            AppIcons.Delete,
            R.string.inf_tz_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Delete,
                        R.string.inf_tz_1_t,
                        points = listOf(R.string.inf_tz_1_p1, R.string.inf_tz_1_p2, R.string.inf_tz_1_p3),
                    ),
                ),
        )
}
