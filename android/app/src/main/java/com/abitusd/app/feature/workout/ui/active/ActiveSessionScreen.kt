package com.abitusd.app.feature.workout.ui.active

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.library.ui.list.LibraryScreen
import kotlinx.coroutines.launch

/** Active session: one exercise per page (swipe), header with time and actions, rest bar. */
@Composable
fun ActiveSessionScreen(
    onBack: () -> Unit,
    onFinish: (String) -> Unit,
    viewModel: ActiveSessionViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val session = s.session
    var ask by rememberSaveable { mutableStateOf(Ask.NONE) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var plates by remember { mutableStateOf<Double?>(null) }
    if (picking) {
        BackHandler { picking = false }
        LibraryScreen(onOpenExercise = {
            val id = session?.id
            if (id != null) scope.launch { viewModel.exercises.add(id, it) }
            picking = false
        }, onCreateExercise = {}, showCreate = false)
        return
    }
    // Back keeps the session running; it asks so nobody thinks it was closed or lost.
    val leave = { if (session != null) ask = Ask.LEAVE else onBack() }
    BackHandler(onBack = leave)
    com.abitusd.app.feature.settings.ui
        .SessionKeepScreenOn()
    Column(
        Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SessionHeader(session?.title.orEmpty(), leave)
        SessionPages(s, viewModel, { picking = true }) { plates = it }
        s.restEndsAt?.let { endsAt ->
            RestBar(endsAt, s.restTotalS, {
                scope.launch { viewModel.rest.addFifteen() }
            }, { scope.launch { viewModel.rest.skip() } })
        }
        SessionBottomBar(
            startedAt = session?.startedAt,
            onHistory = { ask = Ask.HISTORY }.takeIf { s.canUndo || s.canRedo },
            onMap = { ask = Ask.MAP },
            onFinish = { if (session != null) ask = Ask.FINISH },
        )
    }
    SessionQuestions(ask, s, viewModel, { ask = Ask.NONE }, onBack) { session?.let { onFinish(it.id) } }
    ExerciseMap(ask == Ask.MAP, s, viewModel, { ask = Ask.NONE }) {
        ask = Ask.NONE
        picking = true
    }
    plates?.let { PlateCalculatorSheet(it) { plates = null } }
}

/** The exercise pages, or the empty state with Add exercise; [onPlates] opens the calculator. */
@Composable
private fun ColumnScope.SessionPages(
    s: ActiveSessionState,
    viewModel: ActiveSessionViewModel,
    onAdd: () -> Unit,
    onPlates: (Double) -> Unit,
) {
    if (!s.loading && s.blocks.isEmpty()) {
        val add = stringResource(R.string.workout_add_exercise)
        EmptyState(AppIcons.Train, stringResource(R.string.workout_no_exercises), actionLabel = add, onAction = {
            onAdd()
        })
    } else if (s.blocks.isNotEmpty()) {
        val pager = rememberPagerState(initialPage = s.index) { s.blocks.size }
        LaunchedEffect(pager) { snapshotFlow { pager.settledPage }.collect(viewModel::select) }
        LaunchedEffect(s.index) { if (pager.settledPage != s.index) pager.animateScrollToPage(s.index) }
        // Pages are keyed by exercise, so reordering keeps the exercise on screen.
        val keyOf = { page: Int -> s.blocks[page].exercise.id }
        HorizontalPager(pager, Modifier.weight(1f), beyondViewportPageCount = 1, key = keyOf) {
            val block = s.blocks[it]
            ExercisePage(block, it, s.blocks.size, viewModel) { onPlates(block.sets.firstOrNull()?.loadKg ?: 0.0) }
        }
    }
    if (s.blocks.isEmpty()) Spacer(Modifier.weight(1f))
}
