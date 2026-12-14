package com.abitusd.app.feature.cardio.ui.map

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import org.maplibre.android.maps.Style
import java.net.HttpURLConnection
import java.net.URL

/**
 * Esri styles give every source both a service "url" and ready "tiles". MapLibre Native follows
 * the url, which is not a TileJSON, and draws nothing ("source must have tiles"), so the url is
 * dropped. The address carries the key: it is never logged.
 */
internal object EsriStyle {
    private const val TIMEOUT_MS = 10_000

    private var cached: String? = null

    /** How to load [style]; without the satellite one, the detailed map beats an empty one. */
    suspend fun builder(style: MapStyle): Style.Builder =
        if (style == MapStyle.SATELLITE) {
            load(style.url)?.let { Style.Builder().fromJson(it) } ?: Style.Builder().fromUri(MapStyle.LIBERTY.url)
        } else {
            Style.Builder().fromUri(style.url)
        }

    fun clean(style: String): String {
        val root = Json.parseToJsonElement(style).jsonObject
        val sources = root.getValue("sources").jsonObject
        val fixed =
            sources.mapValues { (_, source) ->
                val fields = source.jsonObject
                val tiles = fields["tiles"] as? JsonArray
                if (tiles.isNullOrEmpty()) fields else JsonObject(fields - "url")
            }
        return JsonObject(root + ("sources" to JsonObject(fixed))).toString()
    }

    /** The clean style, kept while the app lives; null when it cannot be fetched or read. */
    suspend fun load(address: String): String? =
        cached ?: withContext(Dispatchers.IO) {
            runCatching {
                val connection = URL(address).openConnection() as HttpURLConnection
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                clean(connection.inputStream.use { it.readBytes().decodeToString() })
            }.getOrNull()
        }.also { cached = it }
}
