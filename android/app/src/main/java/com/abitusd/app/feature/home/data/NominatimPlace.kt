package com.abitusd.app.feature.home.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale

/**
 * Fallback for the place name when the device has no geocoder: OpenStreetMap Nominatim (ODbL,
 * no key). Only the position rounded to about 1 km is sent, with a generic app agent.
 * Returns null when the service fails or has no address.
 */
internal object NominatimPlace {
    private const val ENDPOINT = "https://nominatim.openstreetmap.org/reverse"
    private const val AGENT = "AbitusD-Android/1.0"

    fun fetch(
        client: OkHttpClient,
        lat: Double,
        lon: Double,
        language: String,
    ): HomePlace? {
        val url =
            String.format(
                Locale.ROOT,
                "$ENDPOINT?format=jsonv2&zoom=14&addressdetails=1&lat=%.2f&lon=%.2f&accept-language=%s",
                lat,
                lon,
                language,
            )
        val request = Request.Builder().url(url).header("User-Agent", AGENT).build()
        val body =
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                response.body.string()
            }
        val address = Json.parseToJsonElement(body).jsonObject["address"]?.jsonObject ?: return null
        fun field(vararg keys: String): String? = keys.firstNotNullOfOrNull { address[it]?.jsonPrimitive?.contentOrNull }
        return HomePlace(
            comuna = field("municipality", "city_district", "suburb"),
            ciudad = field("city", "town", "village"),
            region = field("state", "region"),
        ).takeIf { it.label() != null }
    }
}
