package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val PREVIEW_FRAMES = 20
private const val DRAW_FRAMES = 15
private const val FRAME_MS = 200L
private const val FRAME_SCALE = 0.35f
private val BOX_HEIGHT = 360.dp

/** Looping preview of the route video, drawn with the same frames as the export. */
@Composable
fun ShareVideoPreview(
    card: ShareCard,
    format: ShareFormat,
    colors: ShareColors,
    basemap: ShareBasemap?,
    backdrop: Color,
) {
    val frames by produceState<List<ImageBitmap>>(emptyList(), card, format, colors, basemap) {
        value =
            withContext(Dispatchers.Default) {
                (0 until PREVIEW_FRAMES).map { i ->
                    val progress = (i.toFloat() / DRAW_FRAMES).coerceAtMost(1f)
                    ShareVideoCanvas.frame(card, format, colors, basemap, FRAME_SCALE, progress).asImageBitmap()
                }
            }
    }
    var index by remember { mutableStateOf(0) }
    LaunchedEffect(frames) {
        index = 0
        while (frames.isNotEmpty()) {
            delay(FRAME_MS)
            index = (index + 1) % frames.size
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(BOX_HEIGHT)
            .background(backdrop),
        contentAlignment = Alignment.Center,
    ) {
        frames.getOrNull(index)?.let {
            Image(
                bitmap = it,
                contentDescription = stringResource(R.string.share_video_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(BOX_HEIGHT),
            )
        }
    }
}
