package com.abitusd.app.core.designsystem.component

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R

/**
 * Leave guard for editing screens: when [dirty], system back and the screen's back button ask
 * before discarding changes. Returns the action the screen's own back button must call.
 */
@Composable
fun rememberLeaveGuard(
    dirty: Boolean,
    onLeave: () -> Unit,
): () -> Unit {
    var asking by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = dirty) { asking = true }
    if (asking) {
        ConfirmDialog(
            title = stringResource(R.string.unsaved_title),
            message = stringResource(R.string.unsaved_text),
            confirmLabel = stringResource(R.string.unsaved_discard),
            dismissLabel = stringResource(R.string.unsaved_stay),
            onConfirm = {
                asking = false
                onLeave()
            },
            onDismiss = { asking = false },
        )
    }
    return {
        if (dirty) asking = true else onLeave()
    }
}
