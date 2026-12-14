package com.abitusd.app.feature.cardio.ui.ready

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.domain.GpsSignal
import com.abitusd.app.feature.cardio.domain.WorkoutOutline
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import com.abitusd.app.feature.cardio.ui.home.StartRequest

/** Back arrow and title of the ready and live screens, leaving the height to the map. */
@Composable
internal fun CardioTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val colors = AppTheme.colors
    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(AppIcons.Back), stringResource(R.string.common_back), tint = colors.textPrimary)
        }
        Text(
            title,
            style = AppTheme.typography.titleLarge,
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        actions()
    }
}

@Composable
internal fun SignalPill(
    signal: GpsSignal,
    modifier: Modifier = Modifier,
) {
    val label =
        when (signal) {
            GpsSignal.SEARCHING -> R.string.ready_signal_searching
            GpsSignal.WEAK -> R.string.ready_signal_weak
            GpsSignal.GOOD -> R.string.ready_signal_good
        }
    InfoPill(stringResource(label), modifier.padding(AppSpacing.xs), emphasized = true)
}

/** What will be recorded: the test or workout when there is one, and the automatic pause. */
@Composable
internal fun ReadySummary(
    request: StartRequest,
    autoPause: Boolean,
    context: Context,
) {
    val test = FieldTest.of(request.test)
    val workout = WorkoutTracker.decode(request.workout)
    val title =
        when {
            test != null -> stringResource(test.label)
            workout != null -> WorkoutLabels.name(context, workout.key)
            else -> stringResource(R.string.ready_free)
        }
    val detail =
        when {
            workout != null -> {
                stringResource(R.string.brief_minutes, WorkoutOutline.estimatedMinutes(workout.steps))
            }

            test != null -> {
                stringResource(R.string.ready_test_hint)
            }

            else -> {
                stringResource(if (autoPause) R.string.ready_auto_pause_on else R.string.ready_auto_pause_off)
            }
        }
    AppCard {
        Row(
            Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(if (test != null || workout != null) AppIcons.Timer else CardioIcons.of(request.activity))
            Column(Modifier.weight(1f)) {
                Text(title, style = AppTheme.typography.titleMedium, color = AppTheme.colors.textPrimary)
                Text(detail, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
        }
    }
}
