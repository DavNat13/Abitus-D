package com.abitusd.app.feature.cardio.ui.summary

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppColors
import com.abitusd.app.feature.cardio.ui.map.MapStyle

/**
 * Shapes of the share card, in pixels at the base size (multiplied by the export scale).
 * [safeTop] and [safeBottom] are the bands the Instagram story covers with its profile bar and reply box.
 */
enum class ShareFormat(
    @StringRes val label: Int,
    val width: Int,
    val height: Int,
    val safeTop: Int = 0,
    val safeBottom: Int = 0,
) {
    Story(R.string.share_format_story, BASE_WIDTH, STORY_HEIGHT, STORY_SAFE_TOP, STORY_SAFE_BOTTOM),
    Portrait(R.string.share_format_portrait, BASE_WIDTH, PORTRAIT_HEIGHT),
    Square(R.string.share_format_square, BASE_WIDTH, BASE_WIDTH),
    Landscape(R.string.share_format_landscape, LANDSCAPE_WIDTH, BASE_WIDTH),
}

private const val BASE_WIDTH = 1080
private const val STORY_HEIGHT = 1920
private const val STORY_SAFE_TOP = 260
private const val STORY_SAFE_BOTTOM = 340
private const val PORTRAIT_HEIGHT = 1350
private const val LANDSCAPE_WIDTH = 1440

/**
 * Background of the card. The map options draw a real map of the route; [Clear] exports a PNG
 * with transparent background, only the route and the figures.
 */
enum class ShareBackground(
    @StringRes val label: Int,
    val map: MapStyle?,
) {
    MapDark(R.string.share_bg_map_dark, MapStyle.DARK),
    MapLight(R.string.share_bg_map_light, MapStyle.POSITRON),
    MapLiberty(R.string.map_style_liberty, MapStyle.LIBERTY),
    MapBright(R.string.map_style_bright, MapStyle.BRIGHT),
    MapFiord(R.string.map_style_fiord, MapStyle.FIORD),
    Dark(R.string.share_bg_dark, null),
    Clear(R.string.share_bg_clear, null),
    ;

    val isClear: Boolean get() = this == Clear

    /** Swatch shown in the picker. */
    fun swatch(c: AppColors): Color =
        when (this) {
            MapDark -> c.navy
            MapLight, MapLiberty, MapBright, MapFiord -> c.surfaceSoft
            Dark -> c.ink
            Clear -> Color.Transparent
        }

    /** Colors of the card as ARGB for the canvas, from the theme tokens. */
    fun colors(c: AppColors): ShareColors =
        when (this) {
            MapDark -> {
                style(c.ink, c.navy, c.onHero, c.heroAccent, c.ink, DARK_SCRIM)
            }

            MapLight, MapLiberty, MapBright, MapFiord -> {
                style(
                    c.background,
                    c.surfaceSoft,
                    c.textPrimary,
                    c.primary,
                    c.background,
                    LIGHT_SCRIM,
                )
            }

            Dark -> {
                style(c.ink, c.navy, c.onHero, c.heroAccent, c.ink, DARK_SCRIM)
            }

            Clear -> {
                style(c.ink, c.ink, c.onHero, c.heroAccent, c.ink, 0)
            }
        }

    private fun style(
        start: Color,
        end: Color,
        text: Color,
        accent: Color,
        halo: Color,
        alpha: Int,
    ) = ShareColors(
        start = start.toArgb(),
        end = end.toArgb(),
        text = text.toArgb(),
        accent = accent.toArgb(),
        halo = halo.toArgb(),
        scrim = start.toArgb() and ALPHA_MASK or (alpha shl ALPHA_SHIFT),
    )

    private companion object {
        const val DARK_SCRIM = 0xD9
        const val LIGHT_SCRIM = 0xD9
        const val ALPHA_SHIFT = 24
        const val ALPHA_MASK = 0x00FFFFFF
    }
}

/** Colors of the card as ARGB: gradient start and end, text, accent and the scrim behind the figures. */
data class ShareColors(
    val start: Int,
    val end: Int,
    val text: Int,
    val accent: Int,
    val halo: Int,
    val scrim: Int,
)
