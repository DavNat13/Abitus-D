package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.DisciplineIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Head of the exercise card: discipline icon, position, name, progress, last time and target. */
@Composable
internal fun ExerciseHeader(
    block: ExerciseBlock,
    position: Int,
    total: Int,
) {
    val colors = AppTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(DisciplineIcons.of(block.iconKey))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.workout_exercise_of, position + 1, total),
                style = AppTheme.typography.label,
                color = colors.primary,
            )
            Text(
                block.name,
                style = AppTheme.typography.titleLarge,
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
    }
    Text(
        stringResource(R.string.workout_sets_done, block.done, block.sets.size),
        style = AppTheme.typography.label,
        color = if (block.finished) colors.successText else colors.textSecondary,
    )
    InfoPill(lastTimeText(block.lastTime), emphasized = block.lastTime.isNotEmpty())
    block.target?.let { target ->
        targetText(target)?.let { Strip(SetIcons.Target, it, colors.primaryContainer, colors.onPrimaryContainer) }
        target.notes.takeIf { it.isNotEmpty() }?.let {
            IconText(AppIcons.Notes, stringResource(R.string.card_routine_note, it))
        }
    }
    if (block.finished) {
        Strip(SetIcons.Done, stringResource(R.string.card_exercise_done), colors.successContainer, colors.successText)
    }
}

/** A tinted line with an icon: "A levantar hoy: ..." or "Ejercicio completado". */
@Composable
private fun Strip(
    icon: Int,
    text: String,
    container: Color,
    content: Color,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(container, AppShapes.field)
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(AppSizes.iconSmall), tint = content)
        Text(text, style = AppTheme.typography.label, color = content)
    }
}

@Composable
private fun lastTimeText(sets: List<SetEntity>): String {
    // Sets without any value say nothing, so they never leave an empty "Last time:".
    val values = sets.map { setValue(it) }.filter { it.isNotBlank() }
    if (values.isEmpty()) return stringResource(R.string.workout_last_none)
    return stringResource(R.string.workout_last_time, values.joinToString(", "))
}
