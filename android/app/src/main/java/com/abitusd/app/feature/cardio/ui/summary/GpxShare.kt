package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GpxWriter
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import java.io.File

/** Writes the route as GPX in the cache and opens the share sheet (no intermediate platform). */
fun shareGpx(
    context: Context,
    row: CardioHistoryRow,
    chooserTitle: String,
) {
    val gpx =
        GpxWriter.write(
            row.title,
            row.startedAt,
            PolylineCodec.decode(row.track.polyline),
            CardioSummaries.decodeProfile(row.track.profile),
        )
    val dir = File(context.cacheDir, "gpx").apply { mkdirs() }
    val file = File(dir, "abitus-${row.sessionId.take(SHORT_ID)}.gpx").apply { writeText(gpx) }
    val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
    val send =
        Intent(Intent.ACTION_SEND)
            .setType("application/gpx+xml")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, chooserTitle))
}

private const val SHORT_ID = 8
private const val DETAIL_SCALE = 1f

/** Button that shares this activity's route as GPX. */
@Composable
fun GpxButton(row: CardioHistoryRow) {
    val context = LocalContext.current
    val chooser = stringResource(R.string.cardio_share_gpx)
    AppButton(
        chooser,
        { shareGpx(context, row, chooser) },
        style = AppButtonStyle.Tonal,
        icon = AppIcons.Share,
    )
}

/** The share card of this activity: figures, place, route and the live figures of the video. */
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
    val figures =
        listOf(
            stringResource(R.string.cardio_distance) to
                "${CardioFormat.distance(t.distanceM, unit)} $unitLabel",
            stringResource(R.string.cardio_pace_label) to
                stringResource(R.string.share_pace_value, CardioFormat.pace(t.avgPaceSPerKm, unit), unitLabel),
            stringResource(R.string.share_label_duration) to durationText(context, t.movingDurationS.toLong()),
        )
    return remember(row.sessionId, unit, date, place, figures, watermark) {
        ShareCard(
            title = row.title,
            date = date,
            figures = figures,
            polyline = t.polyline,
            watermark = watermark,
            place = place.orEmpty(),
            profile = CardioSummaries.decodeProfile(t.profile),
            live = liveFigures(context, unit),
        )
    }
}

/** Button that opens the image card sheet (shape, background, preview, video) for this activity (11g A8). */
@Composable
fun ShareImageButton(
    row: CardioHistoryRow,
    unit: DistanceUnit,
    date: String,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val chooser = stringResource(R.string.cardio_share_image)
    val card = rememberShareCard(row, unit, date)
    AppButton(chooser, { open = true }, style = AppButtonStyle.Tonal, icon = AppIcons.Share)
    if (open) ShareImageSheet(card, chooser) { open = false }
}

/** The activity's video, looping on the detail screen; the same frames as the export. */
@Composable
fun ShareVideoDetail(
    row: CardioHistoryRow,
    unit: DistanceUnit,
    date: String,
) {
    val context = LocalContext.current
    val card = rememberShareCard(row, unit, date)
    val format = ShareFormat.Portrait
    val colors = ShareBackground.MapDark.colors(AppTheme.colors)
    val basemap by produceState<ShareBasemap?>(null, card) {
        value = ShareBackground.MapDark.map?.let { captureBasemap(context, card.route, format, it.url, DETAIL_SCALE) }
    }
    SectionTitle(stringResource(R.string.share_sheet_video))
    ShareVideoPreview(card, format, colors, basemap, Color.Transparent)
}
