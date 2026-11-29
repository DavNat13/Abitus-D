package com.abitusd.app.feature.progress.ui.body

import android.content.res.Resources
import android.graphics.RectF
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.PathParser
import com.abitusd.app.R
import org.xmlpull.v1.XmlPullParser

/** MIT artwork by Jsplice / MuscleMap contributors; conversion and catalog mapping by Abitus-D. */
internal data class BodyRegion(
    val key: String?,
    val path: Path,
)

/**
 * One body diagram in its source frame ([frameWidth] x [frameHeight], the size of [image]).
 * [left], [top], [width] and [height] crop the frame to the silhouette plus padding.
 */
internal class BodyArt(
    @param:DrawableRes val image: Int,
    val silhouette: Path,
    val regions: List<BodyRegion>,
    val frameWidth: Int,
    val frameHeight: Int,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)

internal object BodyShapes {
    private const val PADDING = 12f

    fun load(
        resources: Resources,
        female: Boolean,
        front: Boolean,
    ): BodyArt {
        val (data, image) =
            when {
                female && front -> R.raw.musclemap_female_front to R.drawable.musclemap_female_front
                female -> R.raw.musclemap_female_back to R.drawable.musclemap_female_back
                front -> R.raw.musclemap_male_front to R.drawable.musclemap_male_front
                else -> R.raw.musclemap_male_back to R.drawable.musclemap_male_back
            }
        val silhouette = Path()
        val regions = mutableListOf<BodyRegion>()
        var frameWidth = 0
        var frameHeight = 0
        resources.openRawResource(data).use { stream ->
            val parser = android.util.Xml.newPullParser()
            parser.setInput(stream, null)
            while (parser.eventType != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG) {
                    val path = parser.getAttributeValue(null, "path")?.let { PathParser().parsePathString(it).toPath() }
                    when (parser.name) {
                        "body" -> {
                            frameWidth = parser.getAttributeValue(null, "width").toInt()
                            frameHeight = parser.getAttributeValue(null, "height").toInt()
                        }

                        "outline" -> {
                            silhouette.addPath(requireNotNull(path))
                        }

                        "muscle" -> {
                            val key = parser.getAttributeValue(null, "key").takeIf { it.isNotEmpty() }
                            regions += BodyRegion(key, requireNotNull(path))
                        }
                    }
                }
                parser.next()
            }
        }
        val bounds = RectF()
        silhouette.asAndroidPath().computeBounds(bounds, true)
        return BodyArt(
            image,
            silhouette,
            regions,
            frameWidth,
            frameHeight,
            bounds.left - PADDING,
            bounds.top - PADDING,
            bounds.width() + 2 * PADDING,
            bounds.height() + 2 * PADDING,
        )
    }
}
