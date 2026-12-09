package com.abitusd.app.feature.workout.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.STACK_SCALE
import com.abitusd.app.core.designsystem.component.StatTile
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.ui.active.formatKg

/**
 * The session in large figures (redesign 19c): minutes, sets and, when there was load, volume.
 * Two tiles per row; one per row with enlarged text.
 */
@Composable
internal fun SummaryStats(
    minutes: Int,
    volumeKg: Double,
    sets: Int,
) {
    val tiles =
        buildList<Triple<Int, Int, String>> {
            add(Triple(R.string.progress_minutes, AppIcons.Timer, minutes.toString()))
            add(Triple(R.string.progress_sets, AppIcons.Train, sets.toString()))
            if (volumeKg > 0.0) add(Triple(R.string.progress_volume, AppIcons.Weight, formatKg(volumeKg)))
        }
    // Two tiles per row at most, so labels such as "Minutos" or "Volumen (kg)" never break inside
    // a word (19e F); one per row with enlarged text.
    val columns = if (LocalDensity.current.fontScale > STACK_SCALE) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        tiles.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                row.forEach { (label, icon, value) ->
                    StatTile(stringResource(label), value, Modifier.weight(1f).fillMaxHeight(), icon = icon)
                }
                if (row.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}
