package com.abitusd.app.feature.cardio.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Two columns of equal height; one column with large text so names and figures never get cut. */
@Composable
internal fun <T> TileGrid(
    items: List<T>,
    tile: @Composable (T, Modifier) -> Unit,
) {
    val columns = if (LocalDensity.current.fontScale > ONE_COLUMN_SCALE) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                row.forEach { tile(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Access card of the cardio front page (05f): its own icon in cardio color, the name and a live figure. */
@Composable
internal fun AccessTile(
    @DrawableRes icon: Int,
    title: String,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    AppCard(modifier, onClick = onClick) {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon, container = colors.cardioContainer, tint = colors.cardio)
                Spacer(Modifier.weight(1f))
                Icon(painterResource(AppIcons.ChevronRight), null, tint = colors.textSecondary)
            }
            Text(title, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
            Text(meta, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
    }
}

/** Quick start of one GPS activity: warm container, the activity icon and its name. */
@Composable
internal fun QuickTile(
    @DrawableRes icon: Int,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    val colors = AppTheme.colors
    val base =
        modifier
            .clip(AppShapes.card)
            .background(colors.cardioContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = AppSizes.listItemMin)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm)
    if (hint == null) {
        // Small tiles put the name under the icon, with the whole width, so "Senderismo" never breaks.
        Column(base, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            IconBadge(icon, container = colors.surface, tint = colors.cardio)
            Text(title, style = AppTheme.typography.titleMedium, color = colors.onCardioContainer)
        }
        return
    }
    Row(
        base,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, container = colors.surface, tint = colors.cardio)
        Column(Modifier.weight(1f)) {
            Text(title, style = AppTheme.typography.titleMedium, color = colors.onCardioContainer)
            Text(hint, style = AppTheme.typography.caption, color = colors.onCardioContainer)
        }
        Icon(painterResource(AppIcons.Start), null, tint = colors.cardio, modifier = Modifier.size(AppSizes.icon))
    }
}

private const val ONE_COLUMN_SCALE = 1.3f
