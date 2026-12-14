package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.PlannedSet

/** Every action of the set in view, in one row of circles. */
@Composable
internal fun SetActions(
    sets: List<PlannedSet>,
    index: Int,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    fun move(to: Int) {
        onSets(sets.toMutableList().apply { add(to, removeAt(index)) })
        onIndex(to)
    }
    Row(Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs)) {
        Action(R.string.set_sheet_duplicate, AppIcons.Duplicate) {
            onSets(sets.toMutableList().apply { add(index + 1, sets[index]) })
            onIndex(index + 1)
        }
        Action(R.string.set_sheet_copy_all, AppIcons.Check) { onSets(sets.map { sets[index] }) }
        if (index > 0) Action(R.string.set_sheet_up, AppIcons.MoveUp) { move(index - 1) }
        if (index < sets.lastIndex) Action(R.string.set_sheet_down, AppIcons.MoveDown) { move(index + 1) }
        if (sets.size > 1) {
            Action(R.string.set_sheet_delete, AppIcons.Delete, danger = true) {
                onIndex(null)
                onSets(sets.filterIndexed { i, _ -> i != index })
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Action(
    label: Int,
    icon: Int,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val tint = if (danger) colors.error else colors.primary
    Column(
        Modifier.weight(1f).clip(AppShapes.field).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Box(
            Modifier
                .size(AppSizes.touchTarget)
                .background(colors.surface, CircleShape)
                .border(AppSizes.borderThin, colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = tint)
        }
        Text(
            stringResource(label),
            style = AppTheme.typography.caption.copy(textAlign = TextAlign.Center),
            color = if (danger) colors.error else colors.textPrimary,
        )
    }
}
