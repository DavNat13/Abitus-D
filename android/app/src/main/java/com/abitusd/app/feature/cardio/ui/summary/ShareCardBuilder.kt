package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/**
 * The share card of this activity: figures (distance, pace, duration, then the extras), place, route, the live
 * figures of the video. Figures without data are left out; the title is only the person's own name.
 */
@Composable
fun rememberShareCard(
    row: CardioHistoryRow,
    unit: DistanceUnit,
    date: String,
): ShareCard {
    val context = LocalContext.current
    val t = row.track
    val start = PolylineCodec.decode(t.polyline).firstOrNull()
    val place by produceState<String?>(null, row.sessionId) {
        value = start?.let { ShareCity.nameAt(context, it.first, it.second) }
    }
    val unitLabel = stringResource(CardioLabels.unit(unit))
    val paceUnit = stringResource(CardioLabels.paceUnit(unit))
    val watermark = stringResource(R.string.share_watermark)
    val pace = t.avgPaceSPerKm
    val figures =
        buildList {
            add(ShareFigure(stringResource(R.string.cardio_distance), CardioFormat.distance(t.distanceM, unit), unitLabel))
            if (pace != null) {
                add(ShareFigure(stringResource(R.string.cardio_pace_label), CardioFormat.pace(pace, unit), paceUnit))
            }
            add(ShareFigure(stringResource(R.string.share_label_duration), CardioFormat.duration(t.movingDurationS.toLong())))
        }
    val profile = CardioSummaries.decodeProfile(t.profile)
    val maxAltitude = profile.mapNotNull { it.a }.maxOrNull()
    val extra =
        buildList {
            t.elevationGainM?.let {
                add(ShareFigure(stringResource(R.string.share_label_gain), stringResource(R.string.share_value_meters, it.roundToInt())))
            }
            maxAltitude?.let {
                add(ShareFigure(stringResource(R.string.share_label_max_altitude), stringResource(R.string.share_value_meters, it.roundToInt())))
            }
            add(ShareFigure(stringResource(R.string.share_label_total_duration), CardioFormat.duration(t.durationS.toLong())))
        }
    val unitM = if (unit == DistanceUnit.KM) CardioSummaries.KM else UnitConversion.METERS_PER_MILE
    val splits =
        CardioSummaries.splitsIn(CardioSummaries.decode(t.splits), unitM).filter { it.distanceM > 0 && it.seconds > 0 }.map { s ->
            ShareSplit(s.index.toString(), s.seconds * CardioSummaries.KM / s.distanceM, unit)
        }
    val startAt = Instant.ofEpochMilli(row.startedAt).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val startLabel = stringResource(R.string.share_label_start_time)
    val splitsTitle = stringResource(if (unit == DistanceUnit.KM) R.string.share_title_splits else R.string.share_title_splits_mi)
    val automatic = automaticTitles(context)
    return remember(row.sessionId, row.title, unit, date, place, figures, extra, watermark, splits, startLabel) {
        ShareCard(
            title = if (isPlanTitle(context, row.title)) "" else customTitle(row.title, automatic),
            date = date,
            figures = figures,
            polyline = t.polyline,
            watermark = watermark,
            place = place.orEmpty(),
            profile = profile,
            live = liveFigures(context, unit),
            id = row.sessionId,
            extra = extra,
            logos = ShareLogos.from(context),
            startTime = startAt.format(TIME),
            weekday = startAt.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase(Locale.getDefault()),
            dayNumber = startAt.dayOfMonth.toString(),
            startLabel = startLabel,
            splitsTitle = splitsTitle,
            splits = splits,
        )
    }
}
