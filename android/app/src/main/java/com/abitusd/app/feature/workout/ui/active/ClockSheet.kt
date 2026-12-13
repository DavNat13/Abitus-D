package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.SessionGroupEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.LocalOpenClock
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.timer.RestEntry
import com.abitusd.app.feature.workout.domain.SessionTimeline

/** Callbacks of the clock sheet. */
internal class ClockActions(
    val onAdjust: (Int) -> Unit,
    val onPause: () -> Unit,
    val onRestart: () -> Unit,
    val onSkip: () -> Unit,
    val onStart: (Int) -> Unit,
    val onDismiss: () -> Unit,
    val onRound: () -> Unit,
)

/**
 * The clock of the session: while resting, a countdown ring with its controls (blue running,
 * amber paused, red in the last ten seconds); otherwise the running session time.
 */
@Composable
internal fun ClockSheet(
    startedAt: Long?,
    restEndsAt: Long?,
    restTotalS: Int,
    blocks: List<ExerciseBlock>,
    rests: () -> List<RestEntry>,
    amrap: SessionGroupEntity?,
    actions: ClockActions,
) {
    val now = rememberNow()
    val left = restEndsAt?.let { restLeft(it, now) } ?: 0
    val resting = restEndsAt != null && left > 0
    val paused = resting && restEndsAt < 0
    val colors = AppTheme.colors
    val accent =
        when {
            paused -> colors.warning
            resting && left <= LAST_SECONDS -> colors.error
            else -> colors.primary
        }
    val running = amrap.takeIf { resting }
    val title =
        when {
            running != null -> R.string.group_kind_amrap
            resting -> R.string.clock_rest_time
            else -> R.string.clock_title
        }
    AppBottomSheet(stringResource(title), actions.onDismiss) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            val session = elapsed(startedAt, now)
            if (resting) {
                RestRing(
                    if (restTotalS > 0) left.toFloat() / restTotalS else 0f,
                    clockText(left),
                    stringResource(
                        when {
                            paused -> R.string.clock_paused
                            running != null -> R.string.group_kind_amrap
                            else -> R.string.clock_resting
                        },
                    ),
                    if (paused) AppIcons.Pause else AppIcons.Rest,
                    accent,
                )
                running?.let {
                    AppButton(stringResource(R.string.group_add_round), actions.onRound, icon = AppIcons.Add)
                    InfoPill(stringResource(R.string.group_rounds_done, it.roundsDone), emphasized = true)
                }
                ClockControls(paused, accent, actions)
                InfoPill(stringResource(R.string.clock_session_value, session))
            } else {
                RestRing(1f, session, stringResource(R.string.clock_session_time), AppIcons.Timer, accent)
                ClockPresets(actions.onStart)
            }
            startedAt?.let { start ->
                val done = blocks.flatMap { b -> b.sets.mapNotNull { set -> set.completedAt?.let { set.id to it } } }
                ClockLog(SessionTimeline.of(start, done, rests(), now, resting), blocks, start)
            }
            LocalOpenClock.current?.let { open ->
                NavRow(stringResource(R.string.clock_more_timers), {
                    actions.onDismiss()
                    open()
                })
            }
            AppButton(
                stringResource(R.string.clock_minimize),
                actions.onDismiss,
                style = AppButtonStyle.Text,
                icon = AppIcons.ExpandMore,
            )
        }
    }
}

private const val LAST_SECONDS = 10
