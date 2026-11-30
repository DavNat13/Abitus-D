package com.abitusd.app.feature.workout.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.session.WorkoutHistoryDao
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.ScreenHeader
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.motion.staggeredEnter
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.workout.data.WorkoutRepository
import com.abitusd.app.feature.workout.ui.WorkoutInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        dao: WorkoutHistoryDao,
    ) : ViewModel() {
        val items =
            combine(workouts.history(), dao.setCounts()) { sessions, counts ->
                val bySession = counts.associate { it.sessionId to it.sets }
                sessions.map { it to (bySession[it.id] ?: 0) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        private companion object {
            const val STOP_MS = 5_000L
        }
    }

/** Activity: finished sessions newest first with search, tags, annual calendar and time pattern. */
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(stringResource(R.string.activity_title)) {
            InfoButton(R.string.info_screen_history, WorkoutInfo.history)
            IconButton(onClick = onBack) {
                Icon(
                    painterResource(AppIcons.Close),
                    stringResource(R.string.common_back),
                    tint = AppTheme.colors.textPrimary,
                )
            }
        }
        LazyColumn(
            contentPadding =
                PaddingValues(
                    start = AppSpacing.screenMargin,
                    end = AppSpacing.screenMargin,
                    bottom = AppSpacing.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            item(key = "search") {
                AppTextField(
                    text,
                    {
                        text = it
                        viewModel.setQuery(it)
                    },
                    stringResource(R.string.activity_search),
                    imeAction = ImeAction.Search,
                )
            }
            item(key = "overview") { ActivityOverview(state, viewModel::setTag) }
            if (state.sessions.isEmpty()) {
                item(key = "empty") {
                    val filtered = state.query.isNotBlank() || state.tag != null
                    EmptyState(
                        if (filtered) AppIcons.Search else AppIcons.History,
                        stringResource(if (filtered) R.string.activity_no_results else R.string.history_empty),
                    )
                }
            }
            itemsIndexed(state.sessions, key = { _, item -> item.first.id }) { index, (session, sets) ->
                val day = dayLabel(Instant.ofEpochMilli(session.startedAt).atZone(ZoneId.systemDefault()).toLocalDate())
                val count = pluralStringResource(R.plurals.volume_sets, sets, sets.toString())
                ListItemCard(
                    title = session.title,
                    onClick = { onOpen(session.id) },
                    modifier = Modifier.staggeredEnter(index),
                    icon = AppIcons.History,
                    meta = stringResource(R.string.history_meta_text, day, count),
                )
            }
        }
    }
}
