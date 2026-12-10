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
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import kotlin.math.roundToInt

/** The share card of this activity: figures, place, route, the live figures of the video and the grid extras. */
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
    val watermark = stringResource(R.string.share_watermark)
    val none = stringResource(R.string.share_value_none)
    val figures =
        listOf(
            stringResource(R.string.cardio_distance) to
                "${CardioFormat.distance(t.distanceM, unit)} $unitLabel",
            stringResource(R.string.cardio_pace_label) to
                stringResource(R.string.share_pace_value, CardioFormat.pace(t.avgPaceSPerKm, unit), unitLabel),
            stringResource(R.string.share_label_duration) to durationText(context, t.movingDurationS.toLong()),
        )
    val profile = CardioSummaries.decodeProfile(t.profile)
    val maxAltitude = profile.mapNotNull { it.a }.maxOrNull()
    val extra =
        listOf(
            stringResource(R.string.share_label_gain) to
                (t.elevationGainM?.let { stringResource(R.string.share_value_meters, it.roundToInt()) } ?: none),
            stringResource(R.string.share_label_max_altitude) to
                (maxAltitude?.let { stringResource(R.string.share_value_meters, it.roundToInt()) } ?: none),
            stringResource(R.string.share_label_total_duration) to durationText(context, t.durationS.toLong()),
        )
    return remember(row.sessionId, unit, date, place, figures, extra, watermark) {
        ShareCard(
            title = row.title,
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
        )
    }
}
