package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.ui.fields.loadTypeLabel
import com.abitusd.app.feature.workout.ui.fields.measureLabel

/** Modal to choose what is measured, per side or not, and the kind of weight (19h). */
@Composable
internal fun MeasureSheet(
    item: RoutineExerciseEntity,
    profile: ExerciseProfile,
    onEdit: Edit,
    onDismiss: () -> Unit,
) {
    val measures = Measures.of(item.measures, profile.metricType)
    AppBottomSheet(stringResource(R.string.measures_title), onDismiss) {
        Chips {
            Measure.entries.forEach { m ->
                AppChip(stringResource(measureLabel(m)), m in measures, {
                    val next = if (m in measures) measures - m else measures + m
                    // At least one datum stays: an empty choice would fall back to the proposal.
                    if (next.isNotEmpty()) onEdit { it.copy(measures = Measures.encode(next)) }
                })
            }
            AppChip(stringResource(R.string.measures_per_side), item.perSide, {
                onEdit { it.copy(perSide = !it.perSide) }
            })
        }
        if (Measure.LOAD in measures) {
            val chosen = LoadType.of(item.loadType, profile.equipment, profile.usesBodyweight)
            Label(stringResource(R.string.measures_load_type))
            Chips {
                LoadType.entries.forEach { type ->
                    AppChip(stringResource(loadTypeLabel(type)), type == chosen, {
                        onEdit { it.copy(loadType = type.key, loadCount = it.loadCount.takeIf { type.paired }) }
                    })
                }
            }
            if (chosen.paired) {
                Label(stringResource(R.string.measures_load_count))
                Chips {
                    listOf(1, 2).forEach { count ->
                        AppChip(count.toString(), (item.loadCount ?: 2) == count, {
                            onEdit { it.copy(loadCount = count) }
                        })
                    }
                }
            }
        }
        AppButton(stringResource(R.string.plan_done), onDismiss, icon = AppIcons.Check)
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = AppTheme.typography.label, color = AppTheme.colors.textSecondary)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) { content() }
}
