package com.abitusd.app.feature.cardio.ui.summary

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.core.designsystem.component.ActionRail
import com.abitusd.app.core.designsystem.component.RailAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Carousel with every option: save and copy, then each app that accepts the image, then the system sheet. */
@Composable
internal fun ShareQuickActions(
    enabled: Boolean,
    onAction: (ShareAction, ComponentName?) -> Unit,
) {
    val context = LocalContext.current
    val targets by produceState(emptyList<ShareTarget>(), context) {
        value = withContext(Dispatchers.IO) { ShareTargets.load(context) }
    }
    // The export takes a moment: the pressed item shows it is working.
    var pressed by remember { mutableStateOf<Any?>(null) }

    @Composable
    fun own(action: ShareAction) =
        RailAction(stringResource(action.label), action.icon, busy = !enabled && pressed == action) {
            pressed = action
            onAction(action, null)
        }

    val apps =
        targets.map { target ->
            RailAction(target.label, appIcon = target.icon, busy = !enabled && pressed == target.component) {
                pressed = target.component
                onAction(ShareAction.App, target.component)
            }
        }
    ActionRail(
        listOf(
            own(ShareAction.Save),
            own(ShareAction.CopyImage),
        ) + apps + own(ShareAction.More),
        enabled = enabled,
    )
}
