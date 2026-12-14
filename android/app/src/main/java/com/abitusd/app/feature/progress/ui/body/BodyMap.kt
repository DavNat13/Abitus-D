package com.abitusd.app.feature.progress.ui.body

import androidx.compose.ui.unit.Dp
import android.graphics.Region
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One body (male or female, front or back) sized by height so it fits on screen: the shaded
 * body image clipped to its silhouette, with each catalog muscle tinted by its weekly sets.
 */
@Composable
fun BodyMap(
    female: Boolean,
    front: Boolean,
    colorOf: (String) -> Color?,
    selected: String?,
    description: String,
    onTap: (String) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = AppSizes.bodyMapHeight,
) {
    val colors = AppTheme.colors
    val resources = LocalContext.current.resources
    // Parsing ~30 paths and building tap regions runs off the main thread (performance review, 19c).
    val loaded by produceState<Pair<BodyArt, List<Pair<String, Region>>>?>(null, female, front, resources) {
        value =
            withContext(Dispatchers.Default) {
                val art = BodyShapes.load(resources, female, front)
                val clip = Region(0, 0, art.frameWidth, art.frameHeight)
                art to
                    art.regions.filter { it.key != null }.map { shape ->
                        shape.key!! to Region().apply { setPath(shape.path.asAndroidPath(), clip) }
                    }
            }
    }
    val (art, regions) = loaded ?: return
    val image = ImageBitmap.imageResource(art.image)
    val painter = remember(image) { BitmapPainter(image) }
    val onTapState = rememberUpdatedState(onTap)
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .height(height)
                .aspectRatio(art.width / art.height)
                .semantics { contentDescription = description }
                .pointerInput(regions) {
                    detectTapGestures { tap ->
                        val factor = size.width / art.width
                        val x = (tap.x / factor + art.left).toInt()
                        val y = (tap.y / factor + art.top).toInt()
                        TOLERANCE
                            .firstNotNullOfOrNull { (dx, dy) ->
                                regions.lastOrNull { it.second.contains(x + dx, y + dy) }
                            }?.let { onTapState.value(it.first) }
                    }
                },
        ) {
            val factor = size.width / art.width
            scale(factor, factor, pivot = Offset.Zero) {
                translate(-art.left, -art.top) {
                    clipPath(art.silhouette) {
                        with(
                            painter,
                        ) { draw(Size(art.frameWidth.toFloat(), art.frameHeight.toFloat()), colorFilter = GRAYSCALE) }
                    }
                    val seam = Stroke(SEAM, join = StrokeJoin.Round)
                    art.regions.forEach { shape ->
                        shape.key?.let(colorOf)?.let { drawPath(shape.path, it.copy(alpha = FILL_ALPHA)) }
                        drawPath(shape.path, colors.ink.copy(alpha = SEAM_ALPHA), style = seam)
                    }
                    art.regions.filter { it.key != null && it.key == selected }.forEach {
                        drawPath(it.path, colors.onPrimary, style = Stroke(SELECTED / factor, join = StrokeJoin.Round))
                    }
                }
            }
        }
    }
}

/** Seam width in source units, as in the upstream renderer, and fill opacity that keeps shading. */
private const val SEAM = 1.6f
private const val SEAM_ALPHA = 0.6f
private const val FILL_ALPHA = 0.85f

/** Selected outline in pixels before scaling (about 2 dp, per 05b). */
private const val SELECTED = 5f

/** The upstream body images carry baked-in colors; like the upstream renderer, show them in grey. */
private val GRAYSCALE = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

/** Exact point first, then nearby points (source units) so taps on thin seams still select. */
private val TOLERANCE =
    listOf(0 to 0, -TAP_SLOP to 0, TAP_SLOP to 0, 0 to -TAP_SLOP, 0 to TAP_SLOP, -2 * TAP_SLOP to 0, 2 * TAP_SLOP to 0)
private const val TAP_SLOP = 8
