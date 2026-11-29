package com.abitusd.app.core.designsystem.component

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Direction of a figure against the previous period; [None] when there is nothing to compare. */
enum class Trend { Up, Down, Flat, None }

/**
 * Metric tile of 05c (Evolución 2026-11-29): label on one line, the figure in the stat style and
 * one line of change. A shared minimum height keeps figures aligned in a grid. The whole tile is
 * read as one sentence, so the trend never depends on the arrow or its color.
 */
@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    change: String? = null,
    trend: Trend = Trend.None,
    @DrawableRes icon: Int? = null,
) {
    val colors = AppTheme.colors
    AppCard(
        modifier.semantics(mergeDescendants = true) {
            contentDescription =
                listOfNotNull(label, value, change).joinToString(", ")
        },
    ) {
        Column(
            Modifier.heightIn(min = AppSizes.statTileMin).padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                icon?.let {
                    Icon(
                        painterResource(it),
                        null,
                        tint = colors.primary,
                        modifier = Modifier.size(AppSizes.iconSmall),
                    )
                }
                Text(
                    label,
                    style = AppTheme.typography.label,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(value, style = AppTheme.typography.stat, color = colors.textPrimary)
            change?.let {
                val (arrow, tint) =
                    when (trend) {
                        Trend.Up -> AppIcons.Progression to colors.successText
                        Trend.Down -> AppIcons.Regression to colors.error
                        else -> null to colors.textSecondary
                    }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                ) {
                    arrow?.let {
                        Icon(
                            painterResource(it),
                            null,
                            tint = tint,
                            modifier = Modifier.size(AppSizes.iconTiny),
                        )
                    }
                    Text(
                        it,
                        style = AppTheme.typography.labelSmall,
                        color = tint,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
