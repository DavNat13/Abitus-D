package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Drag handle of a reorderable item: 48 dp, the drag icon, a description that says how to use
 * it and TalkBack actions to move [name] up or down without dragging.
 */
@Composable
fun DragHandle(
    name: String,
    index: Int,
    last: Int,
    onMove: (Int) -> Unit,
    gesture: Modifier,
) {
    val up = stringResource(R.string.reorder_up, name)
    val down = stringResource(R.string.reorder_down, name)
    val description = stringResource(R.string.reorder_drag, name)
    Box(
        gesture
            .size(AppSizes.touchTarget)
            .semantics {
                contentDescription = description
                customActions =
                    listOfNotNull(
                        CustomAccessibilityAction(up) {
                            onMove(-1)
                            true
                        }.takeIf { index > 0 },
                        CustomAccessibilityAction(down) {
                            onMove(1)
                            true
                        }.takeIf { index < last },
                    )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(SetIcons.Drag), null, tint = AppTheme.colors.textSecondary)
    }
}

/** Visible move up and move down buttons; disabled at the ends of the list. */
@Composable
fun MoveButtons(
    name: String,
    index: Int,
    last: Int,
    onMove: (Int) -> Unit,
) {
    val colors = AppTheme.colors
    Row {
        IconButton(onClick = { onMove(-1) }, enabled = index > 0) {
            Icon(
                painterResource(AppIcons.MoveUp),
                stringResource(R.string.reorder_up, name),
                tint = if (index > 0) colors.primary else colors.textDisabled,
            )
        }
        IconButton(onClick = { onMove(1) }, enabled = index < last) {
            Icon(
                painterResource(AppIcons.MoveDown),
                stringResource(R.string.reorder_down, name),
                tint = if (index < last) colors.primary else colors.textDisabled,
            )
        }
    }
}
