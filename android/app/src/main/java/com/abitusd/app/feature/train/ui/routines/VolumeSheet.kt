package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.designsystem.component.NavRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.SectionHeader
import com.abitusd.app.core.designsystem.component.VolumeBars
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.ui.body.BodyMap
import com.abitusd.app.feature.train.data.VolumeRow
import com.abitusd.app.feature.train.data.VolumeZone

/** A row with the total of planned sets; the sheet shows where on the body they land. */
@Composable
internal fun VolumeRowButton(
    rows: List<VolumeRow>,
    sets: Int,
    female: Boolean,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val count = pluralStringResource(R.plurals.volume_sets, sets, sets.toString())
    NavRow(stringResource(R.string.routine_volume_row, count), { open = true })
    if (open) {
        val title = stringResource(R.string.routine_volume_title)
        VolumeSheet(title, stringResource(R.string.routine_volume_help), rows, female, { open = false })
    }
}

/** Body figures and zone lists; [targets] draws the weekly band and [extra] goes at the end. */
@Composable
internal fun VolumeSheet(
    title: String,
    help: String,
    rows: List<VolumeRow>,
    female: Boolean,
    onDismiss: () -> Unit,
    targets: Map<Int, IntRange> = emptyMap(),
    extra: @Composable () -> Unit = {},
) {
    val colors = AppTheme.colors
    val top = rows.maxOf { it.sets }.coerceAtLeast(1.0)
    val byKey = rows.associateBy { it.key }
    // More sets, deeper blue; muscles the routine does not touch stay grey.
    val colorOf = { key: String ->
        byKey[key]?.let { lerp(colors.primaryContainer, colors.primary, (it.sets / top).toFloat()) }
    }
    AppBottomSheet(title, onDismiss) {
        Text(
            help,
            style = AppTheme.typography.body,
            color = colors.textSecondary,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            listOf(true to R.string.routine_volume_front, false to R.string.routine_volume_back).forEach { (front, label) ->
                Column(Modifier.weight(1f)) {
                    BodyMap(female, front, colorOf, null, stringResource(label), {}, height = AppSizes.bodyMapSmall)
                }
            }
        }
        VolumeZone.entries.forEach { zone ->
            val inZone = rows.filter { it.zone == zone }
            if (inZone.isNotEmpty()) {
                // No zone total: one set counts for several muscles, so adding them would overstate it.
                SectionHeader(stringResource(zone.label))
                VolumeBars(inZone.map { it.name to it.sets }, targets = inZone.map { targets[it.id] })
            }
        }
        extra()
    }
}
