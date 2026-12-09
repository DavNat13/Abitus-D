package com.abitusd.app.core.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.LocalOpenClock
import com.abitusd.app.core.designsystem.component.LocalOpenGlossary
import com.abitusd.app.feature.home.ui.MainTab

/** Signed-in app: main shell with the bottom bar, profile and legal documents. */
@Composable
fun MainNavigation() {
    val stack = rememberNavBackStack(MainRoute)
    val back: () -> Unit = { stack.removeLastOrNull() }
    val tab = rememberSaveable { mutableStateOf(MainTab.HOME) }
    var askExit by rememberSaveable { mutableStateOf(false) }
    val ongoing: com.abitusd.app.feature.home.ui.OngoingViewModel = hiltViewModel()
    ReturnHomeEffect(stack, ongoing::isLive) { tab.value = MainTab.HOME }
    // Back on the root screen goes to Inicio first, then asks before closing the app.
    BackHandler(enabled = stack.size == 1) {
        if (tab.value == MainTab.HOME) askExit = true else tab.value = MainTab.HOME
    }
    val context = LocalContext.current
    if (askExit) ExitDialog(onConfirm = { context.findActivity()?.finish() }) { askExit = false }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalOpenGlossary provides { stack.add(GlossaryRoute) },
        LocalOpenClock provides { stack.add(ClockRoute) },
    ) { MainEntries(stack, back, tab) }
    ShortcutHandler({ stack.add(ClockRoute) }) {
        // A pool swim in progress keeps the place: show it instead of stacking GPS over it.
        val target = if (ongoing.isPoolLive()) PoolSwimRoute else CardioLiveRoute
        stack.removeAll { it is CardioLiveRoute || it is PoolSwimRoute }
        stack.add(target)
    }
}

/** Returning from the background after [HomeReturn.AWAY_MS] shows Inicio again, as on a fresh start. */
@Composable
private fun ReturnHomeEffect(
    stack: NavBackStack<NavKey>,
    live: () -> Boolean,
    onHome: () -> Unit,
) {
    val epoch by HomeReturn.epoch.collectAsStateWithLifecycle()
    var seen by rememberSaveable { mutableIntStateOf(epoch) }
    LaunchedEffect(epoch) {
        if (epoch != seen) {
            // A new process restarts the counter at zero: only a higher value is a real return.
            val returned = epoch > seen
            seen = epoch
            // An editor with unsaved changes or a live activity keeps its place.
            if (!HomeReturn.shouldReset(returned, UnsavedWork.any, live())) return@LaunchedEffect
            stack.clear()
            stack.add(MainRoute)
            onHome()
        }
    }
}

@Composable
private fun ExitDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmDialog(
        title = stringResource(R.string.exit_title),
        message = stringResource(R.string.exit_text),
        confirmLabel = stringResource(R.string.exit_confirm),
        dismissLabel = stringResource(R.string.exit_stay),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        destructive = false,
    )
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
