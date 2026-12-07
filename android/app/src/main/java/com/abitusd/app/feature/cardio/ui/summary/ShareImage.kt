package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.FileProvider
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.cardio.domain.ProfilePoint
import java.io.File

/** Figures, splits and texts of the share card; the route is decoded from [polyline]. */
data class ShareCard(
    val title: String,
    val date: String,
    val figures: List<Pair<String, String>>,
    val polyline: String,
    val watermark: String,
    val place: String = "",
    val profile: List<ProfilePoint> = emptyList(),
    val live: LiveFigures? = null,
) {
    val route: List<Pair<Double, Double>> by lazy { PolylineCodec.decode(polyline) }
    val track: LiveTrack by lazy { LiveTrack(route, profile) }

    /** Figures for the first [count] route points: live values when the card has them, else the fixed figures. */
    fun figuresAt(count: Int): List<Pair<String, String>> {
        val l = live ?: return figures
        val s = track.at(count)
        return l.at(s.meters, s.movingS, s.paceSPerKm)
    }
}

/**
 * Activity as an image to share (11g A8): a map or plain background, the route and the figures,
 * drawn on the phone at full resolution and shared as PNG from the cache; nothing is uploaded.
 */
object ShareImage {
    private const val QUALITY = 100

    /** Renders at [scale] times the base size (2 for the export, 1 for the preview). */
    fun render(
        card: ShareCard,
        format: ShareFormat,
        colors: ShareColors,
        basemap: ShareBasemap?,
        scale: Float,
        layout: ShareLayout = ShareLayout.Full,
        progress: Float = 1f,
    ): Bitmap {
        val w = format.width * scale
        val h = format.height * scale
        val bmp = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
        ShareCanvas.draw(Canvas(bmp), card, w, h, colors, basemap, layout, progress)
        return bmp
    }

    fun share(
        context: Context,
        bitmap: Bitmap,
        chooser: String,
    ) {
        val file = File(File(context.cacheDir, "share").apply { mkdirs() }, "abitus-activity.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, QUALITY, it) }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        val send =
            Intent(Intent.ACTION_SEND)
                .setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, chooser))
    }
}
