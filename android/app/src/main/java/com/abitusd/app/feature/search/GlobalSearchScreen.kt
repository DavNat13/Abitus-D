package com.abitusd.app.feature.search

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.session.SearchHit
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.OwnExerciseMark
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.core.i18n.SearchText
import com.abitusd.app.feature.profile.ui.AccountInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javax.inject.Inject

data class SearchResults(
    val exercises: List<SearchHit> = emptyList(),
    val routines: List<SearchHit> = emptyList(),
    val sessions: List<SearchHit> = emptyList(),
) {
    val empty get() = exercises.isEmpty() && routines.isEmpty() && sessions.isEmpty()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class GlobalSearchViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
    ) : ViewModel() {
        private val dao = database.workoutHistoryDao()
        val query = MutableStateFlow("")
        val results =
            query
                .debounce(DEBOUNCE_MS)
                .map { q ->
                    val text = q.trim()
                    if (text.length < MIN_CHARS) return@map null
                    val raw = "%$text%"
                    val folded = "%${SearchText.normalize(text)}%"
                    SearchResults(
                        dao.searchExercises(AppLocale.current(), folded),
                        dao.searchRoutines(raw),
                        dao.searchSessions(raw, folded),
                    )
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)

        private companion object {
            const val DEBOUNCE_MS = 250L
            const val MIN_CHARS = 2
            const val STOP_MS = 5_000L
        }
    }

/** One search box for exercises, routines, sessions and notes. */
@Composable
fun GlobalSearchScreen(
    onBack: () -> Unit,
    onOpenExercise: (String) -> Unit,
    onOpenRoutine: (String) -> Unit,
    onOpenSession: (String) -> Unit,
    viewModel: GlobalSearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    FormScreen(
        title = stringResource(R.string.search_title),
        onBack = onBack,
        info = { InfoButton(AccountInfo.search) },
    ) {
        AppTextField(
            query,
            { viewModel.query.value = it },
            stringResource(R.string.search_hint),
            imeAction = ImeAction.Search,
        )
        val r = results ?: return@FormScreen
        if (r.empty) {
            EmptyState(AppIcons.Search, stringResource(R.string.search_none))
            return@FormScreen
        }
        Hits(R.string.search_exercises, AppIcons.Library, r.exercises, onOpenExercise)
        Hits(R.string.search_routines, AppIcons.Train, r.routines, onOpenRoutine)
        Hits(R.string.search_sessions, AppIcons.History, r.sessions, onOpenSession)
    }
}

@Composable
private fun Hits(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    hits: List<SearchHit>,
    onOpen: (String) -> Unit,
) {
    if (hits.isEmpty()) return
    SectionTitle(stringResource(title))
    GroupList {
        hits.forEachIndexed { index, hit ->
            if (index > 0) GroupDivider()
            val day = hit.time.takeIf { it > 0 }?.let(::formatDay)
            val detail = listOfNotNull(day, hit.detail.take(DETAIL).ifBlank { null }).joinToString(" · ")
            GroupRow(
                hit.title,
                supporting = detail.ifBlank { null },
                icon = if (hit.isOwn) AppIcons.OwnExercise else icon,
                onClick = { onOpen(hit.id) },
                trailing = if (hit.isOwn) ownMark else null,
            )
        }
    }
}

private val ownMark: @Composable RowScope.() -> Unit = { OwnExerciseMark() }

private fun formatDay(ms: Long): String =
    Instant
        .ofEpochMilli(ms)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

private const val DETAIL = 80
