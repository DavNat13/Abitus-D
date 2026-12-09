package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.BodyTrends
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric

/** Indices, relative strength and periodic assessments (11c), each with the data behind it. */
@Composable
fun EvaluationsTab(
    analyses: ProgressState,
    vm: MeasurementsViewModel = hiltViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    IndicesCard(s)
    RelativeStrengthCard(analyses, s.weights.lastOrNull()?.value)
    AssessmentCard(analyses)
}

@Composable
private fun IndicesCard(s: MeasurementsState) {
    val f = fmt()
    val latest = s.weights.lastOrNull()?.value
    val h = s.heightM
    SectionCard(stringResource(R.string.measure_indices), icon = AppIcons.Info) {
        if (h == null || latest == null) {
            Hint(R.string.measure_indices_missing)
        } else {
            BodyTrends.bmi(latest, h)?.let {
                Text(stringResource(R.string.measure_bmi, f(it, 1)), style = AppTheme.typography.body)
            }
            val waist = s.rows.lastOrNull { it.waistM != null }?.waistM
            waist
                ?.let {
                    BodyTrends.waistToHeight(it, h)
                }?.let { Text(stringResource(R.string.measure_whtr, f(it, 2)), style = AppTheme.typography.body) }
        }
        Hint(R.string.measure_indices_limits)
    }
}

@Composable
private fun RelativeStrengthCard(
    analyses: ProgressState,
    weight: Double?,
) {
    val f = fmt()
    val rows =
        analyses.analyses.filter {
            it.records.bestE1rm != null &&
                ExerciseProgress.metricOf(it.metricType) == Metric.E1RM
        }
    SectionCard(stringResource(R.string.measure_relative), icon = AppIcons.Weight) {
        if (weight == null || rows.isEmpty()) {
            Hint(R.string.measure_relative_empty)
        } else {
            rows.take(TOP).forEach { a ->
                BodyTrends.relativeStrength(a.records.bestE1rm ?: 0.0, weight)?.let {
                    Text(
                        stringResource(R.string.measure_relative_row, a.name, f(it, 2)),
                        style = AppTheme.typography.body,
                    )
                }
            }
        }
    }
}

private const val TOP = 8
