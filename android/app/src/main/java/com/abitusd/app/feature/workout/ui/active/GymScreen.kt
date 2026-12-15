package com.abitusd.app.feature.workout.ui.active

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.GymMode
import com.abitusd.app.feature.workout.domain.LoadSuggestion
import com.abitusd.app.feature.workout.domain.UnusualSet

/** Distraction free mode: the set in hand, its rest and what follows. The screen stays on. */
// One screen with three states: set, rest and done.
@Suppress("CyclomaticComplexMethod")
@Composable
internal fun GymScreen(
    s: ActiveSessionState,
    viewModel: ActiveSessionViewModel,
    onExit: () -> Unit,
) {
    BackHandler(onBack = onExit)
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    val haptics = LocalHapticFeedback.current
    var doubting by rememberSaveable { mutableStateOf<String?>(null) }
    var ignored by rememberSaveable { mutableStateOf<String?>(null) }
    var tapped by rememberSaveable { mutableStateOf(0L) }
    val last = s.blocks.flatMap { it.sets }.filter { it.completedAt != null }.maxByOrNull { it.completedAt ?: 0 }
    val focus =
        GymMode.focus(
            s.blocks.map { it.exercise.id },
            s.blocks.filterNot { it.finished }.map { it.exercise.id }.toSet(),
            last?.sessionExerciseId,
            last?.let { s.nextInSuperset(it.sessionExerciseId) },
        )
    val block = s.blocks.firstOrNull { it.exercise.id == focus }
    val set = block?.sets?.firstOrNull { it.completedAt == null }
    val number = block?.sets?.indexOfFirst { it.id == set?.id }?.plus(1) ?: 0
    val now = rememberNow()
    val left = s.restEndsAt?.let { restLeft(it, now) } ?: 0L
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        IconButton(onExit, Modifier.align(Alignment.Start)) {
            Icon(painterResource(AppIcons.Close), stringResource(R.string.gym_exit), tint = colors.textPrimary)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm, Alignment.CenterVertically),
        ) {
            if (block == null || set == null) {
                val done = stringResource(R.string.gym_done)
                Text(done, style = AppTheme.typography.headline, color = colors.textPrimary)
            } else if (left > 0) {
                val next = listOf(block.name, setValue(set)).filter { it.isNotBlank() }.joinToString(", ")
                GymRest(left, s.restTotalS, next) { viewModel.adjustRest(it) }
            } else {
                Text(
                    block.name,
                    Modifier.semantics { heading() },
                    style = AppTheme.typography.headline,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.gym_set_of, number, block.sets.size),
                    style = AppTheme.typography.body,
                    color = colors.textSecondary,
                )
                GymSet(set, number, block, { viewModel.edit(set, it) }) { viewModel.fail(set, set.notes) }
                LoadSuggestion.next(block.sets, block.target)
                    ?.takeIf { it.setId == set.id && ignored != "${it.setId}:${it.kg}" }
                    ?.let {
                        val use = { viewModel.edit(set, withLoad(it)) }
                        LoadSuggestionNote(it, use) { ignored = "${it.setId}:${it.kg}" }
                    }
            }
        }
        val label =
            when {
                set == null -> R.string.gym_back
                left > 0 -> R.string.rest_skip
                else -> R.string.gym_complete
            }
        AppButton(stringResource(label), {
            val time = System.currentTimeMillis()
            when {
                // A wet or shaky hand often taps twice: the second one must not log or skip anything.
                time - tapped < DOUBLE_TAP_MS -> Unit
                set == null || block == null -> onExit()
                left > 0 -> viewModel.skipRest()
                UnusualSet.check(set, block.lastTime + block.sets) != null -> doubting = set.id
                else -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.confirm(set)
                }
            }
            tapped = time
        }, Modifier.heightIn(min = BIG.dp), icon = if (set != null && left <= 0) AppIcons.Check else null)
    }
    s.blocks.flatMap { it.sets }.firstOrNull { it.id == doubting }?.let { doubted ->
        val earlier = s.blocks.first { it.exercise.id == doubted.sessionExerciseId }.let { it.lastTime + it.sets }
        UnusualSetDialog(doubted, earlier, { viewModel.confirm(doubted) }) { doubting = null }
    }
}

private const val BIG = 72
private const val DOUBLE_TAP_MS = 900L
