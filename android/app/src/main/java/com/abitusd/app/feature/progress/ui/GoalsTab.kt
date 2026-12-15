package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The dated goals with their progress, and the sheet to add one. */
@Composable
internal fun GoalsTab(
    s: ProgressState,
    viewModel: GoalsViewModel = hiltViewModel(),
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    var adding by rememberSaveable { mutableStateOf(false) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    if (goals.isEmpty()) {
        EmptyState(AppIcons.CheckCircle, stringResource(R.string.goals_empty))
    }
    goals.forEach { goal ->
        val analysis = s.analyses.firstOrNull { it.exerciseId == goal.exerciseId }
        GoalCard(goal, analysis, s.names[goal.exerciseId].orEmpty()) {
            removing = goal.id
        }
    }
    AppButton(stringResource(R.string.goals_new), { adding = true }, icon = AppIcons.Add)
    Text(
        stringResource(R.string.goals_note),
        style = AppTheme.typography.caption,
        color = AppTheme.colors.textSecondary,
    )
    if (adding) {
        GoalSheet(s.analyses.filter { it.points.isNotEmpty() }, { adding = false }) { id, start, target, weeks ->
            viewModel.add(id, start, target, weeks)
            adding = false
        }
    }
    goals.firstOrNull { it.id == removing }?.let { goal ->
        ConfirmDialog(
            stringResource(R.string.goals_remove_title),
            stringResource(R.string.goals_remove_body),
            stringResource(R.string.goals_remove),
            stringResource(R.string.common_cancel),
            {
                viewModel.remove(goal)
                removing = null
            },
            { removing = null },
        )
    }
}
