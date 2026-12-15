package com.abitusd.app.feature.cardio.ui.map

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/** Route line and current position on the map; coordinates never leave this view. */
internal object RouteLayer {
    private const val LINE = "abitus-route"
    private const val HEAD = "abitus-head"
    private const val WIDTH = 5f
    private const val DOT = 6f
    private const val PADDING = 48
    private const val FOLLOW_ZOOM = 16.0
    private const val COLOR = "c"
    private const val RGB = 0xFFFFFF
    private const val MIN_KEPT_ZOOM = 10.0

    fun install(
        style: Style,
        color: Int,
    ) {
        style.addSource(GeoJsonSource(LINE))
        style.addSource(GeoJsonSource(HEAD))
        style.addLayer(
            LineLayer(LINE, LINE).withProperties(
                PropertyFactory.lineColor(color),
                PropertyFactory.lineWidth(WIDTH),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            ),
        )
        style.addLayer(
            CircleLayer(
                HEAD,
                HEAD,
            ).withProperties(PropertyFactory.circleColor(color), PropertyFactory.circleRadius(DOT)),
        )
    }

    /** [colors], one ARGB per segment, paints the route by pace (11g A3); null keeps one color. */
    fun update(
        style: Style,
        points: List<Pair<Double, Double>>,
        colors: List<Int>? = null,
    ) {
        val geo = points.map { (lat, lon) -> Point.fromLngLat(lon, lat) }
        val source = style.getSourceAs<GeoJsonSource>(LINE)
        if (colors != null && colors.size == geo.size - 1) {
            val features =
                geo.zipWithNext().mapIndexed { i, (a, b) ->
                    Feature.fromGeometry(LineString.fromLngLats(listOf(a, b))).apply {
                        addStringProperty(COLOR, String.format("#%06X", colors[i] and RGB))
                    }
                }
            source?.setGeoJson(FeatureCollection.fromFeatures(features))
            style
                .getLayerAs<LineLayer>(
                    LINE,
                )?.setProperties(PropertyFactory.lineColor(Expression.toColor(Expression.get(COLOR))))
        } else if (geo.size > 1) {
            source?.setGeoJson(LineString.fromLngLats(geo))
        }
        geo.lastOrNull()?.let { style.getSourceAs<GeoJsonSource>(HEAD)?.setGeoJson(it) }
    }

    /** Moves the position dot, used by the route replay (11g A6). */
    fun marker(
        style: Style,
        p: Pair<Double, Double>,
    ) {
        style.getSourceAs<GeoJsonSource>(HEAD)?.setGeoJson(Point.fromLngLat(p.second, p.first))
    }

    fun frame(
        map: MapLibreMap,
        points: List<Pair<Double, Double>>,
        follow: Boolean,
    ) {
        val last = points.lastOrNull() ?: return
        val distinct = points.distinct()
        if (follow || distinct.size < 2) {
            // Keeps the zoom the runner chose; the first time it jumps from the world view to the street.
            val chosen = map.cameraPosition.zoom.takeIf { it >= MIN_KEPT_ZOOM }
            val target = CameraUpdateFactory.newLatLngZoom(LatLng(last.first, last.second), chosen ?: FOLLOW_ZOOM)
            // The first jump is instant: an animation could be read halfway and keep a far zoom.
            if (chosen == null) map.moveCamera(target) else map.easeCamera(target)
        } else {
            val bounds = LatLngBounds.Builder().includes(distinct.map { LatLng(it.first, it.second) }).build()
            map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, PADDING))
        }
    }
}

/** Forwards the screen lifecycle to the MapView, as MapLibre requires. */
internal class MapLifecycle(
    private val view: MapView,
) : LifecycleEventObserver {
    override fun onStateChanged(
        source: LifecycleOwner,
        event: Lifecycle.Event,
    ) {
        when (event) {
            Lifecycle.Event.ON_START -> view.onStart()
            Lifecycle.Event.ON_RESUME -> view.onResume()
            Lifecycle.Event.ON_PAUSE -> view.onPause()
            Lifecycle.Event.ON_STOP -> view.onStop()
            else -> Unit
        }
    }
}
