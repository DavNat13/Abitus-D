package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.PlateCalculator

/**
 * Plates per side for a total barbell weight: a one-line help, both weights in the app's number
 * format (decimal comma in Spanish) and a clear message when no plates are needed.
 */
@Composable
fun PlateCalculatorSheet(
    initialKg: Double?,
    onDismiss: () -> Unit,
) {
    var target by remember { mutableStateOf<Double?>(initialKg?.takeIf { it > 0.0 } ?: DEFAULT_TARGET) }
    var bar by remember { mutableStateOf<Double?>(DEFAULT_BAR) }
    AppBottomSheet(stringResource(R.string.plate_calculator), onDismiss) {
        val help = stringResource(R.string.plate_help)
        Text(help, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            val half = Modifier.weight(1f)
            NumberField(target, stringResource(R.string.plate_target), { target = it.toDoubleOrNull() }, half, true)
            NumberField(bar, stringResource(R.string.plate_bar), { bar = it.toDoubleOrNull() }, half, true)
        }
        val total = target ?: 0.0
        val barKg = bar ?: 0.0
        if (total <= barKg) {
            InlineEmpty(AppIcons.Calculator, stringResource(R.string.plate_empty))
            return@AppBottomSheet
        }
        val result = PlateCalculator.perSide(total, barKg)
        val perSide = stringResource(R.string.plate_per_side, result.perSide.joinToString(" + ") { formatKg(it) })
        PlateBar(result.perSide, perSide)
        InfoPill(perSide, emphasized = true)
        if (!result.exact(total)) InfoPill(stringResource(R.string.plate_not_exact, formatKg(result.reachedKg)))
    }
}

/** Undo and redo of the last set change in a sheet, so no floating menu covers the exercise (19e F). */
@Composable
internal fun HistorySheet(
    canUndo: Boolean,
    canRedo: Boolean,
    onHistory: (redo: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(stringResource(R.string.history_title), onDismiss) {
        if (canUndo) {
            AppButton(stringResource(R.string.workout_undo), {
                onHistory(false)
                onDismiss()
            }, style = AppButtonStyle.Tonal, icon = AppIcons.Undo)
        }
        if (canRedo) {
            AppButton(stringResource(R.string.workout_redo), {
                onHistory(true)
                onDismiss()
            }, style = AppButtonStyle.Tonal, icon = AppIcons.Redo)
        }
    }
}

private const val DEFAULT_TARGET = 60.0
private const val DEFAULT_BAR = 20.0
