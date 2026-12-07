package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.core.content.FileProvider
import com.abitusd.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

private const val FPS = 30
private const val DRAW_SHARE = 0.75f
private const val FRAME_MS = 1000L / FPS
private const val SLOW_SECONDS = 12
private const val NORMAL_SECONDS = 8
private const val FAST_SECONDS = 4

/** How long the video takes; the route is drawn in the first three quarters, then held. */
enum class ShareVideoSpeed(
    @StringRes val label: Int,
    val seconds: Int,
) {
    Slow(R.string.share_speed_slow, SLOW_SECONDS),
    Normal(R.string.share_speed_normal, NORMAL_SECONDS),
    Fast(R.string.share_speed_fast, FAST_SECONDS),
}

/** Animated route video with the live figures; rendered on the phone into the cache. */
object ShareVideo {
    /** Renders the MP4 at the format's size (1x); null when the device cannot encode it. */
    suspend fun render(
        context: Context,
        card: ShareCard,
        format: ShareFormat,
        background: ShareBackground,
        colors: ShareColors,
        speed: ShareVideoSpeed,
    ): File? {
        val basemap = background.map?.let { captureBasemap(context, card.route, format, it.url, 1f) }
        return withContext(Dispatchers.IO) {
            val file = File(File(context.cacheDir, "share").apply { mkdirs() }, "abitus-activity.mp4")
            val total = FPS * speed.seconds
            val drawing = (total * DRAW_SHARE).toInt()
            val fill = if (ShareText.isClear(colors) && basemap == null) colors.start else null
            runCatching {
                ShareEncoder(file, format.width, format.height, FPS).use { encoder ->
                    repeat(total) { i ->
                        val progress = (i.toFloat() / drawing).coerceAtMost(1f)
                        encoder.frame { c ->
                            fill?.let { c.drawColor(it) }
                            ShareVideoCanvas.draw(
                                c,
                                card,
                                format.width.toFloat(),
                                format.height.toFloat(),
                                colors,
                                basemap,
                                progress,
                            )
                        }
                        delay(FRAME_MS)
                    }
                    encoder.finish()
                }
                file
            }.getOrNull()
        }
    }

    fun share(
        context: Context,
        file: File,
        chooser: String,
    ) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        val send =
            Intent(Intent.ACTION_SEND)
                .setType("video/mp4")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, chooser))
    }
}
