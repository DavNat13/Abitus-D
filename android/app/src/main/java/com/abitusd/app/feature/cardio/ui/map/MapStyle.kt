package com.abitusd.app.feature.cardio.ui.map

import androidx.annotation.StringRes
import com.abitusd.app.BuildConfig
import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.CardioActivity

private const val OPEN_FREE_MAP = "https://tiles.openfreemap.org/styles/"

/** Basemap Styles Service v2 of ArcGIS Location Platform; needs the author's free API key. */
private const val ESRI_IMAGERY =
    "https://basemapstyles-api.arcgis.com/arcgis/rest/services/styles/v2/styles/arcgis/imagery?token="

/**
 * Base maps. OpenFreeMap styles are free and need no key (verified 2026-12-01); CYCLE is its
 * detailed style with cycleways highlighted. CyclOSM was rejected: its host only allows maps
 * reachable without signing in (openstreetmap.fr/usage, read 2026-12-14).
 */
enum class MapStyle(
    val key: String,
    @param:StringRes val label: Int,
    private val openFreeMap: String?,
    @param:StringRes val attribution: Int = R.string.map_credit_open,
) {
    POSITRON("positron", R.string.map_style_positron, "positron"),
    LIBERTY("liberty", R.string.map_style_liberty, "liberty"),
    BRIGHT("bright", R.string.map_style_bright, "bright"),
    DARK("dark", R.string.map_style_dark, "dark"),
    FIORD("fiord", R.string.map_style_fiord, "fiord"),
    CYCLE("cycle", R.string.map_style_cycle, "liberty"),
    SATELLITE("satellite", R.string.map_style_satellite, null, R.string.map_credit_esri),
    ;

    val url: String get() = openFreeMap?.let { OPEN_FREE_MAP + it } ?: (ESRI_IMAGERY + BuildConfig.ESRI_KEY)

    companion object {
        val hasSatellite: Boolean get() = BuildConfig.ESRI_KEY.isNotEmpty()

        /** Styles to offer; the satellite one only for hiking. */
        fun available(
            activity: CardioActivity?,
            satellite: Boolean = hasSatellite,
        ): List<MapStyle> = entries.filter { it != SATELLITE || (satellite && activity == CardioActivity.HIKE) }

        /** A stored general choice; never the satellite, which is not a general map. */
        fun general(key: String): MapStyle = of(key).takeIf { it != SATELLITE } ?: POSITRON

        fun of(key: String): MapStyle = entries.firstOrNull { it.key == key } ?: POSITRON

        /**
         * Map of a live activity: what the runner [chosen] for that activity, otherwise the
         * natural one (satellite to hike, cycleways to ride, the [general] setting on foot).
         */
        fun forActivity(
            activity: CardioActivity,
            chosen: String?,
            general: String,
            satellite: Boolean = hasSatellite,
        ): MapStyle {
            val wanted =
                chosen?.let(::of) ?: when (activity) {
                    CardioActivity.HIKE -> SATELLITE
                    CardioActivity.RIDE -> CYCLE
                    else -> general(general)
                }
            return when {
                wanted != SATELLITE -> wanted
                activity != CardioActivity.HIKE -> general(general)
                satellite -> wanted
                else -> LIBERTY
            }
        }
    }
}
