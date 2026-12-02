package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private const val LABEL_W = 40
private const val PACE_W = 52
private const val RIGHT_W = 44
private const val BAR_H = 22

/** Header of a split table: distance, pace and elevation, like the splits of running apps. */
@Composable
fun BarTableHeader(
    first: String,
    pace: String,
    right: String,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(
            first,
            Modifier.width(LABEL_W.dp),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        Text(
            pace,
            Modifier.width(PACE_W.dp),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        Box(Modifier.weight(1f))
        Text(
            right,
            Modifier.width(RIGHT_W.dp),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
            textAlign = TextAlign.End,
        )
    }
}

/**
 * One row: label, pace, a horizontal bar whose length is [share] (0..1, longer is faster) and the
 * elevation change on the right. The whole row reads as one sentence for screen readers.
 */
@Composable
fun BarTableRow(
    label: String,
    pace: String,
    share: Float,
    color: Color,
    right: String,
    description: String,
) {
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.width(LABEL_W.dp), style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
        Text(pace, Modifier.width(PACE_W.dp), style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
        Box(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).height(BAR_H.dp).background(color, AppShapes.field))
        }
        Text(
            right,
            Modifier.width(RIGHT_W.dp),
            style = AppTheme.typography.body,
            color = AppTheme.colors.textPrimary,
            textAlign = TextAlign.End,
        )
    }
}
