package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.clock.ui.ClockLabels
import com.abitusd.app.feature.progress.domain.ExerciseProgress

/** Records of one exercise, its curves and its ten best sets. */
@Composable
fun ProgressRecords(
    s: ProgressState,
    onSelect: (String) -> Unit,
) {
    val a = s.selected ?: return
    ExercisePicker(s, onSelect)
    val metric = ExerciseProgress.metricOf(a.metricType)
    val r = a.records
    val hasRecords = listOfNotNull(r.bestE1rm, r.maxLoadKg, r.maxReps, r.maxDurationS).isNotEmpty()
    if (hasRecords) {
        SectionCard(stringResource(R.string.progress_records), icon = AppIcons.Progression) {
            r.bestE1rm?.let { Line(stringResource(R.string.progress_record_e1rm, kg(it))) }
            r.maxLoadKg?.let { Line(stringResource(R.string.progress_record_load, kg(it))) }
            r.maxReps?.let { Line(stringResource(R.string.progress_record_reps, it)) }
            r.maxDurationS?.let {
                Line(stringResource(R.string.progress_record_time, ClockLabels.time(it * MS)))
            }
        }
    }
    ExerciseInsights(a)
    if (a.top.isNotEmpty()) {
        SectionCard(stringResource(R.string.progress_top), icon = AppIcons.History) {
            a.top.forEachIndexed { i, (set, score) ->
                val detail =
                    listOfNotNull(
                        set.loadKg?.let { kg(it) },
                        set.addedKg?.let { "+" + kg(it) },
                        set.reps?.let { "x $it" },
                    ).joinToString(" ")
                Line("${i + 1}. ${formatValue(metric, score)}  ($detail)")
            }
        }
    }
}

@Composable
private fun Line(text: String) = Text(text, style = AppTheme.typography.body)

private const val MS = 1000L
