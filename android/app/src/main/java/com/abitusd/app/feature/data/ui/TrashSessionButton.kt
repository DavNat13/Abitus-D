package com.abitusd.app.feature.data.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.data.data.TrashRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrashSessionViewModel
    @Inject
    constructor(
        private val trash: TrashRepository,
    ) : ViewModel() {
        fun trash(
            id: String,
            onDone: () -> Unit,
        ) = viewModelScope.launch {
            trash.trashSession(id)
            onDone()
        }
    }

/** Moves a past session to the trash after confirming; it can be restored for 30 days. */
@Composable
fun TrashSessionButton(
    sessionId: String,
    onDone: () -> Unit,
    viewModel: TrashSessionViewModel = hiltViewModel(),
) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    AppButton(
        stringResource(R.string.trash_move),
        { confirm = true },
        style = AppButtonStyle.Secondary,
        icon = AppIcons.Delete,
    )
    if (confirm) {
        ConfirmDialog(
            title = stringResource(R.string.trash_move),
            message = stringResource(R.string.trash_move_note),
            confirmLabel = stringResource(R.string.trash_move_confirm),
            dismissLabel = stringResource(R.string.detail_cancel),
            onConfirm = {
                confirm = false
                viewModel.trash(sessionId, onDone)
            },
            onDismiss = { confirm = false },
        )
    }
}
