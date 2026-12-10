package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing

/** Editable targets of one planned exercise: a SectionCard with one compact row per target. */
@Composable
internal fun TargetsGrid(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    SectionCard(stringResource(R.string.routine_targets), icon = SetIcons.Target) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            SetsRow(item, onEdit)
            RepsRow(item, onEdit)
            LoadRow(item, onEdit)
            RirRow(item, onEdit)
            RpeRow(item, onEdit)
            RestRow(item, onEdit)
            GroupRow(item, onEdit)
        }
    }
}
