package com.abitusd.app.feature.cardio.ui.map

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private const val FLIPPED = 180f

/** Zoom in, zoom out and expand or collapse, stacked over the map corner (48 dp targets). */
@Composable
fun MapControls(
    expanded: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onToggleSize: () -> Unit,
    modifier: Modifier = Modifier,
    showSize: Boolean = true,
    onLayers: (() -> Unit)? = null,
) {
    Column(modifier.padding(AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        MapButton(AppIcons.Add, stringResource(R.string.cardio_map_zoom_in), onZoomIn)
        MapButton(AppIcons.Remove, stringResource(R.string.cardio_map_zoom_out), onZoomOut)
        onLayers?.let { MapButton(CardioIcons.Layers, stringResource(R.string.map_style), it) }
        if (!showSize) return@Column
        MapButton(
            AppIcons.ExpandMore,
            stringResource(if (expanded) R.string.cardio_map_collapse else R.string.cardio_map_expand),
            onToggleSize,
            if (expanded) Modifier.rotate(FLIPPED) else Modifier,
        )
    }
}

@Composable
internal fun MapButton(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    iconModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
) {
    val c = AppTheme.colors
    Box(
        modifier
            .size(AppSizes.touchTarget)
            .background(c.surface, AppShapes.button)
            .border(AppSizes.borderThin, c.outline, AppShapes.button),
    ) {
        IconButton(onClick = onClick) {
            Icon(painterResource(icon), contentDescription = label, tint = c.textPrimary, modifier = iconModifier)
        }
    }
}
