package com.abitusd.app.core.sync

import com.abitusd.app.core.security.HealthCrypto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import javax.crypto.SecretKey

/**
 * Makes a server export (GET /v1/me/export) readable: every sealed health blob is opened with
 * the device key and replaced by its fields. Blobs it cannot open stay as they are. Pure.
 */
object ExportOpener {
    private val pretty = Json { prettyPrint = true }

    fun open(
        export: String,
        key: SecretKey?,
    ): String {
        val root = Json.parseToJsonElement(export).jsonObject
        val tables = root["tables"] as? JsonObject ?: return export
        val opened =
            JsonObject(
                tables.mapValues { (table, rows) ->
                    if (key == null || rows !is JsonArray) rows else JsonArray(rows.map { openRow(table, it, key) })
                },
            )
        return pretty.encodeToString(JsonObject.serializer(), JsonObject(root + ("tables" to opened)))
    }

    private fun openRow(
        table: String,
        row: kotlinx.serialization.json.JsonElement,
        key: SecretKey,
    ): kotlinx.serialization.json.JsonElement {
        val obj = row as? JsonObject
        val blob = (obj?.get(WireSealer.SEALED) as? JsonPrimitive)?.takeIf { it.isString }?.content
        val id = (obj?.get("id") as? JsonPrimitive)?.content
        val plain = if (blob != null && id != null) HealthCrypto.decrypt(key, blob, "$table:$id") else null
        return if (obj != null && plain != null) {
            JsonObject(obj + (WireSealer.SEALED to Json.parseToJsonElement(plain.decodeToString())))
        } else {
            row
        }
    }
}
