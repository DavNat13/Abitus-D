package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.summary.Value
import java.time.Instant
import java.time.ZoneId

/** Running records across all runs (11c): 1, 5 and 10 km and half marathon; opens the run. */
@Composable
fun RecordsCard(
    records: List<RunRecord>,
    onOpen: (String) -> Unit,
) {
    if (records.isEmpty()) return
    SectionTitle(stringResource(R.string.cardio_records))
    GroupList {
        records.forEachIndexed { i, r ->
            if (i > 0) GroupDivider()
            val date = Instant.ofEpochMilli(r.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
            GroupRow(
                stringResource(effortName(r.distanceM)),
                supporting = dayLabel(date),
                icon = AppIcons.Favorite,
                onClick = { onOpen(r.sessionId) },
                trailing = { Value(CardioFormat.duration(Math.round(r.seconds))) },
            )
        }
    }
}

/** Name of a standard distance (1, 5 and 10 km and half marathon). */
fun effortName(m: Double): Int =
    when (m) {
        CardioFormat.KM_1 -> R.string.cardio_effort_1k
        CardioFormat.KM_5 -> R.string.cardio_effort_5k
        CardioFormat.KM_10 -> R.string.cardio_effort_10k
        else -> R.string.cardio_effort_half
    }
