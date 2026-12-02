package com.abitusd.app.core.security

import com.abitusd.app.core.sync.WireSealer
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HealthCryptoTest {
    private val fastIterations = 1_000

    @Test
    fun wrappedKeyOpensOnlyWithTheSamePassword() {
        val salt = HealthCrypto.newSalt()
        val dataKey = HealthCrypto.newDataKey()
        val wrapped =
            HealthCrypto.encrypt(
                HealthCrypto.wrappingKey("Rowing-Squat-2026!", salt, fastIterations),
                dataKey,
                "k",
            )
        val opened =
            HealthCrypto.decrypt(
                HealthCrypto.wrappingKey("Rowing-Squat-2026!", salt, fastIterations),
                wrapped,
                "k",
            )
        assertEquals(dataKey.toList(), opened?.toList())
        assertNull(
            HealthCrypto.decrypt(HealthCrypto.wrappingKey("Other-Password-1!", salt, fastIterations), wrapped, "k"),
        )
    }

    @Test
    fun sealedRowHidesHealthFieldsAndRoundTrips() {
        val key = HealthCrypto.aes(HealthCrypto.newDataKey())
        val sealer = WireSealer("cardio_tracks", WireSealer.CARDIO) { key }
        val row =
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive("a1"),
                    "avgHr" to JsonPrimitive(151),
                    "maxHr" to JsonPrimitive(178),
                    "hrZones" to JsonPrimitive("[60,120,300,200,20]"),
                    "distanceM" to JsonPrimitive(5000),
                ),
            )
        val sent = requireNotNull(sealer.seal(row))
        assertEquals(JsonNull, sent["avgHr"])
        assertEquals(JsonPrimitive("[]"), sent["hrZones"])
        assertFalse(sent.toString().contains("151"))
        assertEquals(row, sealer.open(sent))
    }

    @Test
    fun blobsCannotMoveToAnotherRowOrOpenWithoutTheKey() {
        val key = HealthCrypto.aes(HealthCrypto.newDataKey())
        val sealer = WireSealer("body_measurements", WireSealer.MEASUREMENTS) { key }
        val sent =
            requireNotNull(
                sealer.seal(
                    JsonObject(
                        mapOf(
                            "id" to JsonPrimitive("m1"),
                            "weightKg" to JsonPrimitive(80.5),
                        ),
                    ),
                ),
            )
        val moved = JsonObject(sent + ("id" to JsonPrimitive("m2")))
        assertNull(sealer.open(moved))
        assertNull(WireSealer("body_measurements", WireSealer.MEASUREMENTS) { null }.open(sent))
        assertNull(WireSealer("body_measurements", WireSealer.MEASUREMENTS) { null }.seal(sent))
        assertNotNull(sealer.open(JsonObject(mapOf("id" to JsonPrimitive("old"), "sealed" to JsonNull))))
    }
}
