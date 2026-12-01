package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import java.time.Instant
import java.time.ZoneId

/** One past activity in the cardio history. */
@Composable
internal fun HistoryItem(
    row: CardioHistoryRow,
    unit: DistanceUnit,
    onClick: () -> Unit,
) {
    val date = Instant.ofEpochMilli(row.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
    val t = row.track
    val meta =
        stringResource(
            R.string.cardio_history_meta,
            dayLabel(date),
            CardioFormat.distance(t.distanceM, unit),
            stringResource(CardioLabels.unit(unit)),
            CardioFormat.duration(t.movingDurationS.toLong()),
        )
    ListItemCard(row.title, onClick, icon = AppIcons.History, meta = meta)
}
