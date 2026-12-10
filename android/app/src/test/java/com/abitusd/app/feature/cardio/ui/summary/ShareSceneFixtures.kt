package com.abitusd.app.feature.cardio.ui.summary

import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.PolylineCodec

/** Text width estimate of the spec for tests without Android: 0.6 x size x characters. */
internal val estimate = TextMeasurer { text, size, _, _ -> 0.6f * size * text.length }

/** The frame of a format at scale 1, as the canvas builds it (safe bands in base px). */
internal fun frameOf(
    format: ShareFormat,
    basemap: Boolean = false,
): ShareFrame =
    ShareFrame.of(
        format.width.toFloat(),
        format.height.toFloat(),
        format.safeTop.toFloat(),
        format.height - format.safeBottom.toFloat(),
        basemap,
    )

private val ROUTE =
    listOf(
        40.0 to -3.000,
        40.001 to -3.002,
        40.002 to -3.001,
        40.003 to -3.004,
        40.004 to -3.003,
    )

/**
 * A card with [n] figures (1 to 6): distance, pace and duration, then the extras. [splits] km splits with
 * speeds that rise along the list. Set [routed] to false for a card without a route.
 */
internal fun testCard(
    n: Int = 6,
    place: String = "Madrid",
    routed: Boolean = true,
    title: String = "",
    splits: Int = 0,
): ShareCard {
    val all =
        listOf(
            ShareFigure("Distancia", "5.00", "km"),
            ShareFigure("Ritmo", "5:30", "/km"),
            ShareFigure("Duración", "27:30"),
            ShareFigure("Desnivel", "42 m"),
            ShareFigure("Altitud máxima", "812 m"),
            ShareFigure("Duración total", "28:10"),
        ).take(n)
    return ShareCard(
        title = title,
        date = "10 DIC 2026",
        figures = all.take(3),
        polyline = if (routed) PolylineCodec.encode(ROUTE) else "",
        watermark = "Abitus-D",
        place = place,
        extra = all.drop(3),
        startTime = "07:30",
        weekday = "LUNES",
        dayNumber = "10",
        startLabel = "Hora de inicio",
        splitsTitle = "Tiempos parciales por km",
        splits = (1..splits).map { ShareSplit("$it", 330.0 + it * 3, DistanceUnit.KM) },
    )
}

/** Places a layout for a card with the estimate measurer; [basemap] is the frame with a map background. */
internal fun placed(
    layout: ShareLayout,
    card: ShareCard,
    format: ShareFormat = ShareFormat.Story,
    basemap: Boolean = false,
): List<Placed> = ShareLayoutPlan.plan(layout, card, frameOf(format, basemap), estimate)

internal fun List<Placed>.texts(): List<Placed.Text> = filterIsInstance<Placed.Text>()
