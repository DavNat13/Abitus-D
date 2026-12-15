package com.abitusd.app.feature.progress.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.ProgressIcons
import kotlinx.serialization.Serializable

/** Screens opened from the cards of the Progreso front page; each one holds a single main block. */
@Serializable
enum class ProgressSection(
    @param:StringRes val title: Int,
    @param:StringRes val subtitle: Int,
    @param:DrawableRes val icon: Int,
) {
    SUMMARY(R.string.progress_tab_summary, R.string.pg_sec_summary_sub, ProgressIcons.Summary),
    EXERCISES(R.string.progress_tab_exercises, R.string.pg_sec_exercises_sub, ProgressIcons.Exercises),
    TRENDS(R.string.pg_sec_trends, R.string.pg_sec_trends_sub, ProgressIcons.Trends),
    RECORDS(R.string.progress_records, R.string.pg_sec_records_sub, ProgressIcons.Records),
    GOALS(R.string.goals_title, R.string.goals_sub, ProgressIcons.Goals),
    SKILLS(R.string.skills_title, R.string.skills_sub, AppIcons.Progression),
    HABITS(R.string.pg_sec_habits, R.string.pg_sec_habits_sub, ProgressIcons.Habits),
    LOAD(R.string.pg_sec_load, R.string.pg_sec_load_sub, ProgressIcons.Load),
    HISTORY(R.string.workout_history, R.string.pg_sec_history_sub, ProgressIcons.History),
    BODY(R.string.progress_tab_body, R.string.pg_sec_body_sub, ProgressIcons.Body),
    BALANCE(R.string.pg_sec_balance, R.string.pg_sec_balance_sub, ProgressIcons.Balance),
    MEASURES(R.string.progress_tab_measures, R.string.pg_sec_measures_sub, ProgressIcons.Measures),
    ASSESS(R.string.assess_title, R.string.pg_sec_assess_sub, ProgressIcons.Assessments),
}

/** Where a card or a link leads: a screen, optionally one exercise, optionally the comparison open. */
@Serializable
data class ProgressTarget(
    val section: ProgressSection,
    val exerciseId: String? = null,
    val compare: Boolean = false,
)
