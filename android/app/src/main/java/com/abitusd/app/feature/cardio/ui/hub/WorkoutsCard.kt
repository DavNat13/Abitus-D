package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.CardioWorkout
import com.abitusd.app.feature.cardio.domain.WorkoutTemplates
import com.abitusd.app.feature.cardio.ui.WorkoutLabels

/** Intervals, fartlek and the 5 or 10 km plans; picking one shows its detail before anything starts. */
@Composable
fun WorkoutsCard(
    onPlans: () -> Unit,
    onStart: (CardioWorkout) -> Unit,
) {
    val context = LocalContext.current
    var chosen by remember { mutableStateOf<CardioWorkout?>(null) }
    SectionTitle(stringResource(R.string.workout_section))
    GroupList {
        WorkoutTemplates.presets.forEach { w ->
            GroupRow(WorkoutLabels.name(context, w.key), icon = AppIcons.Timer, onClick = { chosen = w })
            GroupDivider()
        }
        GroupRow(
            stringResource(R.string.plan_entry),
            supporting = stringResource(R.string.plan_entry_hint),
            icon = AppIcons.Calendar,
            onClick = onPlans,
        )
    }
    chosen?.let { w ->
        WorkoutDetailSheet(
            WorkoutLabels.name(context, w.key),
            WorkoutBrief.of(w),
            w.steps,
            onContinue = {
                chosen = null
                onStart(w)
            },
            onDismiss = { chosen = null },
        )
    }
}
