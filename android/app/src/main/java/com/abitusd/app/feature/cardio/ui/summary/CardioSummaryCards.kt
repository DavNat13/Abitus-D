package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.ui.CardioFormat

/** Fastest 1, 5 and 10 km and half marathon inside this activity. */
@Composable
fun BestEffortsCard(json: String) {
    val efforts = CardioSummaries.decode(json)
    if (efforts.isEmpty()) return
    SectionCard(stringResource(R.string.cardio_best_efforts), icon = AppIcons.Favorite) {
        efforts.forEach {
            val name =
                when (it.m) {
                    1000.0 -> R.string.cardio_effort_1k
                    5000.0 -> R.string.cardio_effort_5k
                    10_000.0 -> R.string.cardio_effort_10k
                    else -> R.string.cardio_effort_half
                }
            Line(stringResource(name), CardioFormat.duration(Math.round(it.s)))
        }
    }
}

/** A label on the left and its value on the right. */
@Composable
fun Line(
    label: String,
    value: String,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        Text(value, style = AppTheme.typography.titleMedium, color = AppTheme.colors.textPrimary)
    }
}

/** Value text for a GroupRow trailing slot. */
@Composable
fun Value(text: String) {
    Text(text, style = AppTheme.typography.titleMedium, color = AppTheme.colors.textPrimary)
}
