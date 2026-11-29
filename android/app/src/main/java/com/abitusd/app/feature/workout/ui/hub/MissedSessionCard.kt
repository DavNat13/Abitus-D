package com.abitusd.app.feature.workout.ui.hub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.train.data.CalendarRepository
import com.abitusd.app.feature.train.data.RoutineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** Most recent planned workout of the last week that was not done. */
data class MissedSession(
    val row: ScheduledWorkoutEntity,
    val name: String,
)

@HiltViewModel
class MissedSessionViewModel
    @Inject
    constructor(
        private val calendar: CalendarRepository,
        routines: RoutineRepository,
    ) : ViewModel() {
        private val today = LocalDate.now()
        val missed =
            combine(
                calendar.between(today.minusDays(LOOKBACK_DAYS), today.minusDays(1)),
                routines.routines(),
            ) { rows, list ->
                rows
                    .filter { it.status == "planned" && it.routineId != null }
                    .maxByOrNull { it.date }
                    ?.let { row -> MissedSession(row, list.firstOrNull { it.id == row.routineId }?.name.orEmpty()) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)

        fun doToday(row: ScheduledWorkoutEntity) = viewModelScope.launch { calendar.reschedule(row.id, today) }

        fun skip(row: ScheduledWorkoutEntity) = viewModelScope.launch { calendar.setStatus(row.id, "skipped") }

        /** Moves the whole remaining plan so the missed workout lands today. */
        fun pushPlan(row: ScheduledWorkoutEntity) =
            viewModelScope.launch {
                val from = LocalDate.parse(row.date)
                calendar.pushPlan(from, ChronoUnit.DAYS.between(from, today))
            }

        private companion object {
            const val LOOKBACK_DAYS = 7L
            const val STOP_MS = 5_000L
        }
    }

/**
 * Missed workout (10f, redesign 19c): name and day, one action ("Do it today") and the rest in
 * the overflow menu. Pushing the whole plan asks first. [primary] is false when Train already
 * shows another main action, so the screen keeps a single primary button.
 */
@Composable
fun MissedSessionCard(
    primary: Boolean = true,
    viewModel: MissedSessionViewModel = hiltViewModel(),
) {
    val missed by viewModel.missed.collectAsStateWithLifecycle()
    val item = missed ?: return
    var confirmPush by rememberSaveable { mutableStateOf(false) }
    AppCard {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                IconBadge(
                    AppIcons.Reschedule,
                    container = AppTheme.colors.warningContainer,
                    tint = AppTheme.colors.warning,
                )
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.missed_label, item.name), style = AppTheme.typography.titleMedium)
                    Text(
                        dayLabel(LocalDate.parse(item.row.date)),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textSecondary,
                    )
                }
                OverflowMenu(
                    stringResource(R.string.common_more_actions),
                    listOf(
                        MenuAction(stringResource(R.string.missed_push), AppIcons.Reschedule) { confirmPush = true },
                        MenuAction(stringResource(R.string.missed_skip), AppIcons.Skip) { viewModel.skip(item.row) },
                    ),
                )
            }
            AppButton(
                stringResource(R.string.missed_today),
                { viewModel.doToday(item.row) },
                style = if (primary) AppButtonStyle.Primary else AppButtonStyle.Secondary,
                icon = AppIcons.Today,
            )
        }
    }
    if (confirmPush) {
        ConfirmDialog(
            stringResource(R.string.missed_push),
            stringResource(R.string.missed_push_confirm),
            stringResource(R.string.missed_push),
            stringResource(R.string.common_cancel),
            { viewModel.pushPlan(item.row) },
            { confirmPush = false },
            destructive = false,
        )
    }
}
