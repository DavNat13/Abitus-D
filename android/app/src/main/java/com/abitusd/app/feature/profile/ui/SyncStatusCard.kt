package com.abitusd.app.feature.profile.ui

import android.text.format.DateUtils
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.SyncStateDao
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.sync.RejectedChanges
import com.abitusd.app.core.sync.SyncEngine
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.core.sync.SyncTableAdapter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SyncStatus(
    val pending: Int = 0,
    val lastAt: Long? = null,
    val rejected: Int = 0,
)

@HiltViewModel
class SyncStatusViewModel
    @Inject
    constructor(
        private val adapters: List<@JvmSuppressWildcards SyncTableAdapter>,
        private val syncState: SyncStateDao,
        private val scheduler: SyncScheduler,
    ) : ViewModel() {
        val status = MutableStateFlow(SyncStatus())

        suspend fun refresh() {
            val pending = adapters.sumOf { it.pending().size }
            val rejected = RejectedChanges.count(syncState.get(SyncEngine.REJECTED_KEY))
            status.value = SyncStatus(pending, syncState.get(SyncEngine.LAST_SYNC_KEY)?.toLongOrNull(), rejected)
        }

        fun retry() {
            scheduler.requestSync(now = true)
            viewModelScope.launch {
                delay(RETRY_REFRESH_MS)
                refresh()
            }
        }

        private companion object {
            const val RETRY_REFRESH_MS = 3_000L
        }
    }

/** Pending changes, last successful sync and a retry button (11f). */
@Composable
fun SyncStatusCard(viewModel: SyncStatusViewModel = hiltViewModel()) {
    val s by viewModel.status.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val pending =
        if (s.pending == 0) {
            stringResource(R.string.sync_all_sent)
        } else {
            pluralStringResource(R.plurals.sync_pending, s.pending, s.pending)
        }
    val justNow = stringResource(R.string.sync_just_now)
    val last =
        s.lastAt?.let {
            if (System.currentTimeMillis() - it <
                DateUtils.MINUTE_IN_MILLIS
            ) {
                justNow
            } else {
                DateUtils.getRelativeTimeSpanString(it).toString()
            }
        }
    GroupList {
        GroupRow(
            pending,
            supporting = last?.let { stringResource(R.string.sync_last, it) } ?: stringResource(R.string.sync_never),
            icon = if (s.pending > 0) AppIcons.Offline else AppIcons.Success,
        )
        if (s.rejected > 0) {
            GroupDivider()
            GroupRow(
                pluralStringResource(R.plurals.sync_rejected, s.rejected, s.rejected),
                supporting = stringResource(R.string.sync_rejected_hint),
                icon = AppIcons.Error,
            )
        }
        GroupDivider()
        GroupRow(stringResource(R.string.sync_retry), icon = AppIcons.Sync, onClick = viewModel::retry)
    }
}
