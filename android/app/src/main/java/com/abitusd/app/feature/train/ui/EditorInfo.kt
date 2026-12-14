package com.abitusd.app.feature.train.ui

import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoNotice
import com.abitusd.app.core.designsystem.component.InfoSection
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons

/** Information sheets of the routine and program editors and the exercise screens. */
object EditorInfo {
    val routine =
        ScreenInfo(
            R.string.info_screen_routine,
            AppIcons.Train,
            R.string.inf_re_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Notes, R.string.routine_details, R.string.info_routine_data_d),
                    InfoSection(AppIcons.Calendar, R.string.routine_days, R.string.info_routine_days_d),
                    InfoSection(AppIcons.Steps, R.string.routine_exercises, R.string.info_routine_ex_d),
                    InfoSection(
                        AppIcons.Edit,
                        R.string.ia_re_1_t,
                        R.string.ia_re_1_d,
                        points =
                            listOf(
                                R.string.ia_re_1_p1,
                                R.string.ia_re_1_p2,
                                R.string.ia_re_1_p3,
                                R.string.ia_re_1_p4,
                            ),
                    ),
                    InfoSection(AppIcons.MoveUp, R.string.ia_re_2_t, R.string.ia_re_2_d),
                    InfoSection(AppIcons.Add, R.string.inf_re_3_t, R.string.inf_re_3_d),
                    InfoSection(AppIcons.More, R.string.common_more_actions, R.string.info_routine_menu_d),
                    InfoSection(AppIcons.Muscles, R.string.routine_volume_title, R.string.info_volume_d),
                    InfoSection(AppIcons.Today, R.string.routine_actions, R.string.info_routine_actions_d),
                    InfoSection(AppIcons.Share, R.string.inf_re_7_t, R.string.inf_re_7_d),
                ),
            notices = listOf(InfoNotice(R.string.ia_re_n1)),
        )

    val program =
        ScreenInfo(
            R.string.info_screen_program,
            AppIcons.Week,
            R.string.inf_pe_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Notes, R.string.program_name, R.string.info_program_data_d),
                    InfoSection(AppIcons.Progression, R.string.blocks_title, R.string.info_blocks_d),
                    InfoSection(
                        AppIcons.Add,
                        R.string.ia_pe_1_t,
                        points =
                            listOf(
                                R.string.ia_pe_1_p1,
                                R.string.ia_pe_1_p2,
                                R.string.ia_pe_1_p3,
                                R.string.ia_pe_1_p4,
                            ),
                    ),
                    InfoSection(
                        AppIcons.Edit,
                        R.string.ia_pe_2_t,
                        points =
                            listOf(
                                R.string.ia_pe_2_p1,
                                R.string.ia_pe_2_p2,
                                R.string.ia_pe_2_p3,
                                R.string.ia_pe_2_p4,
                                R.string.ia_pe_2_p5,
                            ),
                    ),
                    InfoSection(AppIcons.Train, R.string.blocks_phase, R.string.info_phase_d),
                    InfoSection(AppIcons.Progression, R.string.blocks_progression, R.string.info_progression_d),
                    InfoSection(AppIcons.Calendar, R.string.info_program_week_t, R.string.info_program_week_d),
                    InfoSection(
                        AppIcons.Today,
                        R.string.ia_pe_3_t,
                        points =
                            listOf(
                                R.string.ia_pe_3_p1,
                                R.string.ia_pe_3_p2,
                                R.string.ia_pe_3_p3,
                                R.string.ia_pe_3_p4,
                            ),
                    ),
                    InfoSection(AppIcons.Sync, R.string.ia_pe_4_t, R.string.ia_pe_4_d),
                    InfoSection(AppIcons.ActiveRest, R.string.program_active_rest_day, R.string.info_program_rest_d),
                    InfoSection(AppIcons.Today, R.string.program_activate, R.string.info_program_activate_d),
                ),
            notices = listOf(InfoNotice(R.string.ia_pe_n1)),
        )

    val detail =
        ScreenInfo(
            R.string.info_screen_detail,
            AppIcons.Info,
            R.string.inf_de_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Info, R.string.info_detail_tags_t, R.string.info_detail_tags_d),
                    InfoSection(AppIcons.Favorite, R.string.info_favorites_t, R.string.info_detail_favorite_d),
                    InfoSection(AppIcons.Muscles, R.string.detail_muscles_equipment, R.string.info_detail_muscles_d),
                    InfoSection(AppIcons.Steps, R.string.detail_execution, R.string.info_detail_steps_d),
                    InfoSection(AppIcons.Tip, R.string.detail_cues, R.string.info_detail_cues_d),
                    InfoSection(AppIcons.Alternative, R.string.detail_alternatives, R.string.info_detail_related_d),
                ),
        )

    val ownExercise =
        ScreenInfo(
            R.string.info_screen_own,
            AppIcons.OwnExercise,
            R.string.inf_ow_s,
            sections =
                listOf(
                    InfoSection(AppIcons.Notes, R.string.form_section_basics, R.string.info_form_basics_d),
                    InfoSection(AppIcons.Train, R.string.form_section_type, R.string.info_form_type_d),
                    InfoSection(AppIcons.Muscles, R.string.detail_muscles_equipment, R.string.info_form_muscles_d),
                    InfoSection(AppIcons.OwnExercise, R.string.inf_ow_4_t, R.string.inf_ow_4_d),
                ),
            notices = listOf(InfoNotice(R.string.inf_ow_n1, warning = true)),
        )
}
