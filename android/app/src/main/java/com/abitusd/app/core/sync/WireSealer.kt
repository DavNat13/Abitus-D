package com.abitusd.app.core.sync

import com.abitusd.app.core.security.HealthCrypto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.crypto.SecretKey

/**
 * Moves the health fields of a wire row into `sealed` (end to end, 02q) and back. The server
 * receives the neutral [defaults] in their place. Pure; tested on the JVM.
 */
class WireSealer(
    private val table: String,
    private val defaults: Map<String, JsonElement>,
    private val key: () -> SecretKey?,
) {
    /** Row to push, or null while there is no data key yet (the row waits, never goes in clear). */
    fun seal(wire: JsonObject): JsonObject? {
        val secret = key() ?: return null
        val fields = JsonObject(wire.filterKeys { it in defaults })
        val blob = HealthCrypto.encrypt(secret, fields.toString().toByteArray(), aad(wire))
        return JsonObject(wire + defaults + (SEALED to JsonPrimitive(blob)))
    }

    /** Row to store locally, or null when it is sealed and cannot be opened on this device. */
    fun open(row: JsonObject): JsonObject? {
        val blob = (row[SEALED] as? JsonPrimitive)?.takeIf { it.isString }?.content
        val clean = row - SEALED
        if (blob == null) return JsonObject(clean)
        val plain = key()?.let { HealthCrypto.decrypt(it, blob, aad(row)) }
        return plain?.let {
            val fields = Json.parseToJsonElement(it.decodeToString()).jsonObject
            JsonObject(clean + fields.filterKeys { name -> name in defaults })
        }
    }

    private fun aad(row: JsonObject) = "$table:${row.getValue("id").jsonPrimitive.content}"

    companion object {
        const val SEALED = "sealed"

        val MEASUREMENTS =
            listOf("weightKg", "waistM", "chestM", "hipM", "armM", "thighM").associateWith { JsonNull } +
                ("note" to JsonPrimitive(""))
        val CARDIO = mapOf("avgHr" to JsonNull, "maxHr" to JsonNull, "hrZones" to JsonPrimitive("[]"))
        val ATHLETE =
            mapOf("weightKg" to JsonNull, "healthLimited" to JsonNull, "injuries" to JsonPrimitive(""))
    }
}
