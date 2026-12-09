package com.abitusd.app.feature.progress.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.chart.LineChart
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.clock.ui.ClockLabels
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric
import com.abitusd.app.feature.progress.domain.VerdictKind
import java.util.Locale

/** Exercise selector shared by the exercise and the records screens. */
@Composable
internal fun ExercisePicker(
    s: ProgressState,
    onSelect: (String) -> Unit,
) {
    val a = s.selected ?: return
    val options = s.trained.map { ChoiceOption(it.exerciseId, s.names[it.exerciseId].orEmpty()) }
    AppDropdown(stringResource(R.string.progress_exercise), options, a.exerciseId, { it?.let(onSelect) })
}

/** One exercise: its evolution chart and the verdict with the data behind it. */
@Composable
fun ProgressExercise(
    s: ProgressState,
    onSelect: (String) -> Unit,
) {
    val a = s.selected ?: return
    ExercisePicker(s, onSelect)
    val metric = ExerciseProgress.metricOf(a.metricType)
    if (a.points.isEmpty()) {
        AppCard {
            InlineEmpty(
                AppIcons.Progress,
                stringResource(R.string.progress_no_points),
                Modifier.padding(AppSpacing.md),
            )
        }
        return
    }
    SectionCard(stringResource(R.string.progress_evolution), icon = AppIcons.Progress) {
        LineChart(
            a.points.map { it.at to it.value },
            { formatValue(metric, it) },
            stringResource(R.string.progress_chart_desc, a.name, a.points.size),
        )
    }
    SectionCard(stringResource(verdictTitle(a.verdict.kind)), icon = AppIcons.Info) {
        Text(verdictLine(a), style = AppTheme.typography.body)
    }
}

private const val MS = 1000L

internal fun kg(v: Double) = String.format(Locale.getDefault(), "%.1f kg", v)

internal fun formatValue(
    metric: Metric,
    v: Double,
): String =
    when (metric) {
        Metric.E1RM -> kg(v)
        Metric.DURATION -> ClockLabels.time((v * MS).toLong())
        Metric.REPS -> v.toInt().toString()
    }

internal fun verdictTitle(kind: VerdictKind) =
    when (kind) {
        VerdictKind.PROGRESS -> R.string.progress_verdict_up
        VerdictKind.STABLE -> R.string.progress_verdict_stable
        VerdictKind.REGRESS -> R.string.progress_verdict_down
        VerdictKind.NO_DATA -> R.string.progress_verdict_none
    }

/** The verifiable sentence behind the verdict. */
@Composable
internal fun verdictLine(a: ExerciseAnalysis): String {
    val v = a.verdict
    if (v.kind == VerdictKind.NO_DATA) return stringResource(R.string.progress_verdict_none_detail, v.points)
    val metric = ExerciseProgress.metricOf(a.metricType)
    val pct = String.format(androidx.compose.ui.platform.LocalConfiguration.current.locales[0], "%+.1f", v.changePct4w)
    return stringResource(
        R.string.progress_verdict_detail,
        formatValue(metric, v.first),
        formatValue(metric, v.last),
        v.spanDays,
        pct,
        v.points,
    )
}
