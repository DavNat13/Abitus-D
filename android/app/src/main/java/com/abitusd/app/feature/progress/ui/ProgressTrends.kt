package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.VerdictKind

/** Exercises that improve and exercises without progress, each with the evidence behind its verdict. */
@Composable
fun ProgressTrends(
    s: ProgressState,
    isStagnant: (ExerciseAnalysis) -> Boolean,
    onOpen: (String) -> Unit,
) {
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
