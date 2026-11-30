package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.PeriodUnit
import com.abitusd.app.feature.progress.domain.VerdictKind

/** Weekly figures and actionable exercise cards, with the evidence behind every verdict. */
@Composable
fun ProgressSummary(
    s: ProgressState,
    isStagnant: (ExerciseAnalysis) -> Boolean,
    unit: PeriodUnit,
    onUnit: (PeriodUnit) -> Unit,
    onOpen: (String) -> Unit,
) {
    var comparing by rememberSaveable { mutableStateOf(false) }
    // Weekly or monthly summary, and the comparison of any two periods (phase 6b).
    val title = stringResource(if (unit == PeriodUnit.WEEK) R.string.summary_this_week else R.string.summary_this_month)
    SectionTitle(title, actionLabel = stringResource(R.string.compare_open), onAction = { comparing = true })
    val units =
        listOf(
            ChoiceOption(PeriodUnit.WEEK, stringResource(R.string.summary_this_week)),
            ChoiceOption(PeriodUnit.MONTH, stringResource(R.string.summary_this_month)),
        )
    AppDropdown(stringResource(R.string.summary_period), units, unit, { it?.let(onUnit) })
    ProgressMetrics(s.thisWeek, s.lastWeek)
    HabitsCard()
    LoadCard()
    if (comparing) CompareSheet({ comparing = false })
    val up = s.analyses.filter { it.verdict.kind == VerdictKind.PROGRESS }
    SectionTitle(stringResource(R.string.progress_improving))
    if (up.isEmpty()) InlineEmpty(AppIcons.Progression, stringResource(R.string.progress_improving_none))
    up.forEach { AnalysisCard(it, AppIcons.Progression, onOpen) }
    val stuck = s.analyses.filter(isStagnant)
    SectionTitle(stringResource(R.string.progress_stagnant))
    if (stuck.isEmpty()) InlineEmpty(AppIcons.Regression, stringResource(R.string.progress_stagnant_none))
    stuck.forEach { AnalysisCard(it, AppIcons.Regression, onOpen) }
}

@Composable
private fun AnalysisCard(
    a: ExerciseAnalysis,
    icon: Int,
    onOpen: (String) -> Unit,
) {
    ListItemCard(a.name, { onOpen(a.exerciseId) }, icon = icon)
    InfoPill(stringResource(verdictTitle(a.verdict.kind)), emphasized = a.verdict.kind == VerdictKind.PROGRESS)
    Text(verdictLine(a), style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
}

@Composable
internal fun Hint(text: Int) {
    Text(stringResource(text), style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
}
