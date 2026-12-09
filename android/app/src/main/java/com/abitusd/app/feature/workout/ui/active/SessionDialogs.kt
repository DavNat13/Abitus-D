package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ChoiceDialog
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.DialogChoice
import com.abitusd.app.feature.workout.domain.FinishCheck

/**
 * Back in the session (19e, E2): it keeps running and is resumed from Train or the bar of the
 * activity in progress. A session without any set done can also be discarded from here.
 */
@Composable
internal fun LeaveSessionDialog(
    canDiscard: Boolean,
    onLeave: () -> Unit,
    onDiscard: () -> Unit,
    onDismiss: () -> Unit,
) {
    val title = stringResource(R.string.leave_session_title)
    val stay = stringResource(R.string.leave_stay)
    val leave = stringResource(R.string.leave_exit)
    if (canDiscard) {
        ChoiceDialog(
            title,
            stringResource(R.string.leave_session_empty),
            listOf(
                DialogChoice(stringResource(R.string.leave_discard), destructive = true, onClick = onDiscard),
                DialogChoice(leave, onClick = onLeave),
                DialogChoice(stay) {},
            ),
            onDismiss,
        )
    } else {
        ConfirmDialog(title, stringResource(R.string.leave_session_text), leave, stay, onLeave, onDismiss, false)
    }
}

/** Finish asks once: how many sets are pending, or the sets done and the time when all are done. */
@Composable
internal fun FinishSessionDialog(
    check: FinishCheck,
    elapsed: String,
    onFinish: () -> Unit,
    onDismiss: () -> Unit,
) {
    val message =
        if (check.incomplete) {
            pluralStringResource(R.plurals.finish_pending, check.pending, check.pending)
        } else {
            stringResource(R.string.finish_done, check.done, elapsed)
        }
    ConfirmDialog(
        title = stringResource(R.string.finish_title),
        message = message,
        confirmLabel = stringResource(if (check.incomplete) R.string.finish_anyway else R.string.workout_finish),
        dismissLabel = stringResource(R.string.finish_keep),
        onConfirm = onFinish,
        onDismiss = onDismiss,
        destructive = check.incomplete,
    )
}

/** Removing an exercise drops its sets; it warns when the session would be left empty. */
@Composable
internal fun RemoveExerciseDialog(
    block: ExerciseBlock,
    last: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val parts =
        listOfNotNull(
            stringResource(R.string.exercise_remove_text),
            block.done.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.exercise_remove_done, it, it) },
            stringResource(R.string.exercise_remove_last).takeIf { last },
        )
    ConfirmDialog(
        title = stringResource(R.string.exercise_remove_title, block.name),
        message = parts.joinToString(" "),
        confirmLabel = stringResource(R.string.exercise_remove_confirm),
        dismissLabel = stringResource(R.string.common_cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

/** A done set or one with values asks before going; the others go with Undo. */
@Composable
internal fun RemoveSetDialog(
    number: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) = ConfirmDialog(
    title = stringResource(R.string.remove_set_title, number),
    message = stringResource(R.string.remove_set_text),
    confirmLabel = stringResource(R.string.remove_set_confirm),
    dismissLabel = stringResource(R.string.common_cancel),
    onConfirm = onConfirm,
    onDismiss = onDismiss,
)

/** Swapping with sets done says what happens to them (they keep the original exercise). */
@Composable
internal fun SwapDialog(
    done: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) = ConfirmDialog(
    title = stringResource(R.string.swap_title),
    message = pluralStringResource(R.plurals.swap_text, done, done),
    confirmLabel = stringResource(R.string.swap_confirm),
    dismissLabel = stringResource(R.string.common_cancel),
    onConfirm = onConfirm,
    onDismiss = onDismiss,
    destructive = false,
)
