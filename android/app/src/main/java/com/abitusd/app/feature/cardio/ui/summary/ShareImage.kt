package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.core.content.FileProvider
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import java.io.File
import kotlin.math.cos

/** Figures printed on the share card, already formatted with their units. */
data class ShareCard(
    val title: String,
    val date: String,
    val figures: List<Pair<String, String>>,
    val polyline: String,
)

/** Brand colors of the card (heroStart, heroEnd, onHero, heroAccent) as ARGB. */
data class ShareColors(
    val start: Int,
    val end: Int,
    val text: Int,
    val accent: Int,
    val route: Int,
)

/**
 * Activity as an image to share (11g A8): brand gradient, route trace and main figures, drawn on
 * the phone and shared as a PNG from the cache; nothing is uploaded.
 */
object ShareImage {
    private const val W = 1080f
    private const val H = 1350f
    private const val PAD = 80f
    private const val ROUTE_TOP = 360f
    private const val ROUTE_H = 560f
    private const val ROUTE_WIDTH = 14f
    private const val TITLE = 72f
    private const val LABEL = 34f
    private const val VALUE = 64f
    private const val QUALITY = 100

    fun share(
        context: Context,
        card: ShareCard,
        colors: ShareColors,
        chooser: String,
    ) {
        val file = File(File(context.cacheDir, "share").apply { mkdirs() }, "abitus-activity.png")
        file.outputStream().use { render(card, colors).compress(Bitmap.CompressFormat.PNG, QUALITY, it) }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        val send =
            Intent(Intent.ACTION_SEND)
                .setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, chooser))
    }

    private fun paint(
        color: Int,
        size: Float,
        bold: Boolean = false,
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        isFakeBoldText = bold
    }

    fun render(
        card: ShareCard,
        colors: ShareColors,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(W.toInt(), H.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val gradient =
            Paint().apply {
                shader =
                    LinearGradient(0f, 0f, W, H, colors.start, colors.end, Shader.TileMode.CLAMP)
            }
        c.drawRect(0f, 0f, W, H, gradient)
        c.drawText(card.title, PAD, PAD + TITLE, paint(colors.text, TITLE, bold = true))
        c.drawText(card.date, PAD, PAD + TITLE + LABEL * 2, paint(colors.accent, LABEL))
        drawRoute(c, PolylineCodec.decode(card.polyline), colors.route)
        val colW = (W - 2 * PAD) / card.figures.size.coerceAtLeast(1)
        card.figures.forEachIndexed { i, (label, value) ->
            val x = PAD + i * colW
            c.drawText(value, x, H - PAD - LABEL * 2, paint(colors.text, VALUE, bold = true))
            c.drawText(label, x, H - PAD, paint(colors.accent, LABEL))
        }
        return bmp
    }

    private fun drawRoute(
        c: Canvas,
        route: List<Pair<Double, Double>>,
        color: Int,
    ) {
        if (route.size < 2) return
        val k = cos(Math.toRadians(route.map { it.first }.average()))
        val pts = route.map { (lat, lon) -> lon * k to lat }
        val minX = pts.minOf { it.first }
        val minY = pts.minOf { it.second }
        val span = maxOf(pts.maxOf { it.first } - minX, pts.maxOf { it.second } - minY).takeIf { it > 0 } ?: return
        val scale = minOf(W - 2 * PAD, ROUTE_H) / span
        val path = Path()
        pts.forEachIndexed { i, (x, y) ->
            val px = (PAD + (x - minX) * scale).toFloat()
            val py = (ROUTE_TOP + ROUTE_H - (y - minY) * scale).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        val stroke =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                style = Paint.Style.STROKE
                strokeWidth = ROUTE_WIDTH
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
        c.drawPath(path, stroke)
    }
}
