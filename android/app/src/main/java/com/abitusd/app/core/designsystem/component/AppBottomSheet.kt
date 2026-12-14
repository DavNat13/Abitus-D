package com.abitusd.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.core.designsystem.icon.InfoIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private const val SCRIM_ALPHA = 0.4f

/**
 * Bottom sheet of 05c: top radius 24, drag handle, ink scrim at 40 percent, scrollable content.
 * With [icon] the title gets a badge and with [closeLabel] a close button (information sheets).
 * [footer] stays fixed under the scrolling content: the actions of a preview are always in reach.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    @DrawableRes icon: Int? = null,
    closeLabel: String? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = AppShapes.sheet,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        scrimColor = colors.ink.copy(alpha = SCRIM_ALPHA),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = AppSpacing.sm)
                    .size(AppSizes.sheetHandleWidth, AppSizes.sheetHandle)
                    .background(colors.outlineStrong, AppShapes.pill),
            )
        },
    ) {
        Column(Modifier.navigationBarsPadding()) {
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.screenMargin)
                    .padding(top = AppSpacing.md, bottom = if (footer == null) AppSpacing.xl else AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                SheetHeader(title, icon, closeLabel, onDismiss)
                content()
            }
            footer?.let {
                Box(
                    Modifier
                        .padding(horizontal = AppSpacing.screenMargin)
                        .padding(top = AppSpacing.xs, bottom = AppSpacing.md),
                ) { it() }
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    @DrawableRes icon: Int?,
    closeLabel: String?,
    onDismiss: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
        icon?.let { IconBadge(it) }
        Text(
            title,
            style = AppTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        closeLabel?.let {
            IconButton(onClick = onDismiss) {
                Icon(painterResource(InfoIcons.Close), it, tint = colors.textSecondary)
            }
        }
    }
}
