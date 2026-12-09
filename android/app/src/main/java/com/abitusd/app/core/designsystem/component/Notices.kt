package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * A short notice at the bottom of the screen (05c), optionally with one action such as Undo.
 * [action] runs in the scope of the app window, so it still works after the screen closed.
 */
class Notice(
    val message: String,
    val actionLabel: String? = null,
    val action: (suspend () -> Unit)? = null,
)

/** App-wide queue of notices; a newer notice replaces the one on screen. */
object Notices {
    private val flow = MutableSharedFlow<Notice>(extraBufferCapacity = 4)
    val notices: SharedFlow<Notice> = flow.asSharedFlow()

    private val gone = MutableSharedFlow<Notice>(extraBufferCapacity = 4)
    internal val dismissals: SharedFlow<Notice> = gone.asSharedFlow()

    fun show(notice: Notice) {
        flow.tryEmit(notice)
    }

    /** Hides [notice] if it is the one on screen, for owners that close before its action is safe. */
    fun dismiss(notice: Notice) {
        gone.tryEmit(notice)
    }
}

/**
 * Host of [Notices], placed once over the whole app. It sits above the bottom bars so it never
 * hides Finish or the navigation; notices with an action stay longer.
 */
@Composable
fun NoticeHost(modifier: Modifier = Modifier) {
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val current = remember { arrayOfNulls<Notice>(1) }
    LaunchedEffect(host) {
        Notices.dismissals.collect { if (current[0] === it) host.currentSnackbarData?.dismiss() }
    }
    LaunchedEffect(host) {
        Notices.notices.collectLatest { notice ->
            current[0] = notice
            val result =
                host.showSnackbar(
                    message = notice.message,
                    actionLabel = notice.actionLabel,
                    duration = if (notice.action != null) SnackbarDuration.Long else SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) notice.action?.let { scope.launch { it() } }
        }
    }
    val colors = AppTheme.colors
    SnackbarHost(
        host,
        modifier
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.md)
            .padding(bottom = AppSpacing.fabClearance),
    ) { data ->
        // Inverse surface in both themes: text color as container and the background as text.
        Snackbar(
            shape = AppShapes.field,
            containerColor = colors.textPrimary,
            contentColor = colors.background,
            action =
                data.visuals.actionLabel?.let { label ->
                    {
                        TextButton(
                            onClick = { data.performAction() },
                            modifier = Modifier.heightIn(min = AppSizes.touchTarget),
                        ) { Text(label, style = AppTheme.typography.label, color = colors.background) }
                    }
                },
        ) { Text(data.visuals.message, style = AppTheme.typography.body) }
    }
}
