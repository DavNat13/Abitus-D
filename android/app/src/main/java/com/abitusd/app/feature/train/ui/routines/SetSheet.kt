package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice

/** Everything of one planned set in a single sheet, with nothing folded away (19j). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SetSheet(
    name: String,
    sets: List<PlannedSet>,
    index: Int,
    choice: MeasureChoice,
    onChoice: (MeasureChoice) -> Unit,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    val set = sets.getOrNull(index) ?: return
    val change: ((PlannedSet) -> PlannedSet) -> Unit = { f ->
        onSets(sets.mapIndexed { i, s -> if (i == index) f(s) else s })
    }
    val colors = AppTheme.colors
    ModalBottomSheet(
        onDismissRequest = { onIndex(null) },
        modifier = Modifier.statusBarsPadding(),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = AppShapes.sheet,
        containerColor = colors.background,
        contentColor = colors.textPrimary,
        scrimColor = colors.ink.copy(alpha = SCRIM_ALPHA),
        dragHandle = null,
    ) {
        SetSheetHero(name, sets, index, onSets, onIndex)
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            ValueCards(index, set, choice, onChoice, change)
            RestCard(index, set.restS) { rest -> change { it.copy(restS = rest) } }
            SetTypeCard(set.type) { type -> change { it.copy(type = type) } }
            MeasuresCard(choice, onChoice)
            SetActions(sets, index, onSets, onIndex)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.sm)
                .navigationBarsPadding(),
        ) {
            AppButton(stringResource(R.string.plan_done), { onIndex(null) }, icon = AppIcons.Check)
        }
    }
}

private const val SCRIM_ALPHA = 0.4f
