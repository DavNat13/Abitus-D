package com.abitusd.app.feature.cardio.ui.map

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.abitusd.app.core.designsystem.chart.RouteTrace
import com.abitusd.app.core.designsystem.motion.AppMotion
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppTheme
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

private const val HEIGHT = 260
private const val EXPANDED_HEIGHT = 520

/**
 * Route over a MapLibre base map that updates on its own from OpenFreeMap. Without network,
 * or if the style fails to load, the neutral trace of [RouteTrace] is drawn instead (09c).
 * [follow] keeps the camera on the last point during a live activity. The touch listener only
 * stops the parent scroll and returns false, so the map keeps its clicks. With [fill] the map
 * takes all the space given to it (live and ready screens) and cannot be resized.
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun RouteMap(
    points: List<Pair<Double, Double>>,
    description: String,
    follow: Boolean,
    modifier: Modifier = Modifier,
    style: MapStyle = MapStyle.POSITRON,
    colors: List<Int>? = null,
    marker: Pair<Double, Double>? = null,
    fill: Boolean = false,
    onLayers: (() -> Unit)? = null,
) {
    var failed by remember { mutableStateOf(false) }
    if (failed) {
        RouteTrace(points, description, if (fill) modifier.fillMaxSize() else modifier)
        return
    }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val color = AppTheme.colors.cardio.toArgb()
    // The default light map follows the dark theme on its own.
    val dark = AppTheme.colors.isDark
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var loaded by remember { mutableStateOf<Style?>(null) }
    val cycleway = AppTheme.colors.successText.toArgb()
    var expanded by remember { mutableStateOf(false) }
    val reduce = rememberReduceMotion()
    val height by animateDpAsState(
        (if (expanded) EXPANDED_HEIGHT else HEIGHT).dp,
        tween(if (reduce) 0 else AppMotion.ELEMENT_MS, easing = AppMotion.Standard),
        label = "map-height",
    )
    val view =
        remember {
            MapLibre.getInstance(context)
            MapView(context).apply {
                onCreate(null)
                // Pinch and pan stay on the map instead of scrolling the screen.
                setOnTouchListener { v, _ ->
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    false
                }
                addOnDidFailLoadingMapListener { failed = true }
                getMapAsync { m ->
                    m.uiSettings.isRotateGesturesEnabled = false
                    m.uiSettings.isTiltGesturesEnabled = false
                    map = m
                }
            }
        }
    DisposableEffect(lifecycle) {
        val observer = MapLifecycle(view)
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            view.onDestroy()
        }
    }
    LaunchedEffect(expanded) { map?.let { RouteLayer.frame(it, points, follow) } }
    LaunchedEffect(map, style) {
        val shown = if (dark && style == MapStyle.POSITRON) MapStyle.DARK else style
        loaded = null
        val target = map ?: return@LaunchedEffect
        val builder =
            if (shown == MapStyle.SATELLITE) {
                val json = EsriStyle.load(shown.url)
                // Without the satellite style, the detailed map is better than an empty one.
                json?.let { Style.Builder().fromJson(it) } ?: Style.Builder().fromUri(MapStyle.LIBERTY.url)
            } else {
                Style.Builder().fromUri(shown.url)
            }
        target.setStyle(builder) { s ->
            if (shown == MapStyle.CYCLE) s.addCycleways(cycleway)
            RouteLayer.install(s, color)
            loaded = s
        }
    }
    LaunchedEffect(points, loaded, colors) {
        val s = loaded ?: return@LaunchedEffect
        RouteLayer.update(s, points, colors)
        map?.let { RouteLayer.frame(it, points, follow) }
    }
    LaunchedEffect(marker, loaded) {
        val s = loaded ?: return@LaunchedEffect
        marker?.let { RouteLayer.marker(s, it) }
    }
    val size = if (fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth().height(height)
    Box(
        modifier
            .then(size)
            .clip(AppShapes.card),
    ) {
        AndroidView({ view }, Modifier.fillMaxSize())
        MapControls(
            expanded,
            onZoomIn = { map?.animateCamera(CameraUpdateFactory.zoomIn()) },
            onZoomOut = { map?.animateCamera(CameraUpdateFactory.zoomOut()) },
            onToggleSize = { expanded = !expanded },
            modifier = Modifier.align(Alignment.TopEnd),
            showSize = !fill,
            onLayers = onLayers,
        )
        MapCredit(style, Modifier.align(Alignment.BottomEnd))
    }
}
