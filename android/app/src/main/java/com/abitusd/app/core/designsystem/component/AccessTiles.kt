package com.abitusd.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Above this text scale the grids go to one column so names and figures are never cut. */
private const val ONE_COLUMN_SCALE = 1.3f

/** Two columns of equal height; one column with large text so names and figures never get cut. */
@Composable
fun <T> TileGrid(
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

/**
 * Access card of a front page (05f, Cardio and Entrenar): its own icon in a badge, the name and a
 * live figure, with a chevron because it opens another screen. The card grows with the text.
 */
@Composable
fun AccessTile(
    @DrawableRes icon: Int,
    title: String,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = AppTheme.colors.primaryContainer,
    tint: Color = AppTheme.colors.primary,
) {
    val colors = AppTheme.colors
    AppCard(modifier, onClick = onClick) {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon, container = container, tint = tint)
                Spacer(Modifier.weight(1f))
                Icon(painterResource(AppIcons.ChevronRight), null, tint = colors.textSecondary)
            }
            Text(title, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
            Text(meta, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
    }
}
