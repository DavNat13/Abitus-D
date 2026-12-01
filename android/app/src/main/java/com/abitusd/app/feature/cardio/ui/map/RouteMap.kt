package com.abitusd.app.feature.cardio.ui.map

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.abitusd.app.core.designsystem.chart.RouteTrace
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppTheme
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/** OpenFreeMap public style (openfreemap.org): free, no key, no cookies; data from OpenStreetMap. */
private const val STYLE_URL = "https://tiles.openfreemap.org/styles/positron"
private const val HEIGHT = 260

/**
 * Route over a MapLibre base map that updates on its own from OpenFreeMap. Without network,
 * or if the style fails to load, the neutral trace of [RouteTrace] is drawn instead (09c).
 * [follow] keeps the camera on the last point during a live activity.
 */
@Composable
fun RouteMap(
    points: List<Pair<Double, Double>>,
    description: String,
    follow: Boolean,
    modifier: Modifier = Modifier,
) {
    var failed by remember { mutableStateOf(false) }
    if (failed) {
        RouteTrace(points, description, modifier)
        return
    }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val color = AppTheme.colors.cardio.toArgb()
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var style by remember { mutableStateOf<Style?>(null) }
    val view =
        remember {
            MapLibre.getInstance(context)
            MapView(context).apply {
                onCreate(null)
                addOnDidFailLoadingMapListener { failed = true }
                getMapAsync { m ->
                    m.uiSettings.isRotateGesturesEnabled = false
                    m.uiSettings.isTiltGesturesEnabled = false
                    m.setStyle(Style.Builder().fromUri(STYLE_URL)) { s ->
                        RouteLayer.install(s, color)
                        style = s
                    }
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
    LaunchedEffect(points, style) {
        val s = style ?: return@LaunchedEffect
        RouteLayer.update(s, points)
        map?.let { RouteLayer.frame(it, points, follow) }
    }
    AndroidView(
        { view },
        modifier
            .fillMaxWidth()
            .height(HEIGHT.dp)
            .clip(AppShapes.card),
    )
}
