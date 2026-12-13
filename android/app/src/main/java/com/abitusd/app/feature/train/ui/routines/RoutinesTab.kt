package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.SectionHeader
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.PlanIcons
import com.abitusd.app.core.designsystem.motion.staggeredEnter
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The routines by folder, archived ones last; the Rutinas screen of Entrenar. */
@Composable
fun RoutinesTab(
    onOpenRoutine: (String?) -> Unit,
    onTrain: (String) -> Unit,
    onTemplates: () -> Unit,
    header: LazyListScope.() -> Unit = {},
    viewModel: RoutinesViewModel = hiltViewModel(),
) {
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    val noFolder = stringResource(R.string.train_no_folder)
    val archivedLabel = stringResource(R.string.train_archived)
    val groups =
        remember(routines, archivedLabel, noFolder) {
            routines.groupBy { if (it.archived) archivedLabel else it.folder.ifBlank { noFolder } }
        }
    LazyColumn(
        contentPadding =
            PaddingValues(
                start = AppSpacing.screenMargin,
                end = AppSpacing.screenMargin,
                bottom = AppSpacing.xl,
            ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        header()
        item {
            ButtonRow(
                first = {
                    AppButton(stringResource(R.string.train_new_routine), {
                        onOpenRoutine(null)
                    }, it, AppButtonStyle.Tonal, icon = AppIcons.Add)
                },
                second = {
                    AppButton(
                        stringResource(R.string.train_templates),
                        onTemplates,
                        it,
                        AppButtonStyle.Tonal,
                        icon = PlanIcons.Templates,
                    )
                },
            )
        }
        if (routines.isEmpty()) item { EmptyState(AppIcons.Train, stringResource(R.string.train_no_routines)) }
        groups.forEach { (folder, list) ->
            item(key = "folder-$folder") { SectionHeader(folder) }
            itemsIndexed(list, key = { _, r -> r.id }) { index, routine ->
                ListItemCard(
                    title = routine.name,
                    onClick = { chosen = routine.id },
                    modifier = Modifier.staggeredEnter(index),
                    icon = if (routine.archived) AppIcons.Archive else AppIcons.Train,
                    meta =
                        routine.notes
                            .lineSequence()
                            .firstOrNull()
                            ?.takeIf { it.isNotBlank() },
                    muted = routine.archived,
                )
            }
        }
    }
    routines.firstOrNull { it.id == chosen }?.let { routine ->
        TrainOrEditSheet(routine.name, {
            chosen = null
            onTrain(routine.id)
        }, {
            chosen = null
            onOpenRoutine(routine.id)
        }) { chosen = null }
    }
}

/** What to do with the tapped routine. */
@Composable
private fun TrainOrEditSheet(
    name: String,
    onTrain: () -> Unit,
    onEdit: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(name, onDismiss) {
        AppButton(stringResource(R.string.routine_train), onTrain, icon = AppIcons.Start)
        AppButton(stringResource(R.string.routine_edit), onEdit, style = AppButtonStyle.Secondary, icon = AppIcons.Edit)
    }
}

/** Secondary hint line used by the train tabs. */
@Composable
fun Hint(text: String) {
    Text(
        text,
        style = AppTheme.typography.body,
        color = AppTheme.colors.textSecondary,
        modifier = Modifier.padding(AppSpacing.xs),
    )
}
