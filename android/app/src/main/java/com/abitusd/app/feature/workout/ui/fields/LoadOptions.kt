package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure

/** Kind of weight, how many implements and whether the set is per side. */
@Composable
fun LoadOptions(
    choice: MeasureChoice,
    onChange: (MeasureChoice) -> Unit,
) {
    if (Measure.LOAD in choice.measures) {
        val chosen = choice.loadType
        Label(stringResource(R.string.measures_kind))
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
    choice.perSide?.let { perSide ->
        Chips {
            AppChip(stringResource(R.string.measures_per_side), perSide, {
                onChange(choice.copy(perSide = !perSide))
            })
        }
    }
}

/** A chip that turns one measure on or off; at least one datum stays chosen. */
@Composable
fun MeasureChip(
    measure: Measure,
    choice: MeasureChoice,
    onChange: (MeasureChoice) -> Unit,
) {
    val on = measure in choice.measures
    AppChip(stringResource(measureLabel(measure)), on, {
        val next = if (on) choice.measures - measure else choice.measures + measure
        // An empty choice would fall back to the proposal of the exercise type.
        if (next.isNotEmpty()) onChange(choice.copy(measures = next))
    })
}

@Composable
private fun Label(text: String) {
    Text(text, style = AppTheme.typography.label, color = AppTheme.colors.textSecondary)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Chips(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) { content() }
}
