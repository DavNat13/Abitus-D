package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.Metric
import com.abitusd.app.feature.progress.domain.SkillStep

/** Where each progression stands, with the data behind the suggestion. */
@Composable
internal fun SkillsTab(viewModel: SkillsViewModel = hiltViewModel()) {
    val skills by viewModel.state.collectAsStateWithLifecycle()
    val list = skills ?: return
    if (list.isEmpty()) {
        EmptyState(AppIcons.Progression, stringResource(R.string.skills_empty))
        return
    }
    list.forEach { SkillCard(it) }
    Text(
        stringResource(R.string.skills_note, SkillStep.SETS, SkillStep.REPS, SkillStep.SECONDS),
        style = AppTheme.typography.caption,
        color = AppTheme.colors.textSecondary,
    )
}

@Composable
private fun SkillCard(skill: Skill) {
    val colors = AppTheme.colors
    val time = skill.metric == Metric.DURATION
    val mark = if (time) SkillStep.SECONDS else SkillStep.REPS
    SectionCard(skill.name, icon = AppIcons.Progression) {
        InfoPill(
            if (skill.state.ready) {
                stringResource(R.string.skills_ready)
            } else {
                stringResource(R.string.skills_so_far, skill.state.done, SkillStep.SETS, mark)
            },
            emphasized = skill.state.ready,
        )
        val best = if (time) R.string.skills_best_seconds else R.string.skills_best_reps
        Text(stringResource(best, skill.state.best), style = AppTheme.typography.body, color = colors.textSecondary)
        Text(
            stringResource(R.string.skills_next, listed(skill.harder)),
            style = AppTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        if (skill.easier.isNotEmpty()) {
            Text(
                stringResource(R.string.skills_easier, listed(skill.easier)),
                style = AppTheme.typography.body,
                color = colors.textSecondary,
            )
        }
    }
}

private fun listed(names: List<String>) = names.joinToString(", ", limit = SHOWN, truncated = "...")

private const val SHOWN = 4
