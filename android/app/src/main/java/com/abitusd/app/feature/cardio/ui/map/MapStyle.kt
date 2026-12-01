package com.abitusd.app.feature.cardio.ui.map

import androidx.annotation.StringRes
import com.abitusd.app.R

/** Free OpenFreeMap styles (openfreemap.org, verified 2026-12-01). No satellite: none is free without a key. */
enum class MapStyle(
    val key: String,
    @param:StringRes val label: Int,
) {
    POSITRON("positron", R.string.map_style_positron),
    LIBERTY("liberty", R.string.map_style_liberty),
    BRIGHT("bright", R.string.map_style_bright),
    DARK("dark", R.string.map_style_dark),
    FIORD("fiord", R.string.map_style_fiord),
    ;

    val url: String get() = "https://tiles.openfreemap.org/styles/$key"

    companion object {
        fun of(key: String): MapStyle = entries.firstOrNull { it.key == key } ?: POSITRON
    }
}
