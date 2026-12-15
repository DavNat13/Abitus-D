package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChipGroup
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.GoalPlan
import com.abitusd.app.feature.progress.domain.Metric
import java.time.LocalDate

/** New goal: exercise, target and weeks. The starting mark is the one already logged. */
// A form: each branch is one field or its hint.
@Suppress("CyclomaticComplexMethod")
@Composable
internal fun GoalSheet(
    trained: List<ExerciseAnalysis>,
    onDismiss: () -> Unit,
    onSave: (exerciseId: String, start: Double, target: Double, weeks: Int) -> Unit,
) {
    var id by rememberSaveable { mutableStateOf(trained.firstOrNull()?.exerciseId) }
    var target by rememberSaveable { mutableStateOf<Double?>(null) }
    var weeks by rememberSaveable { mutableIntStateOf(DEFAULT_WEEKS) }
    val chosen = trained.firstOrNull { it.exerciseId == id }
    val metric = chosen?.let { ExerciseProgress.metricOf(it.metricType) } ?: Metric.E1RM
    val today = LocalDate.now()
    val start =
        chosen?.let {
            GoalPlan.progress(0.0, 1.0, today, today.plusDays(1), it.points, today).current
        }
    val valid = start != null && (target ?: 0.0) > start && (target ?: 0.0) <= MAX_TARGET
    AppBottomSheet(
        stringResource(R.string.goals_new),
        onDismiss,
        AppIcons.CheckCircle,
        footer = {
            AppButton(stringResource(R.string.goals_save), {
                val c = chosen
                val t = target
                if (c != null && start != null && t != null) onSave(c.exerciseId, start, t, weeks)
            }, enabled = valid)
        },
    ) {
        val options = trained.map { ChoiceOption(it.exerciseId, it.name) }
        AppDropdown(stringResource(R.string.progress_exercise), options, id, {
            id = it
            target = null
        })
        if (start == null) {
            Note(stringResource(R.string.progress_empty_body))
            return@AppBottomSheet
        }
        Note(stringResource(R.string.goals_now, formatValue(metric, start)))
        val label =
            when (metric) {
                Metric.E1RM -> R.string.goals_target_kg
                Metric.REPS -> R.string.goals_target_reps
                Metric.DURATION -> R.string.goals_target_seconds
            }
        NumberField(target, stringResource(label), { target = it.toDoubleOrNull() }, decimal = true)
        Note(stringResource(R.string.goals_weeks))
        ChipGroup(WEEKS.map { ChoiceOption(it, it.toString()) }, { it == weeks }, { weeks = it })
        val wanted = target
        if (wanted != null && wanted <= start) {
            Note(stringResource(R.string.goals_above_now))
        } else if (wanted != null && GoalPlan.isHardPace(start, wanted, weeks)) {
            Note(stringResource(R.string.goals_hard_pace))
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(text, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
}

private val WEEKS = listOf(4, 8, 12, 16, 24)
private const val DEFAULT_WEEKS = 12
private const val MAX_TARGET = 100_000.0
