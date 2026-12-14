package com.abitusd.app.feature.progress.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.database.progress.GoalEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.GoalPlan
import com.abitusd.app.feature.progress.domain.GoalStatus
import com.abitusd.app.feature.progress.domain.Metric
import java.time.LocalDate

/** One goal: where it stands, what was expected by today and what is left per week. */
@Composable
internal fun GoalCard(
    goal: GoalEntity,
    analysis: ExerciseAnalysis?,
    name: String,
    onRemove: () -> Unit,
) {
    val colors = AppTheme.colors
    val metric = analysis?.let { ExerciseProgress.metricOf(it.metricType) } ?: Metric.E1RM
    val due = LocalDate.parse(goal.dueOn)
    val p =
        GoalPlan.progress(
            goal.startValue,
            goal.target,
            LocalDate.parse(goal.startedOn),
            due,
            analysis?.points.orEmpty(),
            LocalDate.now(),
        )
    SectionCard(name, icon = AppIcons.CheckCircle) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.goals_values, formatValue(metric, p.current), formatValue(metric, goal.target)),
                Modifier.weight(1f),
                style = AppTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            InfoPill(stringResource(statusLabel(p.status)), emphasized = p.status != GoalStatus.BEHIND)
        }
        Box(Modifier.fillMaxWidth().height(BAR.dp).clip(AppShapes.pill).background(colors.surfaceSoft)) {
            Box(Modifier.fillMaxWidth(p.fraction).fillMaxHeight().background(colors.primary))
        }
        Text(
            stringResource(R.string.goals_due, dayLabel(due)) + " " +
                pluralStringResource(R.plurals.goals_weeks_left, p.weeksLeft, p.weeksLeft),
            style = AppTheme.typography.body,
            color = colors.textSecondary,
        )
        if (p.status == GoalStatus.ON_TRACK || p.status == GoalStatus.BEHIND) {
            Text(
                stringResource(R.string.goals_pace, formatValue(metric, p.expected), rate(metric, p.perWeek)),
                style = AppTheme.typography.body,
                color = colors.textSecondary,
            )
        }
        AppButton(stringResource(R.string.goals_remove), onRemove, style = AppButtonStyle.Text)
    }
}

/** A weekly rise is often a fraction of a repetition, so it keeps one decimal. */
@Composable
private fun rate(
    metric: Metric,
    value: Double,
): String =
    when (metric) {
        Metric.E1RM -> kg(value)
        Metric.REPS -> stringResource(R.string.goals_rate_reps, value)
        Metric.DURATION -> stringResource(R.string.goals_rate_seconds, value)
    }

private fun statusLabel(status: GoalStatus) =
    when (status) {
        GoalStatus.ON_TRACK -> R.string.goals_on_track
        GoalStatus.BEHIND -> R.string.goals_behind
        GoalStatus.ACHIEVED -> R.string.goals_achieved
        GoalStatus.EXPIRED -> R.string.goals_expired
    }

private const val BAR = 10
