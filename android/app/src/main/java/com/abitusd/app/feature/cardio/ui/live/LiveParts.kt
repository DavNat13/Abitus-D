package com.abitusd.app.feature.cardio.ui.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing

/** What the live screen is asking before doing it. */
enum class LiveQuestion { FINISH, LEAVE, DISCARD }

/** Signal and pause state on top of the map. */
@Composable
internal fun LiveStatus(
    waiting: Boolean,
    paused: Boolean,
    autoPaused: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        if (waiting) InfoPill(stringResource(R.string.ready_signal_searching), emphasized = true)
        if (paused) InfoPill(stringResource(R.string.cardio_paused), emphasized = true)
        if (autoPaused) InfoPill(stringResource(R.string.cardio_auto_paused), emphasized = true)
    }
}

@Composable
internal fun LiveControls(
    paused: Boolean,
    onPause: () -> Unit,
    onFinish: () -> Unit,
) {
    Box(Modifier.padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.sm)) {
        ButtonRow(first = {
            AppButton(
                stringResource(if (paused) R.string.clock_resume else R.string.clock_pause),
                onPause,
                it,
                AppButtonStyle.Tonal,
                icon = if (paused) AppIcons.Start else AppIcons.Pause,
            )
        }, second = {
            AppButton(stringResource(R.string.cardio_finish), onFinish, it, icon = AppIcons.Finish)
        })
    }
}

@Composable
internal fun LiveDialog(
    question: LiveQuestion,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val (title, message, confirm) =
        when (question) {
            LiveQuestion.FINISH -> {
                Triple(R.string.cardio_finish_title, R.string.cardio_finish_message, R.string.cardio_finish)
            }

            LiveQuestion.LEAVE -> {
                Triple(R.string.cardio_leave_title, R.string.cardio_leave_text, R.string.leave_exit)
            }

            LiveQuestion.DISCARD -> {
                Triple(R.string.cardio_discard_title, R.string.cardio_discard_message, R.string.cardio_discard)
            }
        }
    ConfirmDialog(
        stringResource(title),
        stringResource(message),
        stringResource(confirm),
        stringResource(if (question == LiveQuestion.LEAVE) R.string.leave_stay else R.string.common_cancel),
        onConfirm,
        onDismiss,
        destructive = question == LiveQuestion.DISCARD,
    )
}
