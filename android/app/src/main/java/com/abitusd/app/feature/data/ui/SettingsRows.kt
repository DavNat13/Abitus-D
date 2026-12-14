package com.abitusd.app.feature.data.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.icon.AppIcons

/** One card per section of Ajustes, each listing the rows the section shows. */
internal object SettingsRows {
    val sections: List<InfoSection> =
        listOf(
            row(
                AppIcons.Language,
                R.string.settings_general,
                R.string.settings_general_about,
                R.string.ia_st_gen_p1,
                R.string.ia_st_gen_p2,
                R.string.ia_st_gen_p3,
            ),
            row(
                AppIcons.Distance,
                R.string.settings_units,
                R.string.settings_units_about,
                R.string.ia_st_uni_p1,
            ),
            row(
                AppIcons.Train,
                R.string.settings_training,
                R.string.settings_training_about,
                R.string.ia_st_trn_p1,
                R.string.ia_st_trn_p2,
            ),
            row(
                AppIcons.Timer,
                R.string.settings_notifications,
                R.string.settings_notifications_about,
                R.string.ia_st_not_p1,
                R.string.ia_st_not_p2,
                R.string.ia_st_not_p3,
            ),
            row(
                AppIcons.Safety,
                R.string.settings_privacy,
                R.string.settings_privacy_about,
                R.string.ia_st_pri_p1,
            ),
            row(
                AppIcons.Archive,
                R.string.settings_storage,
                R.string.settings_storage_about,
                R.string.ia_st_sto_p1,
            ),
            row(
                AppIcons.Safety,
                R.string.settings_security,
                R.string.settings_security_about,
                R.string.ia_st_sec_p1,
                R.string.ia_st_sec_p2,
                R.string.ia_st_sec_p3,
            ),
            row(
                AppIcons.Share,
                R.string.settings_your_data,
                R.string.settings_your_data_about,
                R.string.ia_st_dat_p1,
                R.string.ia_st_dat_p2,
                R.string.ia_st_dat_p3,
                R.string.ia_st_dat_p4,
            ),
            row(
                AppIcons.Sync,
                R.string.backup_title,
                R.string.backup_about,
                R.string.ia_st_bak_p1,
                R.string.ia_st_bak_p2,
            ),
        )

    private fun row(
        icon: Int,
        title: Int,
        text: Int,
        vararg points: Int,
    ) = InfoSection(icon, title, text, points = points.toList())
}
