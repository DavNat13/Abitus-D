package com.abitusd.app.feature.progress.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.BodyTrends
import com.abitusd.app.feature.progress.ui.GoalsViewModel
import com.abitusd.app.feature.progress.ui.HabitsViewModel
import com.abitusd.app.feature.progress.ui.LoadViewModel
import com.abitusd.app.feature.progress.ui.MeasurementsViewModel
import com.abitusd.app.feature.progress.ui.ProgressState
import com.abitusd.app.feature.progress.ui.SkillsViewModel
import com.abitusd.app.feature.progress.ui.body.BodyViewModel
import com.abitusd.app.feature.progress.ui.kg
import com.abitusd.app.feature.workout.ui.history.HistoryViewModel

/** The live figure under each card of "Todo el progreso", read from the same sources as the screens. */
@Composable
internal fun progressMetas(
    s: ProgressState,
    isStagnant: (ExerciseAnalysis) -> Boolean,
): Map<ProgressSection, String> = trainingMetas(s, isStagnant) + bodyMetas() + measureMetas()

@Composable
private fun trainingMetas(
    s: ProgressState,
    isStagnant: (ExerciseAnalysis) -> Boolean,
): Map<ProgressSection, String> {
    val habits by hiltViewModel<HabitsViewModel>().state.collectAsStateWithLifecycle()
    val load by hiltViewModel<LoadViewModel>().state.collectAsStateWithLifecycle()
    val history by hiltViewModel<HistoryViewModel>().items.collectAsStateWithLifecycle()
    val goals by hiltViewModel<GoalsViewModel>().goals.collectAsStateWithLifecycle()
    val skills by hiltViewModel<SkillsViewModel>().state.collectAsStateWithLifecycle()
    val ready = skills?.count { it.state.ready } ?: 0
    val sessions = s.thisWeek?.sessions ?: 0
    val record = ProgressHomeFacts.bestRecord(s.analyses)
    val percent = load.planWeek.percent
    return mapOf(
        ProgressSection.SUMMARY to
            if (sessions > 0) {
                pluralStringResource(R.plurals.pg_tile_week, sessions, sessions)
            } else {
                stringResource(R.string.pg_tile_week_none)
            },
        ProgressSection.EXERCISES to count(R.plurals.pg_tile_exercises, s.trained.size),
        ProgressSection.TRENDS to
            stringResource(
                R.string.pg_tile_trends,
                ProgressHomeFacts.improving(s.analyses),
                ProgressHomeFacts.stagnant(s.analyses, isStagnant),
            ),
        ProgressSection.RECORDS to
            (
                record?.let { stringResource(R.string.pg_tile_records, it.name, kg(it.records.bestE1rm ?: 0.0)) }
                    ?: stringResource(R.string.pg_tile_records_none)
            ),
        ProgressSection.GOALS to
            if (goals.isEmpty()) stringResource(R.string.goals_tile_none) else count(R.plurals.goals_tile, goals.size),
        ProgressSection.SKILLS to
            if (ready == 0) {
                stringResource(R.string.skills_tile_none)
            } else {
                pluralStringResource(R.plurals.skills_tile, ready, ready)
            },
        ProgressSection.HABITS to
            (
                habits.streaks?.let { stringResource(R.string.pg_tile_habits, it.thisWeek, it.goal) }
                    ?: stringResource(R.string.pg_tile_habits_none)
            ),
        ProgressSection.LOAD to
            (
                percent?.let { stringResource(R.string.pg_tile_load, it) }
                    ?: stringResource(R.string.pg_tile_load_none)
            ),
        ProgressSection.HISTORY to count(R.plurals.pg_tile_history, history.size),
    )
}

@Composable
private fun bodyMetas(): Map<ProgressSection, String> {
    val body by hiltViewModel<BodyViewModel>().state.collectAsStateWithLifecycle()
    val low = ProgressHomeFacts.lowMuscles(body.byKey, body.minSets)
    val alerts = ProgressHomeFacts.balanceAlerts(body.byKey)
    return mapOf(
        ProgressSection.BODY to
            when {
                ProgressHomeFacts.trainedMuscles(body.byKey) == 0 -> stringResource(R.string.pg_tile_body_none)
                low == 0 -> stringResource(R.string.pg_tile_body_ok)
                else -> pluralStringResource(R.plurals.pg_tile_body, low, low)
            },
        ProgressSection.BALANCE to
            if (alerts == 0) {
                stringResource(R.string.pg_tile_balance_ok)
            } else {
                pluralStringResource(R.plurals.pg_tile_balance, alerts, alerts)
            },
    )
}

@Composable
private fun measureMetas(): Map<ProgressSection, String> {
    val measures by hiltViewModel<MeasurementsViewModel>().state.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]
    val weight = measures.weights.lastOrNull()?.value
    val bmi = weight?.let { w -> measures.heightM?.let { BodyTrends.bmi(w, it) } }
    return mapOf(
        ProgressSection.MEASURES to
            (
                weight?.let { stringResource(R.string.pg_tile_measures, kg(it)) }
                    ?: stringResource(R.string.pg_tile_measures_none)
            ),
        ProgressSection.ASSESS to
            (
                bmi?.let { stringResource(R.string.pg_tile_assess, String.format(locale, "%.1f", it)) }
                    ?: stringResource(R.string.pg_tile_assess_none)
            ),
    )
}

/** "N things", or "no data yet" when there are none. */
@Composable
private fun count(
    plural: Int,
    n: Int,
): String = if (n == 0) stringResource(R.string.pg_tile_no_data) else pluralStringResource(plural, n, n)
