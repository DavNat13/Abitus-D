package com.abitusd.app.feature.data.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.session.TrashItem
import com.abitusd.app.core.designsystem.component.CompactTextButton
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.data.data.TrashRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class TrashViewModel
    @Inject
    constructor(
        private val trash: TrashRepository,
    ) : ViewModel() {
        val sessions = trash.sessions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)
        val routines = trash.routines().stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)

        init {
            viewModelScope.launch { trash.purge() }
        }

        fun restoreSession(item: TrashItem) = viewModelScope.launch { trash.restoreSession(item) }

        fun restoreRoutine(item: TrashItem) = viewModelScope.launch { trash.restoreRoutine(item) }

        private companion object {
            const val STOP_MS = 5_000L
        }
    }

/** Sessions and routines deleted in the last 30 days, each with a restore action. */
@Composable
fun TrashScreen(
    onBack: () -> Unit,
    viewModel: TrashViewModel = hiltViewModel(),
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    FormScreen(
        title = stringResource(R.string.trash_title),
        onBack = onBack,
        info = { InfoButton(DataInfo.trash) },
    ) {
        if (sessions.isNullOrEmpty() && routines.isNullOrEmpty()) {
            if (sessions != null && routines != null) EmptyState(AppIcons.Delete, stringResource(R.string.trash_empty))
            return@FormScreen
        }
        TrashSection(R.string.trash_sessions, AppIcons.Train, sessions.orEmpty(), viewModel::restoreSession)
        TrashSection(R.string.trash_routines, AppIcons.Library, routines.orEmpty(), viewModel::restoreRoutine)
    }
}

@Composable
private fun TrashSection(
    title: Int,
    icon: Int,
    items: List<TrashItem>,
    onRestore: (TrashItem) -> Unit,
) {
    if (items.isEmpty()) return
    SectionTitle(stringResource(title))
    GroupList {
        items.forEachIndexed { index, item ->
            if (index > 0) GroupDivider()
            val left = remainingDays(item.deletedAt)
            GroupRow(
                item.title.ifBlank { stringResource(R.string.trash_untitled) },
                supporting = pluralStringResource(R.plurals.trash_days_left, left, left),
                icon = icon,
            ) {
                CompactTextButton(stringResource(R.string.trash_restore)) { onRestore(item) }
            }
        }
    }
}

private fun remainingDays(deletedAt: Long): Int {
    val gone = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - deletedAt)
    return (TrashRepository.DAYS - gone).coerceAtLeast(1).toInt()
}
