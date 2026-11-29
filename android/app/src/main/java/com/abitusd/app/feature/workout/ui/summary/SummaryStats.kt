package com.abitusd.app.feature.workout.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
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
 * Tiles share one row and stack with enlarged text.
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
    if (LocalDensity.current.fontScale > STACK_SCALE) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            tiles.forEach { (label, icon, value) -> StatTile(stringResource(label), value, icon = icon) }
        }
    } else {
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            tiles.forEach { (label, icon, value) ->
                StatTile(stringResource(label), value, Modifier.weight(1f).fillMaxHeight(), icon = icon)
            }
        }
    }
}
