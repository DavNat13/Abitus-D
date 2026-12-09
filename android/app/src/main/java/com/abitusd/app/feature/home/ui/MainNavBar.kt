package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.core.designsystem.theme.AppElevation
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.appShadow

/**
 * Bottom bar with the five sections (05-UI-UX.md). Labels grow up to 1.15x with the system text
 * size and then shrink to fit on one line, so the five names stay whole even at 200 % text (05e).
 */
@Composable
internal fun MainNavBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
) {
    val colors = AppTheme.colors
    val fontScale = LocalDensity.current.fontScale
    val navLabel =
        AppTheme.typography.labelSmall.let {
            it.copy(fontSize = it.fontSize * (minOf(fontScale, NAV_MAX_SCALE) / fontScale))
        }
    val autoSize = TextAutoSize.StepBased(navLabel.fontSize * NAV_MIN_SHRINK, navLabel.fontSize)
    NavigationBar(
        containerColor = colors.surface,
        tonalElevation = AppSizes.none,
        modifier = Modifier.appShadow(AppElevation.Nav, RectangleShape),
    ) {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = {
                    Text(
                        stringResource(tab.label),
                        style = navLabel,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = autoSize,
                    )
                },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.primary,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                    ),
            )
        }
    }
}

private const val NAV_MAX_SCALE = 1.15f
private const val NAV_MIN_SHRINK = 0.75f
