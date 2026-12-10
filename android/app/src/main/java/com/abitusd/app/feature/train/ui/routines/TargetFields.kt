package com.abitusd.app.feature.train.ui.routines

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * One target as a compact row (40 dp, no dividers): icon and label on the left, the value
 * [content] on the right. At large font scales the value moves under its label, so the label
 * is never cut; the value keeps its left edge, aligned with the label.
 */
@Composable
internal fun TargetRow(
    @DrawableRes icon: Int,
    label: String,
    content: @Composable () -> Unit,
) {
    if (LocalDensity.current.fontScale >= STACK_FROM_FONT_SCALE) {
        Column(Modifier.fillMaxWidth().padding(vertical = AppSpacing.xxs)) {
            TargetLabelRow(icon, label)
            Box(Modifier.padding(start = AppSizes.iconSmall + AppSpacing.sm, top = AppSpacing.xxs)) { content() }
        }
    } else {
        Row(
            Modifier.fillMaxWidth().heightIn(min = ROW_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            TargetLabelRow(icon, label, Modifier.weight(1f))
            content()
        }
    }
}

/** Icon and label of a target; the icon is decorative because the label names it. */
@Composable
private fun TargetLabelRow(
    @DrawableRes icon: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier.heightIn(min = ROW_HEIGHT),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Icon(painterResource(icon), null, tint = colors.primary, modifier = Modifier.size(AppSizes.iconSmall))
        Text(
            label,
            style = AppTheme.typography.body,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f, fill = false).clearAndSetSemantics {},
        )
    }
}

private val ROW_HEIGHT = 40.dp

/** From this font scale (the system "large" setting and up) values go under their labels. */
private const val STACK_FROM_FONT_SCALE = 1.3f
