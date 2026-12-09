package com.abitusd.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Quick action tile of a front page (Cardio GPS start, Entrenar): tinted container, the icon and
 * its name; with [hint] it becomes the wide main tile with a start arrow.
 */
@Composable
fun QuickTile(
    @DrawableRes icon: Int,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    container: Color = AppTheme.colors.primaryContainer,
    onContainer: Color = AppTheme.colors.onPrimaryContainer,
    tint: Color = AppTheme.colors.primary,
) {
    val colors = AppTheme.colors
    val base =
        modifier
            .clip(AppShapes.card)
            .background(container)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = AppSizes.listItemMin)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm)
    if (hint == null) {
        // Small tiles put the name under the icon, with the whole width, so long names never break.
        Column(base, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            IconBadge(icon, container = colors.surface, tint = tint)
            Text(title, style = AppTheme.typography.titleMedium, color = onContainer)
        }
        return
    }
    Row(
        base,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, container = colors.surface, tint = tint)
        Column(Modifier.weight(1f)) {
            Text(title, style = AppTheme.typography.titleMedium, color = onContainer)
            Text(hint, style = AppTheme.typography.caption, color = onContainer)
        }
        Icon(painterResource(AppIcons.Start), null, tint = tint, modifier = Modifier.size(AppSizes.icon))
    }
}
