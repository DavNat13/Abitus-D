package com.abitusd.app.feature.workout.ui.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.LoadShare
import com.abitusd.app.feature.workout.domain.LoadTable
import java.text.NumberFormat

/** Percentages and competition attempts from a set the athlete already did. */
@Composable
fun LoadCalculatorSheet(onDismiss: () -> Unit) {
    var kg by rememberSaveable { mutableStateOf<Double?>(null) }
    var reps by rememberSaveable { mutableStateOf<Int?>(1) }
    AppBottomSheet(stringResource(R.string.load_calc_title), onDismiss) {
        val secondary = AppTheme.colors.textSecondary
        Text(stringResource(R.string.load_calc_help), style = AppTheme.typography.body, color = secondary)
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            val half = Modifier.weight(1f)
            NumberField(kg, stringResource(R.string.load_calc_weight), { kg = it.toDoubleOrNull() }, half, true)
            NumberField(reps, stringResource(R.string.load_calc_reps), { reps = it.toIntOrNull() }, half)
        }
        val max = LoadTable.oneRm(kg ?: 0.0, reps ?: 0) ?: return@AppBottomSheet
        val number = NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }
        Text(
            stringResource(R.string.load_calc_max, number.format(max)),
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.textPrimary,
        )
        SectionTitle(stringResource(R.string.load_calc_attempts))
        Shares(LoadTable.attempts(max), number)
        Text(stringResource(R.string.load_calc_note), style = AppTheme.typography.caption, color = secondary)
        SectionTitle(stringResource(R.string.load_calc_table))
        Shares(LoadTable.table(max), number)
    }
}

@Composable
private fun Shares(
    shares: List<LoadShare>,
    number: NumberFormat,
) = GroupList {
    shares.forEachIndexed { index, share ->
        if (index > 0) GroupDivider()
        GroupRow(
            stringResource(R.string.load_calc_kg, number.format(share.kg)),
            supporting = stringResource(R.string.load_calc_percent, share.percent),
        )
    }
}
