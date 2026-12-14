package com.abitusd.app.feature.progress.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.progress.ui.EvaluationsTab
import com.abitusd.app.feature.progress.ui.GoalsTab
import com.abitusd.app.feature.progress.ui.ProgressExercise
import com.abitusd.app.feature.progress.ui.ProgressRecords
import com.abitusd.app.feature.progress.ui.ProgressState
import com.abitusd.app.feature.progress.ui.ProgressSummary
import com.abitusd.app.feature.progress.ui.ProgressTrends
import com.abitusd.app.feature.progress.ui.ProgressViewModel
import com.abitusd.app.feature.progress.ui.home.ProgressSection
import com.abitusd.app.feature.progress.ui.home.ProgressTarget

/**
 * Screens that read the analysis of the exercises. Without any trained exercise one empty state
 * with a way to start replaces them; the period summary only needs the weekly totals.
 */
@Composable
internal fun AnalysisSection(
    target: ProgressTarget,
    actions: ProgressActions,
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val unit by viewModel.periodUnit.collectAsStateWithLifecycle()
    LaunchedEffect(target.exerciseId) { target.exerciseId?.let(viewModel::select) }
    when {
        s.loading -> {
            Unit
        }

        target.section == ProgressSection.SUMMARY -> {
            ProgressSummary(s, unit, viewModel::setUnit, target.compare)
        }

        s.trained.isEmpty() -> {
            EmptyState(
                AppIcons.Progress,
                stringResource(R.string.progress_empty_body),
                actionLabel = stringResource(R.string.pg_go_train),
                onAction = actions.onTrain,
            )
        }

        else -> {
            AnalysisContent(target, s, viewModel, actions)
        }
    }
}

@Composable
private fun AnalysisContent(
    target: ProgressTarget,
    s: ProgressState,
    viewModel: ProgressViewModel,
    actions: ProgressActions,
) {
    when (target.section) {
        ProgressSection.EXERCISES -> {
            ProgressExercise(s, viewModel::select)
        }

        ProgressSection.RECORDS -> {
            ProgressRecords(s, viewModel::select)
        }

        ProgressSection.TRENDS -> {
            ProgressTrends(s, viewModel::isStagnant) { actions.onOpen(ProgressTarget(ProgressSection.EXERCISES, it)) }
        }

        ProgressSection.GOALS -> {
            GoalsTab(s)
        }

        else -> {
            EvaluationsTab(s)
        }
    }
}
