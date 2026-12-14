package com.abitusd.app.feature.cardio.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private const val BACKDROP_ALPHA = 0.85f

/** The credit is a legal footnote: it grows a little with large text but never covers the map. */
private const val MAX_FONT_SCALE = 1.15f

/** Attribution of the base map, always visible without tapping anything. */
@Composable
internal fun MapCredit(
    style: MapStyle,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(MAX_FONT_SCALE))
    CompositionLocalProvider(LocalDensity provides capped) {
        Text(
            stringResource(style.attribution),
            style = AppTheme.typography.caption,
            color = colors.textSecondary,
            modifier =
                modifier
                    .padding(AppSpacing.xxs)
                    .background(colors.surface.copy(alpha = BACKDROP_ALPHA), AppShapes.pill)
                    .padding(horizontal = AppSpacing.xs),
        )
    }
}
