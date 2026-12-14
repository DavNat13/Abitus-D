package com.abitusd.app.feature.train.ui.routines

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.component.SectionHeader
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.component.rememberLeaveGuard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.library.ui.list.LibraryScreen
import com.abitusd.app.feature.progress.ui.body.BodyViewModel
import com.abitusd.app.feature.train.domain.WeeklyPlan
import com.abitusd.app.feature.train.ui.EditorInfo

@Composable
fun RoutineEditorScreen(
    routineId: String?,
    onBack: () -> Unit,
    onCreateExercise: () -> Unit,
    onTrain: (String) -> Unit,
    viewModel: RoutineEditorViewModel =
        hiltViewModel<RoutineEditorViewModel, RoutineEditorViewModel.Factory>(
            key = routineId ?: "new",
            creationCallback = { it.create(routineId) },
        ),
    body: BodyViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val female by body.female.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(viewModel) { viewModel.done.collect { train -> if (train == null) onBack() else onTrain(train) } }
    val leave = rememberLeaveGuard(s.changed, onBack)
    DraftKeeper(viewModel, s)
    if (s.picking) {
        // Back closes the picker first; the editor and its draft stay as they were.
        BackHandler { viewModel.setPicking(false) }
        Box(Modifier.fillMaxSize().background(AppTheme.colors.background).navigationBarsPadding()) {
            LibraryScreen(onOpenExercise = viewModel::addExercise, onCreateExercise = onCreateExercise)
        }
        return
    }
    val title = if (s.isNew) R.string.routine_title_new else R.string.routine_title_edit
    val delete = MenuAction(stringResource(R.string.routine_delete), AppIcons.Delete, true) { confirmDelete = true }
    val more = stringResource(R.string.common_more_actions)
    val sets = s.items.sumOf { it.targetSets ?: 0 }
    FormScreen(title = stringResource(title), onBack = leave, info = {
        InfoButton(EditorInfo.routine)
        if (!s.isNew) OverflowMenu(more, listOf(delete))
    }, bottomBar = { SaveBar(viewModel) }) {
        RoutineHeaderCard(s.routine, s.items.size, sets, viewModel::editRoutine)
        TrainingDaysCard(
            s.routine.weekdays,
            { day -> viewModel.editRoutine { it.copy(weekdays = WeeklyPlan.toggle(it.weekdays, day)) } },
            if (s.isNew) null else { date -> viewModel.scheduleOn(date) },
        )
        SectionHeader(stringResource(R.string.routine_exercises))
        PlannedExerciseList(s, viewModel)
        AppButton(stringResource(R.string.routine_add_exercise), {
            viewModel.setPicking(true)
        }, style = AppButtonStyle.Tonal, icon = AppIcons.Add)
        if (s.volume.isNotEmpty()) VolumeRowButton(s.volume, sets, female)
        s.error?.let { StatusBanner(stringResource(it), StatusKind.Error) }
        if (!s.isNew) RoutineActions(s.routine.id, s.routine.archived, viewModel)
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.routine_delete_title),
            message = stringResource(R.string.routine_delete_text),
            confirmLabel = stringResource(R.string.routine_delete),
            dismissLabel = stringResource(R.string.detail_cancel),
            onConfirm = { viewModel.run(RoutineAction.DELETE) },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** Save and train stay in reach however long the routine is. */
@Composable
private fun SaveBar(viewModel: RoutineEditorViewModel) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
            .padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        AppButton(
            stringResource(R.string.routine_save),
            { viewModel.save() },
            Modifier.weight(1f),
            AppButtonStyle.Secondary,
            icon = AppIcons.Check,
        )
        AppButton(
            stringResource(R.string.routine_train),
            { viewModel.save(train = true) },
            Modifier.weight(1f),
            icon = AppIcons.Start,
        )
    }
}
