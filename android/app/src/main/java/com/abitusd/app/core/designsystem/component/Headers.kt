package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Screen title with optional subtitle and up to one trailing action (05d, Jerarquia). */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: @Composable () -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().padding(
            start = AppSpacing.screenMargin,
            end = AppSpacing.xs,
            top = AppSpacing.md,
            bottom = AppSpacing.xs,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.textPrimary,
                modifier =
                    Modifier
                        .semantics {
                            heading()
                        },
            )
            subtitle?.let { Text(it, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary) }
        }
        action()
    }
}

/** Section label inside a screen. */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = AppTheme.typography.label,
        color = AppTheme.colors.textSecondary,
        modifier = modifier.padding(top = AppSpacing.xs).semantics { heading() },
    )
}

/**
 * Section title outside any card (05d, Evolución 2026-11-29), with an optional text action on the
 * right such as "See all". Replaces cards whose only job was to carry a title.
 */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Row(modifier.fillMaxWidth().padding(top = AppSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text,
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.textPrimary,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        actionLabel?.let { CompactTextButton(it, onAction) }
    }
}

/** Text action that wraps its label (AppButton always fills the width), 48 dp tall. */
@Composable
fun CompactTextButton(
    text: String,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = AppSizes.touchTarget)) {
        Text(text, style = AppTheme.typography.label, color = AppTheme.colors.primary)
    }
}
