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
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.SportCalculators
import java.util.Locale
import kotlin.math.roundToInt

/** Jump height from the time in the air, read from a slow motion video. */
@Composable
fun JumpCalculatorSheet(onDismiss: () -> Unit) {
    var flight by rememberSaveable { mutableStateOf<Int?>(null) }
    AppBottomSheet(stringResource(R.string.jump_title), onDismiss) {
        Note(stringResource(R.string.jump_help))
        NumberField(flight, stringResource(R.string.jump_flight), { flight = it.toIntOrNull() })
        SportCalculators.jumpHeightM(flight)?.let {
            Result(stringResource(R.string.jump_result, it * CM))
        }
        Note(stringResource(R.string.jump_source))
    }
}

/** Critical swim speed from two all-out trials. */
@Composable
fun SwimCalculatorSheet(onDismiss: () -> Unit) {
    var short by rememberSaveable { mutableStateOf<Int?>(null) }
    var long by rememberSaveable { mutableStateOf<Int?>(null) }
    AppBottomSheet(stringResource(R.string.swim_title), onDismiss) {
        Note(stringResource(R.string.swim_help))
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            val half = Modifier.weight(1f)
            NumberField(short, stringResource(R.string.swim_200), { short = it.toIntOrNull() }, half)
            NumberField(long, stringResource(R.string.swim_400), { long = it.toIntOrNull() }, half)
        }
        SportCalculators.swimPacePer100(short, long)?.let {
            val total = it.roundToInt()
            val clock = String.format(Locale.US, "%d:%02d", total / MINUTE, total % MINUTE)
            Result(stringResource(R.string.swim_result, clock))
        }
        Note(stringResource(R.string.swim_source))
    }
}

@Composable
private fun Note(text: String) {
    Text(text, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
}

@Composable
private fun Result(text: String) {
    Text(text, style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
}

private const val CM = 100.0
private const val MINUTE = 60
