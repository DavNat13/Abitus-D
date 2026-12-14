package com.abitusd.app.feature.train.ui.routines

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.component.RailAction
import com.abitusd.app.feature.data.ui.RoutineFileActions

/** Round actions of a saved routine; deleting lives in the top menu. */
@Composable
internal fun RoutineActions(
    routineId: String,
    archived: Boolean,
    viewModel: RoutineEditorViewModel,
) {
    val copySuffix = stringResource(R.string.routine_copy_suffix)
    val archivedText = stringResource(R.string.routine_archived_notice)
    val undo = stringResource(R.string.notice_undo)
    val duplicate =
        RailAction(stringResource(R.string.routine_duplicate), R.drawable.ic_content_copy, onClick = {
            viewModel.run(RoutineAction.DUPLICATE, copySuffix)
        })
    val archive =
        RailAction(
            stringResource(if (archived) R.string.routine_unarchive else R.string.routine_archive),
            if (archived) R.drawable.ic_unarchive else R.drawable.ic_archive,
            onClick = {
                // Archiving only hides the routine, so it is undone from a notice instead of a dialog.
                if (!archived) Notices.show(Notice(archivedText, undo, viewModel.undoArchive()))
                viewModel.run(RoutineAction.ARCHIVE)
            },
        )
    RoutineFileActions(routineId, listOf(duplicate, archive))
}
