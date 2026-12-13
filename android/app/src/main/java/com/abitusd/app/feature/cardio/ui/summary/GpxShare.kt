package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.designsystem.component.ActionRail
import com.abitusd.app.core.designsystem.component.RailAction
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GpxWriter
import com.abitusd.app.feature.cardio.domain.PolylineCodec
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

/** Share actions of this activity: the image card sheet (11g A8) and, with a route, the GPX file. */
@Composable
fun CardioShareActions(
    row: CardioHistoryRow,
    unit: DistanceUnit,
    date: String,
    hasRoute: Boolean,
) {
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf(false) }
    val imageChooser = stringResource(R.string.cardio_share_image)
    val gpxChooser = stringResource(R.string.cardio_share_gpx)
    val card = rememberShareCard(row, unit, date)
    ActionRail(
        listOfNotNull(
            RailAction(imageChooser, ShareIcons.Share) { open = true },
            RailAction(gpxChooser, ShareIcons.Route) { shareGpx(context, row, gpxChooser) }.takeIf { hasRoute },
        ),
    )
    if (open) ShareImageSheet(card, imageChooser) { open = false }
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
