package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.ui.WorkoutInfo

/** Back, session name with time and progress, information and Finish. */
@Composable
internal fun SessionHeader(
    title: String,
    startedAt: Long?,
    done: Int,
    total: Int,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(Modifier.fillMaxWidth().padding(AppSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(AppIcons.Back), stringResource(R.string.common_back), tint = colors.textPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = AppTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                elapsed(startedAt, rememberNow()) + "  " + stringResource(R.string.workout_sets_done, done, total),
                style = AppTheme.typography.caption,
                color = colors.textSecondary,
            )
        }
        InfoButton(WorkoutInfo.session)
        Button(
            onClick = onFinish,
            shape = AppShapes.button,
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
        ) { Text(stringResource(R.string.workout_finish), style = AppTheme.typography.label, maxLines = 1) }
    }
}

internal fun elapsed(
    startedAt: Long?,
    now: Long,
): String {
    val total = ((now - (startedAt ?: now)) / MS).coerceAtLeast(0)
    val h = total / SECONDS_PER_HOUR
    val m = (total % SECONDS_PER_HOUR) / SECONDS_PER_MIN
    val s = total % SECONDS_PER_MIN
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

private const val MS = 1000L
private const val SECONDS_PER_MIN = 60
private const val SECONDS_PER_HOUR = 3600
