package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure

/** What an exercise measures. [perSide] is null where sides cannot be changed (a live session). */
data class MeasureChoice(
    val measures: Set<Measure>,
    val loadType: LoadType,
    val loadCount: Int?,
    val perSide: Boolean?,
)

/** Modal to choose what is measured, per side or not, and the kind of weight (19h). */
@Composable
fun MeasureSheet(
    choice: MeasureChoice,
    onChange: (MeasureChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    val measures = choice.measures
    AppBottomSheet(stringResource(R.string.measures_title), onDismiss) {
        Chips {
            Measure.entries.forEach { m ->
                AppChip(stringResource(measureLabel(m)), m in measures, {
                    val next = if (m in measures) measures - m else measures + m
                    // At least one datum stays: an empty choice would fall back to the proposal.
                    if (next.isNotEmpty()) onChange(choice.copy(measures = next))
                })
            }
            choice.perSide?.let { perSide ->
                AppChip(stringResource(R.string.measures_per_side), perSide, {
                    onChange(choice.copy(perSide = !perSide))
                })
            }
        }
        if (Measure.LOAD in measures) {
            val chosen = choice.loadType
            Label(stringResource(R.string.measures_load_type))
            Chips {
                LoadType.entries.forEach { type ->
                    AppChip(stringResource(loadTypeLabel(type)), type == chosen, {
                        onChange(choice.copy(loadType = type, loadCount = choice.loadCount.takeIf { type.paired }))
                    })
                }
            }
            if (chosen.paired) {
                Label(stringResource(R.string.measures_load_count))
                Chips {
                    listOf(1, 2).forEach { count ->
                        AppChip(count.toString(), (choice.loadCount ?: 2) == count, {
                            onChange(choice.copy(loadCount = count))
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
