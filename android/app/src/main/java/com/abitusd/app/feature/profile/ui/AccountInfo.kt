package com.abitusd.app.feature.profile.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons

/** Information sheets of the profile, the athlete form, the clock, the glossary and the search. */
object AccountInfo {
    val profile =
        ScreenInfo(
            R.string.info_screen_profile,
            AppIcons.Profile,
            R.string.inf_pr_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Profile, R.string.info_athlete_t, R.string.info_athlete_d),
                    InfoSection(AppIcons.Progression, R.string.training_title, R.string.info_training_d),
                    InfoSection(AppIcons.Sync, R.string.info_sync_t, R.string.info_sync_d),
                    InfoSection(AppIcons.Safety, R.string.ia_pr_1_t, R.string.ia_pr_1_d),
                    InfoSection(AppIcons.Library, R.string.info_learn_t, R.string.info_learn_d),
                    InfoSection(AppIcons.Setup, R.string.settings_title, R.string.info_profile_prefs_d),
                    InfoSection(AppIcons.Info, R.string.about_title, R.string.info_profile_legal_d),
                    InfoSection(AppIcons.Profile, R.string.profile_account, R.string.info_profile_account_d),
                ),
        )

    val athlete =
        ScreenInfo(
            R.string.athlete_help,
            AppIcons.Profile,
            R.string.inf_at_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Profile, R.string.athlete_title, R.string.athlete_help_body),
                    InfoSection(AppIcons.Steps, R.string.info_athlete_steps_t, R.string.info_athlete_steps_d),
                    InfoSection(AppIcons.Safety, R.string.info_athlete_health_t, R.string.info_athlete_health_d),
                    InfoSection(AppIcons.Train, R.string.info_athlete_plan_t, R.string.info_athlete_plan_d),
                ),
        )

    val clock =
        ScreenInfo(
            R.string.clock_title,
            AppIcons.Timer,
            R.string.inf_ck_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Timer, R.string.info_clock_modes_t, R.string.info_clock_modes_d),
                    InfoSection(
                        AppIcons.Setup,
                        R.string.ia_ck_1_t,
                        points =
                            listOf(
                                R.string.ia_ck_1_p1,
                                R.string.ia_ck_1_p2,
                                R.string.ia_ck_1_p3,
                                R.string.ia_ck_1_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Start,
                        R.string.ia_ck_2_t,
                        points = listOf(R.string.ia_ck_2_p1, R.string.ia_ck_2_p2, R.string.ia_ck_2_p3),
                    ),
                    InfoSection(AppIcons.Pause, R.string.info_clock_background_t, R.string.info_clock_background_d),
                    InfoSection(AppIcons.Start, R.string.info_clock_signals_t, R.string.info_clock_signals_d),
                    InfoSection(AppIcons.Lap, R.string.info_clock_tools_t, R.string.info_clock_tools_d),
                    InfoSection(AppIcons.Share, R.string.info_clock_share_t, R.string.info_clock_share_d),
                    InfoSection(
                        AppIcons.Lap,
                        R.string.ia_ck_3_t,
                        points =
                            listOf(
                                R.string.ia_ck_3_p1,
                                R.string.ia_ck_3_p2,
                                R.string.ia_ck_3_p3,
                                R.string.ia_ck_3_p4,
                                R.string.ia_ck_3_p5,
                                R.string.ia_ck_3_p6,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Setup,
                        R.string.ia_ck_4_t,
                        points = listOf(R.string.ia_ck_4_p1, R.string.ia_ck_4_p2),
                    ),
                ),
        )

    val glossary =
        ScreenInfo(
            R.string.glossary_title,
            AppIcons.Library,
            R.string.inf_gl_s,
            sections = listOf(InfoSection(AppIcons.Library, R.string.info_glossary_t, R.string.info_glossary_d)),
        )

    val search =
        ScreenInfo(
            R.string.search_title,
            AppIcons.Search,
            R.string.inf_sr_s,
            sections =
                listOf(
                    InfoSection(
                        AppIcons.Search,
                        R.string.inf_sr_1_t,
                        points = listOf(R.string.inf_sr_1_p1, R.string.inf_sr_1_p2),
                    ),
                ),
        )
}
