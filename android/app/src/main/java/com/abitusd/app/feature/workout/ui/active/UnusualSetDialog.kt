package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.feature.workout.domain.UnusualSet
import com.abitusd.app.feature.workout.domain.UnusualValue
import java.text.NumberFormat

/** Says why the value looks wrong; keeping it is one tap and nothing changes on its own. */
@Composable
internal fun UnusualSetDialog(
    set: SetEntity,
    earlier: List<SetEntity>,
    onKeep: () -> Unit,
    onDismiss: () -> Unit,
) {
    val number = NumberFormat.getNumberInstance()
    val message =
        when (val value = UnusualSet.check(set, earlier) ?: return) {
            is UnusualValue.Load -> {
                stringResource(R.string.unusual_load, number.format(value.kg), number.format(value.bestKg))
            }

            is UnusualValue.Reps -> {
                stringResource(R.string.unusual_reps, value.reps, value.best)
            }
        }
    ConfirmDialog(
        title = stringResource(R.string.unusual_title),
        message = message,
        confirmLabel = stringResource(R.string.unusual_keep),
        dismissLabel = stringResource(R.string.unusual_fix),
        onConfirm = onKeep,
        onDismiss = onDismiss,
        destructive = false,
    )
}
