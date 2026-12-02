package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.abitusd.app.core.database.cardio.CardioHistoryRow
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

/** Button that shares this activity's route as GPX. */
@androidx.compose.runtime.Composable
fun GpxButton(row: CardioHistoryRow) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val chooser =
        androidx.compose.ui.res
            .stringResource(com.abitusd.app.R.string.cardio_share_gpx)
    com.abitusd.app.core.designsystem.component.AppButton(
        chooser,
        { shareGpx(context, row, chooser) },
        style = com.abitusd.app.core.designsystem.component.AppButtonStyle.Tonal,
        icon = com.abitusd.app.core.designsystem.icon.AppIcons.Share,
    )
}

/** Button that shares the activity as an image card (11g A8). */
@androidx.compose.runtime.Composable
fun ShareImageButton(
    row: CardioHistoryRow,
    unit: com.abitusd.app.core.i18n.DistanceUnit,
    date: String,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val c = com.abitusd.app.core.designsystem.theme.AppTheme.colors
    val chooser =
        androidx.compose.ui.res
            .stringResource(com.abitusd.app.R.string.cardio_share_image)
    val t = row.track
    val figures =
        listOf(
            androidx.compose.ui.res
                .stringResource(com.abitusd.app.R.string.cardio_distance) to
                "${com.abitusd.app.feature.cardio.ui.CardioFormat.distance(t.distanceM, unit)} " +
                androidx.compose.ui.res
                    .stringResource(
                        com.abitusd.app.feature.cardio.ui.CardioLabels
                            .unit(unit),
                    ),
            androidx.compose.ui.res
                .stringResource(com.abitusd.app.R.string.cardio_time) to
                com.abitusd.app.feature.cardio.ui.CardioFormat
                    .duration(t.movingDurationS.toLong()),
            androidx.compose.ui.res
                .stringResource(com.abitusd.app.R.string.cardio_pace_label) to
                com.abitusd.app.feature.cardio.ui.CardioFormat
                    .pace(t.avgPaceSPerKm, unit),
        )
    val colors =
        ShareColors(
            c.heroStart.toArgbInt(),
            c.heroEnd.toArgbInt(),
            c.onHero.toArgbInt(),
            c.heroAccent.toArgbInt(),
            c.heroAccent.toArgbInt(),
        )
    com.abitusd.app.core.designsystem.component.AppButton(
        chooser,
        { ShareImage.share(context, ShareCard(row.title, date, figures, t.polyline), colors, chooser) },
        style = com.abitusd.app.core.designsystem.component.AppButtonStyle.Tonal,
        icon = com.abitusd.app.core.designsystem.icon.AppIcons.Share,
    )
}

private fun androidx.compose.ui.graphics.Color.toArgbInt() = toArgb()
