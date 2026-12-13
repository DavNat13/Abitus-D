package com.abitusd.app.feature.workout.ui.active

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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

/** Active session on one screen: header, tools, every exercise as a card and the clock. */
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
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var clock by rememberSaveable { mutableStateOf(false) }
    var seen by rememberSaveable { mutableIntStateOf(-1) }
    var amrap by rememberSaveable { mutableStateOf<String?>(null) }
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
        val sets = s.blocks.flatMap { it.sets }
        val done = sets.count { it.completedAt != null }
        SessionHeader(session?.title.orEmpty(), session?.startedAt, done, sets.size, leave) {
            if (session != null) ask = Ask.FINISH
        }
        // The one the athlete opened; else the first with work left. Empty means all folded.
        val open = opened ?: s.blocks.firstOrNull { !it.finished }?.exercise?.id
        SessionTools(
            onClock = { clock = true },
            onPlates = {
                val block = s.blocks.firstOrNull { it.exercise.id == open } ?: s.blocks.firstOrNull()
                plates = block?.sets?.firstOrNull()?.loadKg ?: 0.0
            },
            onAdd = { picking = true },
            onHistory = { ask = Ask.HISTORY }.takeIf { s.canUndo || s.canRedo },
        )
        if (!s.loading && s.blocks.isEmpty()) {
            val add = stringResource(R.string.workout_add_exercise)
            EmptyState(AppIcons.Train, stringResource(R.string.workout_no_exercises), actionLabel = add, onAction = {
                picking = true
            })
            Spacer(Modifier.weight(1f))
        } else {
            ExerciseList(s, viewModel, open, { opened = it }, { group ->
                amrap = group.id
                clock = true
                scope.launch { viewModel.rest.start(group.timeCapS ?: 0, group.code, amrap = true) }
            }, Modifier.weight(1f))
        }
        s.restEndsAt?.let { RestBar(it, { clock = true }, { scope.launch { viewModel.rest.skip() } }) }
    }
    // The clock shows itself when the routine starts and every time a new rest begins.
    val done = s.blocks.sumOf { it.done }
    var counted by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(s.loading, done) {
        if (s.loading) return@LaunchedEffect
        val latest = s.blocks.flatMap { it.sets }.maxByOrNull { it.completedAt ?: 0 }
        if (counted in 0 until done) latest?.let { set -> s.nextInSuperset(set.sessionExerciseId)?.let { opened = it } }
        counted = done
    }
    LaunchedEffect(s.loading, done, s.restEndsAt) {
        if (s.loading) return@LaunchedEffect
        if (seen < 0) {
            clock = done == 0
            seen = done
        } else if (done > seen && s.restEndsAt != null) {
            clock = true
            seen = done
        } else if (done < seen) {
            seen = done
        }
    }
    if (clock) {
        ClockSheet(
            session?.startedAt,
            s.restEndsAt,
            s.restTotalS,
            s.blocks,
            viewModel.rest.log::entries,
            s.groups.firstOrNull { it.id == amrap },
            ClockActions(
                onAdjust = { scope.launch { viewModel.rest.adjust(it) } },
                onPause = { scope.launch { viewModel.rest.togglePause() } },
                onRestart = { scope.launch { viewModel.rest.restart() } },
                onSkip = {
                    clock = false
                    amrap = null
                    scope.launch { viewModel.rest.skip() }
                },
                onStart = {
                    amrap = null
                    scope.launch { viewModel.rest.start(it, "") }
                },
                onRound = { amrap?.let { id -> scope.launch { viewModel.groups.addRound(id) } } },
                onDismiss = { clock = false },
            ),
        )
    }
    SessionQuestions(ask, s, viewModel, { ask = Ask.NONE }, onBack) { session?.let { onFinish(it.id) } }
    plates?.let { PlateCalculatorSheet(it) { plates = null } }
}
