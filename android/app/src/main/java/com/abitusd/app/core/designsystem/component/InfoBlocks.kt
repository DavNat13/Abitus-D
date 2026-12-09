package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.core.designsystem.icon.InfoIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One section of an information sheet as a card with icon: sentence, short points, then steps. */
@Composable
internal fun InfoSectionCard(section: InfoSection) {
    val colors = AppTheme.colors
    SectionCard(stringResource(section.title), icon = section.icon) {
        section.text?.let {
            GlossaryText(stringResource(it), AppTheme.typography.body, colors.textSecondary)
        }
        section.points.forEach { point ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Icon(
                    painterResource(InfoIcons.Bullet),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.padding(top = AppSpacing.xxxs).size(AppSizes.iconSmall),
                )
                GlossaryText(
                    stringResource(point),
                    AppTheme.typography.body,
                    colors.textPrimary,
                    Modifier.weight(1f),
                )
            }
        }
        section.steps.forEachIndexed { index, step -> NumberedStep(index + 1, stringResource(step)) }
    }
}

/** Tip in the brand blue, or warning in the warning colors; the icon says which one it is. */
@Composable
internal fun InfoNoticeBox(notice: InfoNotice) {
    val colors = AppTheme.colors
    val container = if (notice.warning) colors.warningContainer else colors.primaryContainer
    val tint = if (notice.warning) colors.warning else colors.primary
    Row(
        Modifier.background(container, AppShapes.field).padding(AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        IconRow(if (notice.warning) InfoIcons.Warning else InfoIcons.Tip, stringResource(notice.text), tint)
    }
}
