package com.abitusd.app.feature.cardio.ui.map

import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory

private const val LAYER = "abitus-cycleways"
private const val SOURCE = "openmaptiles"
private const val WIDTH = 3f

/** Highlights separated cycleways of the OpenMapTiles data of OpenFreeMap. */
internal fun Style.addCycleways(color: Int) {
    if (getSource(SOURCE) == null) return
    val layer = LineLayer(LAYER, SOURCE)
    layer.sourceLayer = "transportation"
    layer.setFilter(Expression.eq(Expression.get("subclass"), Expression.literal("cycleway")))
    layer.setProperties(
        PropertyFactory.lineColor(color),
        PropertyFactory.lineWidth(WIDTH),
        PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
    )
    addLayer(layer)
}
